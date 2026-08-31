const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');

/*
 * Convert backend/API failures into messages that are useful to the user.
 *
 * The backend services already return business messages from their exception
 * handlers. We keep those messages when they are meaningful and only replace
 * generic HTTP/security messages such as "403 Forbidden", "Bad Gateway" or
 * "Something went wrong".
 */
const GENERIC_MESSAGES = new Set([
  'something went wrong',
  'forbidden',
  'access denied',
  'bad gateway',
  'bad request',
  'unauthorized',
  'internal server error',
  'service unavailable',
  'not found'
]);

const getBackendMessage = data => {
  if (!data) return '';

  if (typeof data === 'string') {
    return data.trim();
  }

  if (typeof data === 'object') {
    const message =
      data.message ||
      data.error ||
      data.detail ||
      data.title ||
      '';

    if (Array.isArray(data.validationErrors) && data.validationErrors.length) {
      return `${message || 'Please check the entered details.'} ${data.validationErrors.join(' ')}`.trim();
    }

    if (Array.isArray(data.details) && data.details.length) {
      return `${message || 'Please check the entered details.'} ${data.details.join(' ')}`.trim();
    }

    return typeof message === 'string' ? message.trim() : '';
  }

  return '';
};

const isGenericMessage = message => {
  if (!message) return true;

  const normalized = message
    .toLowerCase()
    .replace(/\s+/g, ' ')
    .trim();

  if (GENERIC_MESSAGES.has(normalized)) return true;

  // Covers messages such as:
  // "Request failed (403)"
  // "403 Forbidden"
  // "Error 502 Bad Gateway"
  if (/^(request failed\s*\(\d{3}\)|error\s+\d{3}|(?:\d{3}\s+)?(?:forbidden|unauthorized|bad gateway|bad request|internal server error|service unavailable|not found))$/i.test(normalized)) {
    return true;
  }

  return false;
};

const friendlyMessageForStatus = status => {
  switch (status) {
    case 400:
      return 'Please check the information you entered and try again.';
    case 401:
      return 'Your session has expired. Please sign in again.';
    case 403:
      return "You don't have permission to perform this action.";
    case 404:
      return 'The requested information could not be found.';
    case 409:
      return 'This action cannot be completed because the current information has changed.';
    case 422:
      return 'Some of the information is not valid. Please check and try again.';
    case 429:
      return 'Too many requests. Please wait a moment and try again.';
    case 500:
      return 'The server could not complete the request. Please try again.';
    case 502:
      return 'The service is temporarily unavailable. Please try again in a moment.';
    case 503:
      return 'The service is temporarily unavailable. Please try again in a moment.';
    case 504:
      return 'The service took too long to respond. Please try again.';
    default:
      return 'We could not complete your request. Please try again.';
  }
};

export class ApiError extends Error {
  constructor(message, status = 0, data = null) {
    super(message);
    this.name = 'ApiError';
    this.status = status;
    this.data = data;
  }
}

export const getApiErrorMessage = error => {
  if (!error) {
    return 'We could not complete your request. Please try again.';
  }

  if (error instanceof ApiError) {
    return error.message;
  }

  if (error.name === 'AbortError') {
    return 'The request took too long. Please try again.';
  }

  // Network/DNS/CORS failures usually arrive as TypeError from fetch.
  if (error instanceof TypeError && !error.status) {
    return 'Unable to connect to the server. Please check your connection and try again.';
  }

  return error.message || 'We could not complete your request. Please try again.';
};

export const api = async (path, options = {}) => {
  const token = sessionStorage.getItem('emb_token');
  const isFormData = options.body instanceof FormData;

  const headers = {
    ...(options.body && !isFormData
      ? { 'Content-Type': 'application/json' }
      : {}),
    ...(options.headers || {})
  };

  if (token) headers.Authorization = `Bearer ${token}`;

  const url = path.startsWith('http')
    ? path
    : `${API_BASE_URL}${path}`;

  let response;

  try {
    response = await fetch(url, { ...options, headers });
  } catch (error) {
    throw new ApiError(
      getApiErrorMessage(error),
      0,
      null
    );
  }

  const text = await response.text();

  let data = null;
  try {
    data = text ? JSON.parse(text) : null;
  } catch {
    data = text;
  }

  if (!response.ok) {
    if (response.status === 401) {
      sessionStorage.clear();
    }

    const backendMessage = getBackendMessage(data);
    const message = isGenericMessage(backendMessage)
      ? friendlyMessageForStatus(response.status)
      : backendMessage;

    throw new ApiError(
      message,
      response.status,
      data
    );
  }

  return data;
};

export { API_BASE_URL };
