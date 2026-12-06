import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { MAT_DIALOG_DATA, MatDialog, MatDialogRef } from '@angular/material/dialog';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { HikeManagementApi, SignedUpHike } from '../../api/hike-management-api.service';
import { AuthService } from '../../auth';
import { CancelSignUpDialog } from './cancel-sign-up-dialog';
import { ManageHikesPage } from './manage-hikes-page';
import { SignedUpHikesSection } from './signed-up-hikes';

describe('Signed-up hikes and cancel sign-up', () => {
  let http: HttpTestingController;
  let auth: AuthService;
  const dialogClose = vi.fn();
  const openDialog = vi.fn();

  const confirmedHike: SignedUpHike = {
    signUpId: 'signup-1',
    hikeId: 'hike-1',
    title: 'Morning Walk',
    trailName: 'Mer Bleue Boardwalk',
    startDate: '2027-05-10T09:00:00',
    latitude: 45.414,
    longitude: -75.522,
    hikeStatus: 'OPEN',
    signUpStatus: 'CONFIRMED',
    waitlistPosition: null,
    canCancel: true,
    routePoints: [{ latitude: 45.414, longitude: -75.522 }, { latitude: 45.415, longitude: -75.523 }],
  };

  const waitlistedHike: SignedUpHike = {
    signUpId: 'signup-2',
    hikeId: 'hike-2',
    title: 'Ridge Climb',
    trailName: 'Carp Ridge Trail',
    startDate: '2027-05-15T10:00:00',
    latitude: 45.268,
    longitude: -76.018,
    hikeStatus: 'FULL',
    signUpStatus: 'WAITLISTED',
    waitlistPosition: 2,
    canCancel: true,
    routePoints: [{ latitude: 45.268, longitude: -76.018 }, { latitude: 45.269, longitude: -76.019 }],
  };

  const closedHike: SignedUpHike = {
    signUpId: 'signup-3',
    hikeId: 'hike-3',
    title: 'Closed Outing',
    trailName: 'King Mountain',
    startDate: '2027-05-20T08:00:00',
    latitude: 45.49,
    longitude: -75.86,
    hikeStatus: 'CLOSED',
    signUpStatus: 'CONFIRMED',
    waitlistPosition: null,
    canCancel: false,
    routePoints: [{ latitude: 45.49, longitude: -75.86 }, { latitude: 45.491, longitude: -75.861 }],
  };

  beforeEach(() => {
    sessionStorage.clear();
    dialogClose.mockReset();
    openDialog.mockReset();
    TestBed.configureTestingModule({
      imports: [SignedUpHikesSection, CancelSignUpDialog, ManageHikesPage],
      providers: [
        HikeManagementApi,
        AuthService,
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        { provide: MatDialog, useValue: { open: openDialog } },
        { provide: MAT_DIALOG_DATA, useValue: confirmedHike },
        { provide: MatDialogRef, useValue: { close: dialogClose, disableClose: false } },
      ],
    });
    auth = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    http.verify();
    sessionStorage.clear();
  });

  it('sends DELETE on CancelSignUpDialog confirm and keeps dialog open on server error', () => {
    const fixture = TestBed.createComponent(CancelSignUpDialog);
    fixture.detectChanges();

    findButton(fixture.nativeElement, 'Cancel Sign-Up')?.click();
    findButton(fixture.nativeElement, 'Cancel Sign-Up')?.click();

    const failed = http.expectOne({ method: 'DELETE', url: '/api/hikes/hike-1/signups/signup-1' });
    failed.flush(
      { message: 'The sign-up could not be cancelled' },
      { status: 409, statusText: 'Conflict' },
    );
    fixture.detectChanges();

    expect(dialogClose).not.toHaveBeenCalled();
    expect(fixture.nativeElement.textContent).toContain('The sign-up could not be cancelled');
    expect(fixture.componentInstance.saving()).toBe(false);

    findButton(fixture.nativeElement, 'Cancel Sign-Up')?.click();
    http.expectOne({ method: 'DELETE', url: '/api/hikes/hike-1/signups/signup-1' }).flush(null);
    expect(dialogClose).toHaveBeenCalledWith(true);
  });

  it('renders signed-up hikes with waitlist/disabled states and reloads after confirmation', () => {
    const fixture = TestBed.createComponent(SignedUpHikesSection);
    fixture.detectChanges();

    http.expectOne('/api/manage/signups').flush([confirmedHike, waitlistedHike, closedHike]);
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Morning Walk');
    expect(host.textContent).toContain('Confirmed');
    expect(host.textContent).toContain('Waitlisted · #2');
    expect(host.textContent).toContain('Hike: Closed');

    const buttons = [...host.querySelectorAll('button')].filter(
      (btn) => btn.textContent?.trim() === 'Cancel Sign-Up',
    );
    expect(buttons.length).toBe(3);
    expect(buttons[0].disabled).toBe(false);
    expect(buttons[1].disabled).toBe(false);
    expect(buttons[2].disabled).toBe(true);

    openDialog.mockReturnValue({ afterClosed: () => of(true) });
    buttons[0].click();

    expect(openDialog).toHaveBeenCalledWith(
      CancelSignUpDialog,
      expect.objectContaining({ data: confirmedHike }),
    );
    http.expectOne('/api/manage/signups').flush([waitlistedHike, closedHike]);
    fixture.detectChanges();

    expect(host.textContent).toContain('Your sign-up for "Morning Walk" has been cancelled.');
    expect(host.textContent).not.toContain('Morning Walk" — ') /* card removed */;
    expect(host.querySelectorAll('mat-card').length).toBe(2);
  });

  it('shows only Signed-Up Hikes without tabs for a regular hiker', () => {
    auth.setSession({
      token: 'hiker-jwt',
      userId: 'u-1',
      email: 'hiker@example.com',
      role: 'ROLE_HIKER',
      organizer: false,
    });

    const fixture = TestBed.createComponent(ManageHikesPage);
    fixture.detectChanges();

    http.expectNone('/api/manage/hikes');
    http.expectOne('/api/manage/signups').flush([confirmedHike]);
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.querySelector('mat-tab-group')).toBeNull();
    expect(host.textContent).toContain('Signed-Up Hikes');
    expect(host.textContent).toContain('Morning Walk');
    expect(host.textContent).not.toContain('Organized Hikes');
  });

  it('shows both tabs and defaults to Organized Hikes for an organizer', () => {
    auth.setSession({
      token: 'org-jwt',
      userId: 'u-2',
      email: 'org@example.com',
      role: 'ROLE_HIKER',
      organizer: true,
    });

    const fixture = TestBed.createComponent(ManageHikesPage);
    fixture.detectChanges();

    http
      .expectOne('/api/manage/hikes')
      .flush({ canCreate: true, administrator: false, hikes: [] });
    http.expectOne('/api/manage/signups').flush([confirmedHike]);
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    const tabs = host.querySelectorAll('[role="tab"]');
    expect(tabs.length).toBe(2);
    expect(tabs[0].textContent).toContain('Signed-Up Hikes');
    expect(tabs[1].textContent).toContain('Organized Hikes');
    expect(tabs[1].getAttribute('aria-selected')).toBe('true');
  });
});

function findButton(root: HTMLElement, label: string): HTMLButtonElement | undefined {
  return [...root.querySelectorAll('button')].find((btn) => btn.textContent?.trim() === label);
}
