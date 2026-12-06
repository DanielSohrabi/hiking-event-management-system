import { provideHttpClient, withInterceptors } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { AuthApiService } from '../../api/auth-api.service';
import { AuthService, authInterceptor } from '../../auth';
import { SignOutPage } from './auth-pages';

describe('sign out page', () => {
  let auth: AuthService;
  let http: HttpTestingController;

  beforeEach(() => {
    sessionStorage.clear();
    TestBed.configureTestingModule({
      imports: [SignOutPage],
      providers: [
        AuthApiService,
        AuthService,
        provideRouter([]),
        provideHttpClient(withInterceptors([authInterceptor])),
        provideHttpClientTesting(),
      ],
    });
    auth = TestBed.inject(AuthService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('revokes the server token before clearing the local session', () => {
    auth.setSession({
      token: 'valid-session-token',
      userId: 'hiker-1',
      email: 'hiker@example.com',
      role: 'ROLE_HIKER',
    });

    const fixture = TestBed.createComponent(SignOutPage);
    fixture.detectChanges();

    const request = http.expectOne('/api/auth/logout');
    expect(request.request.method).toBe('POST');
    expect(request.request.headers.get('Authorization')).toBe('Bearer valid-session-token');
    expect(auth.loggedIn()).toBe(true);

    request.flush(null);
    fixture.detectChanges();

    expect(auth.loggedIn()).toBe(false);
    expect(fixture.nativeElement.textContent).toContain('You have been signed out.');
  });
});
