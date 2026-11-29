import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { ApiService } from './api.service';

describe('ApiService', () => {
  let api: ApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [ApiService, provideHttpClient(), provideHttpClientTesting()]
    });
    api = TestBed.inject(ApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('sends the selected service discovery filters to the API', () => {
    api.searchServices({
      category: 'Plomberie',
      zone: 'Tunis',
      available: true,
      minRating: 4,
      sort: 'rating',
      availableOn: '2026-12-01'
    }).subscribe(result => expect(result).toEqual([]));

    const request = http.expectOne(request => request.url === '/api/services');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('category')).toBe('Plomberie');
    expect(request.request.params.get('zone')).toBe('Tunis');
    expect(request.request.params.get('available')).toBe('true');
    expect(request.request.params.get('minRating')).toBe('4');
    expect(request.request.params.get('sort')).toBe('rating');
    expect(request.request.params.get('availableOn')).toBe('2026-12-01');
    request.flush([]);
  });
});
