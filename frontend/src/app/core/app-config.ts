declare global {
  interface Window {
    MERGHNI_CONFIG?: {
      apiBaseUrl?: string;
    };
  }
}

export const apiBaseUrl = (window.MERGHNI_CONFIG?.apiBaseUrl ?? '/api').replace(/\/+$/, '');
