const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || 'http://localhost:8080').replace(/\/$/, '');

export const api = async (path, options = {}) => {
  const token = sessionStorage.getItem('emb_token');
  const isFormData = options.body instanceof FormData;

  const headers = {
    ...(options.body && !isFormData ? { 'Content-Type': 'application/json' } : {}),
    ...(options.headers || {})
  };

  if (token) headers.Authorization = `Bearer ${token}`;

  const url = path.startsWith('http') ? path : `${API_BASE_URL}${path}`;

  const response = await fetch(url, { ...options, headers });
  const text = await response.text();

  let data = null;
  try { data = text ? JSON.parse(text) : null; } catch { data = text; }

  if (!response.ok) {
    if (response.status === 401) sessionStorage.clear();
    throw new Error(
      typeof data === 'object' && data
        ? data.message || data.error || JSON.stringify(data)
        : data || `Request failed (${response.status})`
    );
  }

  return data;
};

export { API_BASE_URL };
