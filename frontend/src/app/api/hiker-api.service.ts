import { HttpClient } from '@angular/common/http';
import { inject, Injectable } from '@angular/core';
import { Observable } from 'rxjs';
import { AddressRequest, SkillLevel } from './auth-api.service';

export type MembershipStatus = 'ACTIVE' | 'EXPIRED' | 'SUSPENDED';
export type OrganizerLevel = 'EASY' | 'MODERATE' | 'DIFFICULT' | 'EXPERT';

export interface LeaderCertificationView {
  id: string;
  certificateNumber: string;
  issueDate: string;
  expiryDate: string;
  organizerLevel: OrganizerLevel;
}

export interface HikerView {
  id: string;
  userAccountId: string;
  firstName: string;
  lastName: string;
  email: string;
  phoneNumber: string;
  dateOfBirth: string;
  skillLevel: SkillLevel;
  membershipStatus: MembershipStatus;
  homeAddress: AddressRequest;
  emergencyContactName: string;
  emergencyContactPhone: string;
  legalGuardianName: string | null;
  organizerLevel: OrganizerLevel | null;
  certification: LeaderCertificationView | null;
}

export interface UpdateHikerRequest {
  emailAddress: string;
  firstName: string;
  lastName: string;
  phoneNum: string;
  homeAddress: AddressRequest;
  dateOfBirth: string;
  emergencyContactName: string;
  emergencyContactNum: string;
  skillLevel: SkillLevel;
}

export interface UpdateMembershipStatusRequest {
  status: MembershipStatus;
}

export interface RecordLeaderCertificationRequest {
  certificateNumber: string;
  issueDate: string;
  expiryDate: string;
  organizerLevel: OrganizerLevel;
}

@Injectable({ providedIn: 'root' })
export class HikerApiService {
  private readonly http = inject(HttpClient);
  private readonly baseUrl = '/api/hikers';

  getMyProfile(): Observable<HikerView> {
    return this.http.get<HikerView>(`${this.baseUrl}/me`);
  }

  updateMyProfile(request: UpdateHikerRequest): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/me`, request);
  }

  listHikers(): Observable<HikerView[]> {
    return this.http.get<HikerView[]>(this.baseUrl);
  }

  getHiker(hikerId: string): Observable<HikerView> {
    return this.http.get<HikerView>(`${this.baseUrl}/${hikerId}`);
  }

  updateHiker(hikerId: string, request: UpdateHikerRequest): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${hikerId}`, request);
  }

  updateMembershipStatus(
    hikerId: string,
    request: UpdateMembershipStatusRequest,
  ): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${hikerId}/membership-status`, request);
  }

  recordLeaderCertification(
    hikerId: string,
    request: RecordLeaderCertificationRequest,
  ): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/${hikerId}/leader-certification`, request);
  }
}

