import { API_BASE_URL } from './api';

export const CATEGORIES = ['ALL', 'MUSEUM', 'ZOO', 'MONUMENT', 'NATIONAL_PARK', 'TOURIST_ATTRACTION'];

// Backend returns relative paths like "/api/places/images/xxx.jpg".
// The frontend runs on a different origin (Vite dev server), so these
// must be resolved against the API's origin, not the frontend's.
export const resolveImageUrl = url => {
  if (!url) return url;
  if (/^https?:\/\//i.test(url) || url.startsWith('data:') || url.startsWith('blob:')) {
    return url;
  }
  return `${API_BASE_URL}${url.startsWith('/') ? '' : '/'}${url}`;
};

export const money = value => `₹${Number(value || 0).toLocaleString('en-IN')}`;

export const dateLabel = date =>
  new Date(`${date}T00:00:00`).toLocaleDateString('en-IN', {
    weekday: 'short', day: 'numeric', month: 'short'
  });

export const timeLabel = value =>
  new Date(value).toLocaleTimeString('en-IN', {
    hour: 'numeric', minute: '2-digit'
  });

export const getUser = () => {
  try { return JSON.parse(sessionStorage.getItem('emb_user') || 'null'); }
  catch { return null; }
};

export const saveAuth = auth => {
  sessionStorage.setItem('emb_token', auth.accessToken);
  sessionStorage.setItem('emb_user', JSON.stringify(auth.user));
};

export const compress = file => new Promise((resolve, reject) => {
  const reader = new FileReader();
  reader.onload = () => {
    const image = new Image();
    image.onload = () => {
      const max = 800;
      const scale = Math.min(1, max / Math.max(image.width, image.height));
      const canvas = document.createElement('canvas');
      canvas.width = image.width * scale;
      canvas.height = image.height * scale;
      const context = canvas.getContext('2d');
      context.drawImage(image, 0, 0, canvas.width, canvas.height);
      resolve(canvas.toDataURL('image/jpeg', 0.7));
    };
    image.onerror = reject;
    image.src = reader.result;
  };
  reader.onerror = reject;
  reader.readAsDataURL(file);
});
