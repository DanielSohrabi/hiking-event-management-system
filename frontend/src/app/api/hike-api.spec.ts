import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { HikeApiService } from './hike-api.service';

describe('hike API', () => {
  let api: HikeApiService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      providers: [HikeApiService, provideHttpClient(), provideHttpClientTesting()],
    });
    api = TestBed.inject(HikeApiService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('loads live browse results and posts a sign-up to the selected hike', () => {
    api.browse().subscribe((hikes) => expect(hikes).toEqual([]));
    http.expectOne({ method: 'GET', url: '/api/hikes' }).flush([]);

    api.signUp('hike-123').subscribe((result) => {
      expect(result.signUpStatus).toBe('CONFIRMED');
      expect(result.hikeStatus).toBe('FULL');
    });
    const request = http.expectOne('/api/hikes/hike-123/signups');
    expect(request.request.method).toBe('POST');
    request.flush({
      signUpId: 'signup-123',
      signUpStatus: 'CONFIRMED',
      hikeStatus: 'FULL',
      waitlistPosition: null,
    });
  });
});
