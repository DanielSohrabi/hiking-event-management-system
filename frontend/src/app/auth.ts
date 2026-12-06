import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { Injectable, computed, inject, signal } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { catchError, map, of, throwError } from 'rxjs';
import { AuthApiService, AuthResponse, CurrentUserResponse } from './api/auth-api.service';

const STORAGE_KEY = 'pathfinder-auth';

@Injectable({ providedIn: 'root' })
export class AuthService {
  private readonly session = signal<AuthResponse | null>(loadSession());

  readonly user = this.session.asReadonly();
  readonly token = computed(() => this.session()?.token ?? null);
  readonly loggedIn = computed(() => this.session() !== null);

  setSession(session: AuthResponse): void {
    sessionStorage.setItem(STORAGE_KEY, JSON.stringify(session));
    this.session.set(session);
  }

  updateIdentity(identity: CurrentUserResponse): void {
    const session = this.session();
    if (!session) return;
    this.setSession({ ...session, ...identity });
  }

  clear(): void {
    sessionStorage.removeItem(STORAGE_KEY);
    this.session.set(null);
  }
}

function loadSession(): AuthResponse | null {
  const raw = sessionStorage.getItem(STORAGE_KEY);
  if (!raw) return null;

  try {
    const value: unknown = JSON.parse(raw);
    if (isAuthResponse(value)) return value;
  } catch (error) {
    if (!(error instanceof SyntaxError)) throw error;
  }

  sessionStorage.removeItem(STORAGE_KEY);
  return null;
}

function isAuthResponse(value: unknown): value is AuthResponse {
  return (
    typeof value === 'object' &&
    value !== null &&
    'token' in value &&
    typeof value.token === 'string' &&
    'userId' in value &&
    typeof value.userId === 'string' &&
    'email' in value &&
    typeof value.email === 'string' &&
    'role' in value &&
    typeof value.role === 'string'
  );
}

export const authGuard: CanActivateFn = (_route, state) => {
  const auth = inject(AuthService);
  const router = inject(Router);
  if (!auth.loggedIn()) {
    return router.createUrlTree(['/sign-in'], { queryParams: { returnUrl: state.url } });
  }

  return inject(AuthApiService).me().pipe(
    map((identity) => {
      auth.updateIdentity(identity);
      return true;
    }),
    catchError((error: unknown) => {
      if (error instanceof HttpErrorResponse && error.status === 401) {
        return of(router.createUrlTree(['/sign-in'], { queryParams: { returnUrl: state.url } }));
      }
      return throwError(() => error);
    }),
  );
};

export const hikerRoleGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.user()?.role === 'ROLE_HIKER' || inject(Router).createUrlTree(['/hikes']);
};

export const adminRoleGuard: CanActivateFn = () => {
  const auth = inject(AuthService);
  return auth.user()?.role === 'ROLE_ADMIN' || inject(Router).createUrlTree(['/hikes']);
};

export const authInterceptor: HttpInterceptorFn = (req, next) => {
  if (!req.url.startsWith('/api/')) return next(req);

  const auth = inject(AuthService);
  const isAuthSubmission = req.url === '/api/auth/login' || req.url === '/api/auth/register';
  const token = auth.token();
  const authenticatedRequest = token
    ? req.clone({ setHeaders: { Authorization: `Bearer ${token}` } })
    : req;

  return next(authenticatedRequest).pipe(
    catchError((error: unknown) => {
      if (token && !isAuthSubmission && error instanceof HttpErrorResponse && error.status === 401) {
        auth.clear();
      }
      return throwError(() => error);
    }),
  );
};

