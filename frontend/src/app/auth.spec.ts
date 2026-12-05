import { HttpClient, provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { ActivatedRouteSnapshot, Router, RouterStateSnapshot, UrlTree, provideRouter } from '@angular/router';
import { AuthApiService, AuthResponse, RegisterHikerRequest } from './api/auth-api.service';
import { AuthService, adminRoleGuard, authInterceptor, hikerRoleGuard } from './auth';

describe('authentication API and session', () => {
  let api: AuthApiService;
  let auth: AuthService;
  let http: HttpClient;
  let httpTesting: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      providers: [
        provideRouter([]),
        AuthApiService,
        AuthService,
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    api = TestBed.inject(AuthApiService);
    auth = TestBed.inject(AuthService);
    http = TestBed.inject(HttpClient);
    httpTesting = TestBed.inject(HttpTestingController);
  });

  afterEach(() => httpTesting.verify());

  it('posts login details, persists the returned role and sends its token to API requests', () => {
    const response: AuthResponse = {
      token: 'signed-jwt',
      userId: 'user-123',
      email: 'hiker@example.com',
      role: 'ROLE_HIKER',
    };

    api.login({ email: response.email, password: 'secret' }).subscribe((session) => auth.setSession(session));
    const login = httpTesting.expectOne('/api/auth/login');
    expect(login.request.method).toBe('POST');
    expect(login.request.body).toEqual({ email: response.email, password: 'secret' });
    expect(login.request.headers.has('Authorization')).toBe(false);
    login.flush(response);

    expect(auth.user()).toEqual(response);
    expect(JSON.parse(sessionStorage.getItem('pathfinder-auth') ?? 'null')).toEqual(response);

    http.get('/api/hikes').subscribe();
    const hikes = httpTesting.expectOne('/api/hikes');
    expect(hikes.request.headers.get('Authorization')).toBe('Bearer signed-jwt');
    hikes.flush([]);
  });

  it('clears the stored session after an authenticated API request returns 401', () => {
    auth.setSession({
      token: 'expired-jwt',
      userId: 'user-123',
      email: 'hiker@example.com',
      role: 'ROLE_HIKER',
    });

    http.get('/api/auth/me').subscribe({ error: () => undefined });
    const request = httpTesting.expectOne('/api/auth/me');
    expect(request.request.headers.get('Authorization')).toBe('Bearer expired-jwt');
    request.flush({}, { status: 401, statusText: 'Unauthorized' });

    expect(auth.loggedIn()).toBe(false);
    expect(sessionStorage.getItem('pathfinder-auth')).toBeNull();
  });

  it('calls the authenticated logout endpoint before the session is cleared', () => {
    auth.setSession({
      token: 'active-jwt',
      userId: 'user-123',
      email: 'hiker@example.com',
      role: 'ROLE_HIKER',
    });

    api.logout().subscribe();
    const request = httpTesting.expectOne('/api/auth/logout');
    expect(request.request.method).toBe('POST');
    expect(request.request.headers.get('Authorization')).toBe('Bearer active-jwt');
    request.flush(null);
  });

  it('sends registration fields using the backend request shape', () => {
    const requestBody: RegisterHikerRequest = {
      email: 'new-hiker@example.com',
      invitationCode: 'INVITE-1',
      password: 'secret',
      firstName: 'New',
      lastName: 'Hiker',
      phoneNumber: '555-0100',
      homeAddress: { street: '1 Trail Rd', city: 'Ottawa', province: 'ON', postalCode: 'K1A 0A1' },
      dateOfBirth: '2000-01-01',
      emergencyContactName: 'Emergency Contact',
      emergencyContactPhone: '555-0101',
      skillLevel: 'BEGINNER',
      legalGuardianName: null,
    };

    api.register(requestBody).subscribe();
    const registration = httpTesting.expectOne('/api/auth/register');
    expect(registration.request.method).toBe('POST');
    expect(registration.request.body).toEqual(requestBody);
    registration.flush({
      token: 'new-jwt',
      userId: 'user-456',
      email: requestBody.email,
      role: 'ROLE_HIKER',
    });
  });

  it('restricts profile routes by role via hikerRoleGuard and adminRoleGuard', () => {
    const router = TestBed.inject(Router);
    const dummyRoute = {} as ActivatedRouteSnapshot;
    const dummyState = { url: '/profile/hiker-2' } as RouterStateSnapshot;

    auth.setSession({
      token: 'hiker-jwt',
      userId: 'user-1',
      email: 'hiker@example.com',
      role: 'ROLE_HIKER',
    });

    expect(TestBed.runInInjectionContext(() => hikerRoleGuard(dummyRoute, dummyState))).toBe(true);
    const hikerToAdminRoute = TestBed.runInInjectionContext(() => adminRoleGuard(dummyRoute, dummyState));
    expect(hikerToAdminRoute instanceof UrlTree).toBe(true);
    expect(router.serializeUrl(hikerToAdminRoute as UrlTree)).toBe('/hikes');

    auth.setSession({
      token: 'admin-jwt',
      userId: 'admin-1',
      email: 'admin@example.com',
      role: 'ROLE_ADMIN',
    });

    expect(TestBed.runInInjectionContext(() => adminRoleGuard(dummyRoute, dummyState))).toBe(true);
    const adminToHikerRoute = TestBed.runInInjectionContext(() => hikerRoleGuard(dummyRoute, dummyState));
    expect(adminToHikerRoute instanceof UrlTree).toBe(true);
    expect(router.serializeUrl(adminToHikerRoute as UrlTree)).toBe('/hikes');
  });
});
