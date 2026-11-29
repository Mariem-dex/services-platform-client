import { HttpErrorResponse } from '@angular/common/http';
import { errorTranslationKey } from './error-translation';

describe('errorTranslationKey', () => {
  it('uses the localized network error for connection failures', () => {
    const error = new HttpErrorResponse({ status: 0 });

    expect(errorTranslationKey(error, 'errors.servicesLoad')).toBe('errors.network');
  });

  it('keeps the operation-specific localized fallback for HTTP errors', () => {
    const error = new HttpErrorResponse({ status: 503 });

    expect(errorTranslationKey(error, 'errors.categoriesLoad')).toBe('errors.categoriesLoad');
  });
});
