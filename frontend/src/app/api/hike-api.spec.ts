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

  it('returns the signed-in hiker signup state in browse responses', () => {
    const hike = {
      id: 'hike-123',
      title: 'Ridge walk',
      description: 'A moderate guided hike',
      trailName: 'Carp Ridge Trail',
      startDate: '2027-05-23T08:30:00',
      registrationDeadline: '2027-05-22T08:30:00',
      durationMinutes: 240,
      capacity: 1,
      remainingSpots: 0,
      difficulty: 'MODERATE',
      status: 'FULL',
      latitude: 45.268,
      longitude: -76.018,
      userSignUpStatus: 'WAITLISTED',
      userWaitlistPosition: 2,
    };

    api.browse().subscribe((hikes) => {
      expect(hikes[0].userSignUpStatus).toBe('WAITLISTED');
      expect(hikes[0].userWaitlistPosition).toBe(2);
    });
    http.expectOne({ method: 'GET', url: '/api/hikes' }).flush([hike]);
  });
});
