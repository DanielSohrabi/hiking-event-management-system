import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRoute, convertToParamMap, provideRouter } from '@angular/router';
import { of } from 'rxjs';
import { HikerApiService, HikerView } from '../../api/hiker-api.service';
import { AuthService } from '../../auth';
import { HikerProfilePage } from './profile-page';

describe('HikerProfilePage', () => {
  let http: HttpTestingController;
  let auth: AuthService;

  const sampleHiker: HikerView = {
    id: 'hiker-42',
    userAccountId: 'user-42',
    firstName: 'Maya',
    lastName: 'Trail',
    email: 'maya@example.com',
    phoneNumber: '613-555-0100',
    dateOfBirth: '1995-04-12',
    skillLevel: 'INTERMEDIATE',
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
    organizerLevel: null,
    certification: null,
  };

  function setup(hikerIdParam: string | null, role: 'ROLE_HIKER' | 'ROLE_ADMIN'): void {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [HikerProfilePage],
      providers: [
        HikerApiService,
        AuthService,
        provideRouter([]),
        provideHttpClient(),
        provideHttpClientTesting(),
        {
          provide: ActivatedRoute,
          useValue: {
            paramMap: of(convertToParamMap(hikerIdParam ? { hikerId: hikerIdParam } : {})),
          },
        },
      ],
    });
    auth = TestBed.inject(AuthService);
    auth.setSession({
      token: 'jwt-token',
      userId: role === 'ROLE_ADMIN' ? 'admin-1' : 'user-42',
      email: role === 'ROLE_ADMIN' ? 'admin@example.com' : 'maya@example.com',
      role,
    });
    http = TestBed.inject(HttpTestingController);
  }

  afterEach(() => {
    http.verify();
    sessionStorage.clear();
  });

  it('loads own profile for a hiker, hides admin controls, and commits staged inline field edits', () => {
    setup(null, 'ROLE_HIKER');
    const fixture = TestBed.createComponent(HikerProfilePage);
    fixture.detectChanges();

    http.expectOne({ method: 'GET', url: '/api/hikers/me' }).flush(sampleHiker);
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('My Profile');
    expect(host.textContent).toContain('maya@example.com');
    expect(host.textContent).toContain('Active');
    expect(host.textContent).not.toContain('Update Membership Status');
    expect(host.textContent).not.toContain('Record Leader Certification');

    const saveButton = findButton(host, 'Save Changes');
    expect(saveButton?.disabled).toBe(true);

    findButtonByAriaLabel(host, 'Edit Phone')?.click();
    fixture.detectChanges();

    const phoneInput = host.querySelector('input[name="phoneNum"]') as HTMLInputElement;
    expect(phoneInput).toBeTruthy();

    phoneInput.value = 'invalid';
    phoneInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();
    expect(findButton(host, 'Accept')?.disabled).toBe(true);

    phoneInput.value = '613-555-0199';
    phoneInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    findButton(host, 'Accept')?.click();
    fixture.detectChanges();

    expect(host.textContent).toContain('613-555-0199');
    expect(host.textContent).toContain('modified');
    expect(findButton(host, 'Save Changes')?.disabled).toBe(false);

    findButton(host, 'Save Changes')?.click();
    const putReq = http.expectOne({ method: 'PUT', url: '/api/hikers/me' });
    expect(putReq.request.body).toEqual({
      emailAddress: 'maya@example.com',
      firstName: 'Maya',
      lastName: 'Trail',
      phoneNum: '613-555-0199',
      homeAddress: sampleHiker.homeAddress,
      dateOfBirth: '1995-04-12',
      emergencyContactName: 'Sam Contact',
      emergencyContactNum: '613-555-0101',
      skillLevel: 'INTERMEDIATE',
    });
    putReq.flush(null);

    http.expectOne({ method: 'GET', url: '/api/hikers/me' }).flush({
      ...sampleHiker,
      phoneNumber: '613-555-0199',
    });
    fixture.detectChanges();

    expect(host.textContent).toContain('Personal details updated.');
  });

  it('loads any hiker for an admin and submits membership status and leader certification forms', () => {
    setup('hiker-42', 'ROLE_ADMIN');
    const fixture = TestBed.createComponent(HikerProfilePage);
    fixture.detectChanges();

    http.expectOne({ method: 'GET', url: '/api/hikers/hiker-42' }).flush(sampleHiker);
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    expect(host.textContent).toContain('Maya Trail');
    expect(host.textContent).toContain('Update Membership Status');
    expect(host.textContent).toContain('Record Leader Certification');

    const instance = fixture.componentInstance;
    instance.statusForm.controls.status.setValue('SUSPENDED');
    fixture.detectChanges();

    findButton(host, 'Update Status')?.click();
    const statusPut = http.expectOne({
      method: 'PUT',
      url: '/api/hikers/hiker-42/membership-status',
    });
    expect(statusPut.request.body).toEqual({ status: 'SUSPENDED' });
    statusPut.flush(null);

    const updatedAfterStatus: HikerView = { ...sampleHiker, membershipStatus: 'SUSPENDED' };
    http.expectOne({ method: 'GET', url: '/api/hikers/hiker-42' }).flush(updatedAfterStatus);
    fixture.detectChanges();
    expect(host.textContent).toContain('Membership status updated.');

    instance.certForm.setValue({
      certificateNumber: 'CERT-2026',
      issueDate: '2026-01-15',
      expiryDate: '2026-01-15',
      organizerLevel: 'DIFFICULT',
    });
    fixture.detectChanges();
    expect(findButton(host, 'Record Certification')?.disabled).toBe(true);

    instance.certForm.controls.expiryDate.setValue('2028-01-15');
    fixture.detectChanges();

    findButton(host, 'Record Certification')?.click();
    const certPut = http.expectOne({
      method: 'PUT',
      url: '/api/hikers/hiker-42/leader-certification',
    });
    expect(certPut.request.body).toEqual({
      certificateNumber: 'CERT-2026',
      issueDate: '2026-01-15',
      expiryDate: '2028-01-15',
      organizerLevel: 'DIFFICULT',
    });
    certPut.flush(null);

    http.expectOne({ method: 'GET', url: '/api/hikers/hiker-42' }).flush({
      ...updatedAfterStatus,
      organizerLevel: 'DIFFICULT',
      certification: {
        id: 'cert-1',
        certificateNumber: 'CERT-2026',
        issueDate: '2026-01-15',
        expiryDate: '2028-01-15',
        organizerLevel: 'DIFFICULT',
      },
    });
    fixture.detectChanges();
    expect(host.textContent).toContain('Leader certification recorded.');
  });

  it('preserves staged edits when save fails and discards them when Cancel is clicked', () => {
    setup(null, 'ROLE_HIKER');
    const fixture = TestBed.createComponent(HikerProfilePage);
    fixture.detectChanges();

    http.expectOne({ method: 'GET', url: '/api/hikers/me' }).flush(sampleHiker);
    fixture.detectChanges();

    const host = fixture.nativeElement as HTMLElement;
    findButtonByAriaLabel(host, 'Edit First name')?.click();
    fixture.detectChanges();

    const firstNameInput = host.querySelector('input[name="firstName"]') as HTMLInputElement;
    firstNameInput.value = 'Maya-Changed';
    firstNameInput.dispatchEvent(new Event('input'));
    fixture.detectChanges();

    findButton(host, 'Accept')?.click();
    fixture.detectChanges();

    findButton(host, 'Save Changes')?.click();
    http
      .expectOne({ method: 'PUT', url: '/api/hikers/me' })
      .flush({ message: 'Validation failed' }, { status: 400, statusText: 'Bad Request' });
    fixture.detectChanges();

    expect(host.textContent).toContain('Validation failed');
    expect(host.textContent).toContain('Maya-Changed');
    expect(findButton(host, 'Save Changes')?.disabled).toBe(false);

    findButton(host, 'Cancel')?.click();
    fixture.detectChanges();

    expect(host.textContent).not.toContain('Maya-Changed');
    expect(host.textContent).toContain('Maya');
    expect(findButton(host, 'Save Changes')?.disabled).toBe(true);
  });
});

function findButton(root: HTMLElement, text: string): HTMLButtonElement | undefined {
  return [...root.querySelectorAll('button')].find((btn) => btn.textContent?.trim() === text);
}

function findButtonByAriaLabel(root: HTMLElement, label: string): HTMLButtonElement | undefined {
  return [...root.querySelectorAll('button')].find(
    (btn) => btn.getAttribute('aria-label') === label,
  );
}
