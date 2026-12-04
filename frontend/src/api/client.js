import axios from 'axios';

export const TOKEN_KEY = 'skillconnect_token';
export const USER_KEY = 'skillconnect_user';

/** Axios instance used for every backend call. Requests go to /api, which Vite proxies to the API Gateway. */
const client = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  headers: { 'Content-Type': 'application/json' },
  timeout: 10000,
});

// Attach the JWT to every request
client.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

// If the token is rejected (expired / invalid) log the user out everywhere
client.interceptors.response.use(
  (response) => response,
  (error) => {
    const isLoginCall = error.config?.url?.includes('/auth/login');
    if (error.response?.status === 401 && !isLoginCall && localStorage.getItem(TOKEN_KEY)) {
      window.dispatchEvent(new Event('skillconnect:unauthorized'));
    }
    return Promise.reject(error);
  },
);

export default client;
