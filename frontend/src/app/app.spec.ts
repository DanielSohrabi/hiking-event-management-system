import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { App } from './app';
import { AuthService } from './auth';

describe('App', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [App],
      providers: [provideRouter([])],
    })
      .compileComponents();
  });

  it('should create the app', () => {
    const fixture = TestBed.createComponent(App);
    const app = fixture.componentInstance;
    expect(app).toBeTruthy();
  });

  it('should render the PathFinder navigation shell', async () => {
    const fixture = TestBed.createComponent(App);
    await fixture.whenStable();
    const compiled = fixture.nativeElement as HTMLElement;
    expect(compiled.querySelector('.brand')?.textContent).toContain('PathFinder');
    expect(compiled.querySelector('router-outlet')).toBeTruthy();
  });

  it('shows the Users link only when signed in as an administrator', () => {
    const auth = TestBed.inject(AuthService);
    const fixture = TestBed.createComponent(App);

    auth.setSession({ token: 'hiker-jwt', userId: 'u1', email: 'h@example.com', role: 'ROLE_HIKER', organizer: false });
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).not.toContain('Users');
    expect(fixture.nativeElement.textContent).not.toContain('Trail Usage Report');
    expect(fixture.nativeElement.textContent).toContain('My Profile');
    expect(fixture.nativeElement.textContent).toContain('My Hikes');

    auth.setSession({ token: 'admin-jwt', userId: 'a1', email: 'a@example.com', role: 'ROLE_ADMIN' });
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Users');
    expect(fixture.nativeElement.textContent).toContain('Trail Usage Report');
    expect(fixture.nativeElement.textContent).not.toContain('My Profile');
    auth.clear();
  });
});
