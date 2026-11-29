import { HttpErrorResponse } from '@angular/common/http';

export function errorTranslationKey(error: unknown, fallbackKey: string): string {
  if (error instanceof HttpErrorResponse && error.status === 0) {
    return 'errors.network';
  }
  return fallbackKey;
}
