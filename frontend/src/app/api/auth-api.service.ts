import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface AddressRequest {
  street: string;
  city: string;
  province: string;
  postalCode: string;
}

export type SkillLevel = 'BEGINNER' | 'INTERMEDIATE' | 'ADVANCED' | 'EXPERT';

export interface RegisterHikerRequest {
  email: string;
  invitationCode: string;
  password: string;
  firstName: string;
  lastName: string;
  phoneNumber: string;
  homeAddress: AddressRequest;
  dateOfBirth: string;
  emergencyContactName: string;
  emergencyContactPhone: string;
  skillLevel: SkillLevel;
  legalGuardianName: string | null;
}

export interface AuthResponse {
  token: string;
  userId: string;
  email: string;
  role: string;
  organizer?: boolean;
}

export interface CurrentUserResponse {
  userId: string;
  email: string;
  role: string;
  organizer?: boolean;
}

@Injectable({ providedIn: 'root' })
export class AuthApiService {
  private readonly http = inject(HttpClient);
  private readonly endpoint = '/api/auth';

  login(request: LoginRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.endpoint}/login`, request);
  }

  register(request: RegisterHikerRequest): Observable<AuthResponse> {
    return this.http.post<AuthResponse>(`${this.endpoint}/register`, request);
  }

  me(): Observable<CurrentUserResponse> {
    return this.http.get<CurrentUserResponse>(`${this.endpoint}/me`);
  }

  logout(): Observable<void> {
    return this.http.post<void>(`${this.endpoint}/logout`, {});
  }
}
