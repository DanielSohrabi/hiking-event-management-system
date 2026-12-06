import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

export type HikeDifficulty = 'EASY' | 'MODERATE' | 'DIFFICULT' | 'MOST_DIFFICULT';
export type HikeStatus = 'OPEN' | 'FULL' | 'CLOSED' | 'CANCELLED';
export interface HikeMapPoint { latitude: number; longitude: number; }

/** Mirrors the backend HikeResultDto returned by GET /api/hikes. */
export interface HikeResult {
  id: string;
  title: string;
  description: string;
  trailName: string;
  difficulty: string;
  meetingPointName: string;
  startDateTime: string;
  durationMinutes: number;
  registrationDeadline: string;
  organizerName: string;
  status: HikeStatus | string;
  capacity: number;
  remainingSpots: number;
  isOrganizer: boolean;
  isParticipating: boolean;
  userSignUpStatus?: 'CONFIRMED' | 'WAITLISTED' | null;
  userWaitlistPosition?: number | null;
  routePoints: HikeMapPoint[];
  meetingLatitude: number;
  meetingLongitude: number;
}

export interface HikeFilters {
  trailName?: string;
  /** yyyy-MM-dd, as produced by <input type="date"> */
  date?: string;
  difficulty?: HikeDifficulty | '';
}

@Injectable({ providedIn: 'root' })
export class HikesApi {
  private readonly http = inject(HttpClient);

  /** Open and full hikes sorted by date. Public; a signed-in hiker's token adds skill-level filtering. */
  search(filters: HikeFilters = {}): Observable<HikeResult[]> {
    let params = new HttpParams();
    const trailName = filters.trailName?.trim();
    if (trailName) params = params.set('trailName', trailName);
    if (filters.date) params = params.set('date', filters.date);
    if (filters.difficulty) params = params.set('difficulty', filters.difficulty);
    return this.http.get<HikeResult[]>('/api/hikes', { params });
  }
}
