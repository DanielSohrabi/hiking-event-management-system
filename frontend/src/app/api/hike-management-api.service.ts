import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface TrailOption {
  id: string; name: string; difficulty: string; openSeason: string;
  latitude: number; longitude: number; hikingPermitted: boolean;
}
export interface ManagedHike {
  id: string; title: string; description: string; trailName: string; startDate: string;
  registrationDeadline: string; durationMinutes: number; capacity: number; remainingSpots: number;
  difficulty: string; status: string; latitude: number; longitude: number;
  canCancel: boolean; cancellationReason: string | null;
}
export interface HikeManagement { canCreate: boolean; administrator: boolean; hikes: ManagedHike[]; }
export interface CreateHikeRequest {
  trailId: string; title: string; description: string; startDate: string; startTime: string;
  durationMinutes: number; registrationDeadline: string; capacity: number;
}

@Injectable({ providedIn: 'root' })
export class HikeManagementApi {
  private readonly http = inject(HttpClient);
  overview() { return this.http.get<HikeManagement>('/api/manage/hikes'); }
  trails() { return this.http.get<TrailOption[]>('/api/manage/trails'); }
  create(request: CreateHikeRequest) { return this.http.post<{ id: string }>('/api/hikes', request); }
  cancel(id: string, reason: string) {
    return this.http.post<{ cancelled: boolean }>(`/api/hikes/${id}/cancel`, { reason });
  }
}
