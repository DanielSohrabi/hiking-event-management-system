import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type HikeSignUpStatus = 'CONFIRMED' | 'WAITLISTED';

export interface HikeBrowseResponse {
  id: string;
  title: string;
  description: string;
  trailName: string;
  startDate: string;
  registrationDeadline: string;
  durationMinutes: number;
  capacity: number;
  remainingSpots: number;
  difficulty: string;
  status: string;
  latitude: number;
  longitude: number;
  userSignUpStatus: HikeSignUpStatus | null;
  userWaitlistPosition: number | null;
}

export interface HikeSignUpState {
  signUpStatus: HikeSignUpStatus;
  waitlistPosition: number | null;
}

export interface SignUpHikeResponse extends HikeSignUpState {
  signUpId: string;
  hikeStatus: string;
}

@Injectable({ providedIn: 'root' })
export class HikeApiService {
  private readonly http = inject(HttpClient);

  browse(): Observable<HikeBrowseResponse[]> {
    return this.http.get<HikeBrowseResponse[]>('/api/hikes');
  }

  get(hikeId: string): Observable<HikeBrowseResponse> {
    return this.http.get<HikeBrowseResponse>(`/api/hikes/${hikeId}`);
  }

  signUp(hikeId: string): Observable<SignUpHikeResponse> {
    return this.http.post<SignUpHikeResponse>(`/api/hikes/${hikeId}/signups`, {});
  }
}
