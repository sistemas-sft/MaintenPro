declare global {
  interface Window {
    maintenProConfig?: {
      apiUrl?: string;
    };
  }
}

const configuredApiUrl = window.maintenProConfig?.apiUrl ?? 'http://localhost:8080/api';

export const API_URL = configuredApiUrl.replace(/\/$/, '');

export function apiEndpoint(path: string): string {
  return `${API_URL}/${path.replace(/^\//, '')}`;
}

export {};
