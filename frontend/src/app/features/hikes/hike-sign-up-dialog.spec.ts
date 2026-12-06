import { TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { HikeResult } from '../../api/hikes-api.service';
import { SignUpConfirmDialog, SignUpDialogData } from './hike-pages';

describe('hike sign-up confirmation dialog', () => {
  const close = vi.fn();
  const hike: HikeResult = {
    id: 'hike-1',
    title: 'Ridge walk',
    description: 'A moderate guided hike',
    trailName: 'Carp Ridge Trail',
    difficulty: 'MODERATE',
    meetingPointName: 'Carp Ridge trailhead',
    startDateTime: '2027-05-23T08:30:00',
    durationMinutes: 240,
    registrationDeadline: '2027-05-22T08:30:00',
    organizerName: 'Olivia Organizer',
    status: 'FULL',
    capacity: 1,
    remainingSpots: 0,
    isOrganizer: false,
    isParticipating: false,
    routePoints: [
      { latitude: 45.268, longitude: -76.018 },
      { latitude: 45.269, longitude: -76.019 },
    ],
    meetingLatitude: 45.268,
    meetingLongitude: -76.018,
  };

  beforeEach(() => {
    close.mockReset();
    TestBed.configureTestingModule({
      imports: [SignUpConfirmDialog],
      providers: [
        { provide: MAT_DIALOG_DATA, useValue: { hike, waitlist: true } satisfies SignUpDialogData },
        { provide: MatDialogRef, useValue: { close } },
      ],
    });
  });

  it('explains the waitlist and closes when the hiker confirms', () => {
    const fixture = TestBed.createComponent(SignUpConfirmDialog);
    fixture.detectChanges();

    expect(fixture.nativeElement.textContent).toContain('You will be added to the waitlist');
    const confirmButton = [...fixture.nativeElement.querySelectorAll('button')].find(
      (button: HTMLButtonElement) => button.textContent?.trim() === 'Join waitlist',
    );
    expect(confirmButton).toBeDefined();
    confirmButton?.click();

    expect(close).toHaveBeenCalledWith(true);
  });
});
