import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { MatDialog } from '@angular/material/dialog';
import { MatSnackBar } from '@angular/material/snack-bar';
import { provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { HikeResult } from '../../api/hikes-api.service';
import { AuthService } from '../../auth';
import { BrowseHikesPage, SignUpConfirmDialog, difficultyLabel, formatDuration, hikeAction } from './hike-pages';

const hike = (overrides: Partial<HikeResult> = {}): HikeResult => ({
  id: 'hike-1',
  title: 'Pink Lake Lookout',
  description: 'A loop above the lake.',
  trailName: 'Pink Lake',
  difficulty: 'DIFFICULT',
  meetingPointName: 'Pink Lake trailhead (approximate)',
  startDateTime: '2099-05-16T09:00:00',
  durationMinutes: 150,
  registrationDeadline: '2099-05-14T09:00:00',
  organizerName: 'Olivia Organizer',
  status: 'OPEN',
  capacity: 8,
  remainingSpots: 3,
  isOrganizer: false,
  isParticipating: false,
  routePoints: [
    { latitude: 45.4, longitude: -75.5 },
    { latitude: 45.401, longitude: -75.501 },
  ],
  meetingLatitude: 45.4,
  meetingLongitude: -75.5,
  ...overrides,
});

describe('browse hikes helpers', () => {
  it('formats difficulty and duration for display', () => {
    expect(difficultyLabel('MOST_DIFFICULT')).toBe('Most difficult');
    expect(formatDuration(150)).toBe('2 h 30 min');
    expect(formatDuration(120)).toBe('2 h');
    expect(formatDuration(45)).toBe('45 min');
  });

  it('picks the card action for each kind of viewer', () => {
    expect(hikeAction(hike(), null)).toBe('sign-in');
    expect(hikeAction(hike(), 'ROLE_HIKER')).toBe('sign-up');
    expect(hikeAction(hike({ status: 'FULL' }), 'ROLE_HIKER')).toBe('waitlist');
    expect(hikeAction(hike({ isParticipating: true }), 'ROLE_HIKER')).toBe('signed-up');
    expect(hikeAction(hike({ isOrganizer: true }), 'ROLE_HIKER')).toBe('cancel');
    expect(hikeAction(hike(), 'ROLE_ADMIN')).toBe('cancel');
  });
});

describe('BrowseHikesPage', () => {
  let http: HttpTestingController;

  beforeEach(async () => {
    sessionStorage.clear();
    await TestBed.configureTestingModule({
      imports: [BrowseHikesPage],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    }).compileComponents();
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('loads open hikes on start and renders the cards', () => {
    const fixture = TestBed.createComponent(BrowseHikesPage);
    fixture.detectChanges();
    http.expectOne((req) => req.url === '/api/hikes' && req.params.keys().length === 0).flush([hike(), hike({ id: 'hike-2', title: 'Second hike' })]);
    fixture.detectChanges();

    const text = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(text).toContain('Pink Lake Lookout');
    expect(text).toContain('Second hike');
    expect(text).toContain('Olivia Organizer');
    expect(text).toContain('3 / 8 spots left');
    expect(text).not.toContain('Preview only');
  });

  it('sends the entered filters and resets them', () => {
    const fixture = TestBed.createComponent(BrowseHikesPage);
    fixture.detectChanges();
    http.expectOne('/api/hikes').flush([]);

    const page = fixture.componentInstance as unknown as {
      trailName: string; date: string; difficulty: string; search(): void; reset(): void;
    };
    page.trailName = ' Pink ';
    page.date = '2099-05-16';
    page.difficulty = 'DIFFICULT';
    page.search();
    const filtered = http.expectOne((req) => req.url === '/api/hikes');
    expect(filtered.request.params.get('trailName')).toBe('Pink');
    expect(filtered.request.params.get('date')).toBe('2099-05-16');
    expect(filtered.request.params.get('difficulty')).toBe('DIFFICULT');
    filtered.flush([]);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('No matching hikes');

    page.reset();
    const cleared = http.expectOne('/api/hikes');
    expect(cleared.request.params.keys().length).toBe(0);
    cleared.flush([hike()]);
  });

  it('shows an error with a retry when loading fails', () => {
    const fixture = TestBed.createComponent(BrowseHikesPage);
    fixture.detectChanges();
    http.expectOne('/api/hikes').flush({ message: 'boom' }, { status: 500, statusText: 'Server Error' });
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Unable to load hikes');
  });

  it('shows the skill-level banner only to signed-in hikers', () => {
    TestBed.inject(AuthService).setSession({ token: 't', userId: 'u', email: 'h@x.ca', role: 'ROLE_HIKER' });
    const fixture = TestBed.createComponent(BrowseHikesPage);
    fixture.detectChanges();
    http.expectOne('/api/hikes').flush([]);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('match your skill level');
  });

  it('has no link to a separate hike page and opens the sign-up confirmation on the card', () => {
    TestBed.inject(AuthService).setSession({ token: 't', userId: 'u', email: 'h@x.ca', role: 'ROLE_HIKER' });
    const dialog = { open: vi.spyOn(MatDialog.prototype, 'open').mockReturnValue({ afterClosed: () => of(true) } as never) };
    const snackBar = { open: vi.spyOn(MatSnackBar.prototype, 'open').mockReturnValue(undefined as never) };

    const fixture = TestBed.createComponent(BrowseHikesPage);
    fixture.detectChanges();
    http.expectOne('/api/hikes').flush([hike({ status: 'FULL' })]);
    fixture.detectChanges();

    const root = fixture.nativeElement as HTMLElement;
    expect(root.querySelector('a[href^="/hikes/"]')).toBeNull();
    const button = [...root.querySelectorAll('button')].find((b) => b.textContent?.trim() === 'Join waitlist');
    expect(button).toBeDefined();
    button?.click();

    expect(dialog.open).toHaveBeenCalledWith(
      SignUpConfirmDialog,
      expect.objectContaining({ data: expect.objectContaining({ waitlist: true }) }),
    );

    const signUp = http.expectOne('/api/hikes/hike-1/signups');
    expect(signUp.request.method).toBe('POST');
    signUp.flush({
      signUpId: 'signup-1',
      signUpStatus: 'WAITLISTED',
      hikeStatus: 'FULL',
      waitlistPosition: 1,
    });
    expect(snackBar.open).toHaveBeenCalledWith(
      'You are on the waitlist at position 1.',
      'Dismiss',
      { duration: 5000 },
    );

    http.expectOne('/api/hikes').flush([
      hike({
        status: 'FULL',
        isParticipating: true,
        userSignUpStatus: 'WAITLISTED',
        userWaitlistPosition: 1,
      }),
    ]);
    fixture.detectChanges();
    expect((fixture.nativeElement as HTMLElement).textContent).toContain('Waitlist position 1');
    expect(
      [...(fixture.nativeElement as HTMLElement).querySelectorAll('button')]
        .some((candidate) => candidate.textContent?.includes('Join waitlist')),
    ).toBe(false);
    dialog.open.mockRestore();
    snackBar.open.mockRestore();
  });
});
