import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface TrailOption {
  id: string; name: string; difficulty: string; openSeason: string;
  latitude: number; longitude: number; hikingPermitted: boolean; routePoints: MapPoint[];
}
export interface ManagedHike {
  id: string; title: string; description: string; trailName: string; startDate: string;
  registrationDeadline: string; durationMinutes: number; capacity: number; remainingSpots: number;
  difficulty: string; status: string; latitude: number; longitude: number;
  canCancel: boolean; cancellationReason: string | null; routePoints: MapPoint[];
}
export interface HikeManagement { canCreate: boolean; administrator: boolean; hikes: ManagedHike[]; }
export interface SignedUpHike {
  signUpId: string;
  hikeId: string;
  title: string;
  trailName: string;
  startDate: string;
  latitude: number;
  longitude: number;
  hikeStatus: string;
  signUpStatus: 'CONFIRMED' | 'WAITLISTED' | 'CANCELLED' | string;
  waitlistPosition: number | null;
  canCancel: boolean;
  routePoints: MapPoint[];
}
export interface HikeTriggerResult { selected: number; succeeded: number; failedHikeIds: string[]; }
export type HikeTriggerAction = 'close' | 'reminders';
export interface CreateHikeRequest {
  trailId: string; title: string; description: string; startDate: string; startTime: string;
  durationMinutes: number; registrationDeadline: string; capacity: number;
  meetingLatitude?: number; meetingLongitude?: number;
}

export interface MapPoint { latitude: number; longitude: number; }

@Injectable({ providedIn: 'root' })
export class HikeManagementApi {
  private readonly http = inject(HttpClient);
  overview() { return this.http.get<HikeManagement>('/api/manage/hikes'); }
  signUps() { return this.http.get<SignedUpHike[]>('/api/manage/signups'); }
  cancelSignUp(hikeId: string, signUpId: string) {
    return this.http.delete<void>(`/api/hikes/${hikeId}/signups/${signUpId}`);
  }
  trails() { return this.http.get<TrailOption[]>('/api/manage/trails'); }
  create(request: CreateHikeRequest) { return this.http.post<{ id: string }>('/api/hikes', request); }
  cancel(id: string, reason: string) {
    return this.http.post<{ cancelled: boolean }>(`/api/hikes/${id}/cancel`, { reason });
  }
  closeHikesNow() { return this.http.post<HikeTriggerResult>('/api/admin/triggers/close-hikes', {}); }
  closeHikeNow(id: string) { return this.http.post<HikeTriggerResult>(`/api/admin/triggers/close-hikes/${id}`, {}); }
  sendRemindersNow() { return this.http.post<HikeTriggerResult>('/api/admin/triggers/send-reminders', {}); }
  sendHikeReminderNow(id: string) { return this.http.post<HikeTriggerResult>(`/api/admin/triggers/send-reminders/${id}`, {}); }
}

export function apiErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse) {
    if (error.status === 0) {
      return 'Could not reach the server. Check that the backend is running and try again.';
    }
    const body: unknown = error.error;
    if (typeof body === 'object' && body !== null && 'message' in body && typeof body.message === 'string') {
      return body.message;
    }
  }
  return fallback;
}
