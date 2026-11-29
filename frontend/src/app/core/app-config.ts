declare global {
  interface Window {
    SERVICES_CONFIG?: {
      apiBaseUrl?: string;
    };
  }
}

export const apiBaseUrl = (window.SERVICES_CONFIG?.apiBaseUrl ?? '/api').replace(/\/+$/, '');
