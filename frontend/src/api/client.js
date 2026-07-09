import axios from 'axios';

const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL) || 'http://localhost:8081/api';

export const api = axios.create({
  baseURL: API_BASE_URL,
});

let onUnauthorized = null;
let refreshing = null;

export function setUnauthorizedHandler(handler) {
  onUnauthorized = handler;
}

export function attachTokenInterceptor(getTokens, setTokens) {
  api.interceptors.request.use((config) => {
    const { accessToken } = getTokens();
    if (accessToken) {
      config.headers.Authorization = `Bearer ${accessToken}`;
    }
    return config;
  });

  api.interceptors.response.use(
    (response) => response,
    async (error) => {
      const original = error.config;
      const status = error.response?.status;
      const { refreshToken } = getTokens();

      if (status === 401 && refreshToken && !original?._retry && !original?.url?.includes('/auth/refresh-token')) {
        original._retry = true;
        refreshing ??= api
          .post('/auth/refresh-token', { refreshToken })
          .then((response) => {
            setTokens(response.data);
            return response.data.accessToken;
          })
          .finally(() => {
            refreshing = null;
          });

        const accessToken = await refreshing;
        original.headers.Authorization = `Bearer ${accessToken}`;
        return api(original);
      }

      if (status === 401 && onUnauthorized) {
        onUnauthorized();
      }
      return Promise.reject(error);
    },
  );
}

export function apiError(error) {
  const data = error.response?.data;
  if (data?.validationErrors) {
    const details = Object.entries(data.validationErrors)
      .map(([field, message]) => `${field}: ${message}`)
      .join(', ');
    return `${data.message}: ${details}`;
  }
  return data?.message || error.message || 'Something went wrong';
}
