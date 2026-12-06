import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export interface ReportTrail { id: string; name: string; }
export interface TrailUsageQuery { trailId: string; startDate: string; endDate: string; }
export interface TrailUsageReport extends TrailUsageQuery {
  trailName: string;
  generatedDate: string;
  numHikes: number;
  numParticipants: number;
  numCancelledHikes: number;
}

@Injectable({ providedIn: 'root' })
export class TrailUsageApi {
  private readonly http = inject(HttpClient);
  trails() { return this.http.get<ReportTrail[]>('/api/admin/reports/trail-usage/trails'); }
  generate(query: TrailUsageQuery) {
    return this.http.get<TrailUsageReport>('/api/admin/reports/trail-usage', { params: { ...query } });
  }
}
