import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialog, MatDialogRef } from '@angular/material/dialog';
import { HikeApiService, HikeBrowseResponse } from '../../api/hike-api.service';
import { AuthService } from '../../auth';
import { HikeSignUpAction, HikeSignUpConfirmationDialog } from './hike-pages';

describe('hike sign-up confirmation dialog', () => {
  let http: HttpTestingController;
  const close = vi.fn();
  const hike: HikeBrowseResponse = {
    id: 'hike-1',
    title: 'Ridge walk',
    description: 'A moderate guided hike',
    trailName: 'Carp Ridge Trail',
    startDate: '2027-05-23T08:30:00',
    registrationDeadline: '2027-05-22T08:30:00',
    durationMinutes: 240,
    capacity: 1,
    remainingSpots: 1,
    difficulty: 'MODERATE',
    status: 'OPEN',
    latitude: 45.268,
    longitude: -76.018,
    userSignUpStatus: null,
    userWaitlistPosition: null,
  };

  beforeEach(() => {
    close.mockReset();
    TestBed.configureTestingModule({
      imports: [HikeSignUpConfirmationDialog, HikeSignUpAction],
      providers: [
        HikeApiService,
        AuthService,
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: MatDialog, useValue: {} },
        { provide: MAT_DIALOG_DATA, useValue: hike },
        { provide: MatDialogRef, useValue: { close } },
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('submits the selected hike and closes with the confirmed or waitlisted result', () => {
    const fixture = TestBed.createComponent(HikeSignUpConfirmationDialog);
    fixture.detectChanges();

    const confirmButton = [...fixture.nativeElement.querySelectorAll('button')].find(
      (button: HTMLButtonElement) => button.textContent?.trim() === 'Confirm',
    );
    expect(confirmButton).toBeDefined();
    confirmButton?.click();

    const request = http.expectOne('/api/hikes/hike-1/signups');
    expect(request.request.method).toBe('POST');
    request.flush({
      signUpId: 'signup-1',
      signUpStatus: 'CONFIRMED',
      hikeStatus: 'FULL',
      waitlistPosition: null,
    });

    expect(close).toHaveBeenCalledWith({
      signUpId: 'signup-1',
      signUpStatus: 'CONFIRMED',
      hikeStatus: 'FULL',
      waitlistPosition: null,
    });
  });

  it('keeps the confirmation open and displays a server validation error', () => {
    const fixture = TestBed.createComponent(HikeSignUpConfirmationDialog);
    fixture.detectChanges();
    const confirmButton = [...fixture.nativeElement.querySelectorAll('button')].find(
      (button: HTMLButtonElement) => button.textContent?.trim() === 'Confirm',
    );
    confirmButton?.click();

    http.expectOne('/api/hikes/hike-1/signups').flush(
      {
        code: 'VALIDATION_FAILED',
        message: 'Hiker must have an active membership',
        fieldErrors: null,
      },
      { status: 400, statusText: 'Bad Request' },
    );
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('Hiker must have an active membership');
    expect(close).not.toHaveBeenCalled();
  });

  it('shows the existing waitlist position instead of a join button', () => {
    const fixture = TestBed.createComponent(HikeSignUpAction);
    fixture.componentRef.setInput('hike', {
      ...hike,
      userSignUpStatus: 'WAITLISTED',
      userWaitlistPosition: 2,
    });
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('You are on the waitlist at position 2.');
    expect(fixture.nativeElement.querySelector('button')).toBeNull();
  });
});
