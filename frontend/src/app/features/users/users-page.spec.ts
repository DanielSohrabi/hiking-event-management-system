import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { HikerApiService, HikerView } from '../../api/hiker-api.service';
import { UsersPage } from './users-page';

describe('UsersPage', () => {
  let http: HttpTestingController;

  const hikers: HikerView[] = [
    {
      id: 'hiker-1',
      userAccountId: 'user-1',
      firstName: 'Maya',
      lastName: 'Trail',
      email: 'maya@example.com',
      phoneNumber: '613-555-0100',
      dateOfBirth: '1995-04-12',
      skillLevel: 'EXPERT',
      membershipStatus: 'ACTIVE',
      homeAddress: {
        street: '100 Pine Rd',
        city: 'Ottawa',
        province: 'Ontario',
        postalCode: 'K1A 0B1',
      },
      emergencyContactName: 'Sam Contact',
      emergencyContactPhone: '613-555-0101',
      legalGuardianName: null,
      organizerLevel: 'DIFFICULT',
      certification: {
        id: 'cert-1',
        certificateNumber: 'CERT-1',
        issueDate: '2026-01-01',
        expiryDate: '2028-01-01',
        organizerLevel: 'DIFFICULT',
      },
    },
    {
      id: 'hiker-2',
      userAccountId: 'user-2',
      firstName: 'Noah',
      lastName: 'Ridge',
      email: 'noah@example.com',
      phoneNumber: '613-555-0102',
      dateOfBirth: '1992-08-20',
      skillLevel: 'BEGINNER',
      membershipStatus: 'SUSPENDED',
      homeAddress: {
        street: '200 Oak Ave',
        city: 'Ottawa',
        province: 'Ontario',
        postalCode: 'K1N 1A2',
      },
      emergencyContactName: 'Alex Contact',
      emergencyContactPhone: '613-555-0103',
      legalGuardianName: null,
      organizerLevel: null,
      certification: null,
    },
  ];

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [UsersPage],
      providers: [HikerApiService, provideRouter([]), provideHttpClient(), provideHttpClientTesting()],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('loads hikers and displays organizer level and Edit Profile links', () => {
    const fixture = TestBed.createComponent(UsersPage);
    fixture.detectChanges();

    http.expectOne({ method: 'GET', url: '/api/hikers' }).flush(hikers);
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    const rows = host.querySelectorAll('tbody tr');
    expect(rows.length).toBe(2);
    expect(rows[0].textContent).toContain('Maya Trail');
    expect(rows[0].textContent).toContain('Organizer · Difficult');
    expect(rows[0].querySelector('a')?.getAttribute('href')).toBe('/profile/hiker-1');
    expect(rows[1].textContent).toContain('Noah Ridge');
    expect(rows[1].textContent).toContain('Suspended');
    expect(rows[1].querySelector('a')?.getAttribute('href')).toBe('/profile/hiker-2');
  });

  it('filters by search query, membership status, and role, then resets', () => {
    const fixture = TestBed.createComponent(UsersPage);
    fixture.detectChanges();

    http.expectOne({ method: 'GET', url: '/api/hikers' }).flush(hikers);
    fixture.detectChanges();

    const page = fixture.componentInstance;
    const host = fixture.nativeElement as HTMLElement;

    page.filterForm.patchValue({ search: 'noah', membershipStatus: 'SUSPENDED', role: 'HIKER' });
    page.applyFilters();
    fixture.detectChanges();

    expect(host.querySelectorAll('tbody tr').length).toBe(1);
    expect(host.textContent).toContain('Noah Ridge');

    page.filterForm.patchValue({ search: '', membershipStatus: 'ACTIVE', role: 'ORGANIZER' });
    page.applyFilters();
    fixture.detectChanges();

    expect(host.querySelectorAll('tbody tr').length).toBe(1);
    expect(host.textContent).toContain('Maya Trail');

    page.resetFilters();
    fixture.detectChanges();

    expect(host.querySelectorAll('tbody tr').length).toBe(2);
  });

  it('shows an error banner when loading hikers fails and retries on demand', () => {
    const fixture = TestBed.createComponent(UsersPage);
    fixture.detectChanges();

    http
      .expectOne({ method: 'GET', url: '/api/hikers' })
      .flush({}, { status: 403, statusText: 'Forbidden' });
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Only administrators can view the users list.');

    const retry = [...host.querySelectorAll('button')].find(
      (btn) => btn.textContent?.trim() === 'Try again',
    );
    retry?.click();

    http.expectOne({ method: 'GET', url: '/api/hikers' }).flush(hikers);
    fixture.detectChanges();
    expect(host.querySelectorAll('tbody tr').length).toBe(2);
  });
});
