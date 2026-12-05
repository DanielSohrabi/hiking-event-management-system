import { NgTemplateOutlet } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, DestroyRef, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { FormsModule } from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute } from '@angular/router';
import { Observable, switchMap } from 'rxjs';
import { AddressRequest, SkillLevel } from '../../api/auth-api.service';
import {
  HikerApiService,
  HikerView,
  MembershipStatus,
  OrganizerLevel,
  RecordLeaderCertificationRequest,
  UpdateHikerRequest,
} from '../../api/hiker-api.service';
import { AuthService } from '../../auth';
import { calculateAge, CANADIAN_PROVINCES, isValidPhoneNumber } from '../auth/auth-pages';

type ScalarFieldKey =
  | 'emailAddress'
  | 'firstName'
  | 'lastName'
  | 'phoneNum'
  | 'dateOfBirth'
  | 'emergencyContactName'
  | 'emergencyContactNum';

type PersonalFieldKey = ScalarFieldKey | 'homeAddress' | 'skillLevel';

interface ScalarFieldDescriptor {
  key: ScalarFieldKey;
  label: string;
  type: 'text' | 'email' | 'tel' | 'date';
  autocomplete?: string;
}

const PRE_ADDRESS_FIELDS: ScalarFieldDescriptor[] = [
  { key: 'emailAddress', label: 'Email', type: 'email', autocomplete: 'email' },
  { key: 'firstName', label: 'First name', type: 'text', autocomplete: 'given-name' },
  { key: 'lastName', label: 'Last name', type: 'text', autocomplete: 'family-name' },
  { key: 'phoneNum', label: 'Phone', type: 'tel', autocomplete: 'tel' },
];

const POST_ADDRESS_FIELDS: ScalarFieldDescriptor[] = [
  { key: 'dateOfBirth', label: 'Date of birth', type: 'date' },
  { key: 'emergencyContactName', label: 'Emergency contact name', type: 'text' },
  { key: 'emergencyContactNum', label: 'Emergency contact phone', type: 'tel' },
];

const SKILL_LEVELS: SkillLevel[] = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'];
const MEMBERSHIP_STATUSES: MembershipStatus[] = ['ACTIVE', 'EXPIRED', 'SUSPENDED'];
const ORGANIZER_LEVELS: OrganizerLevel[] = ['EASY', 'MODERATE', 'DIFFICULT', 'EXPERT'];
const EMAIL_PATTERN = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

@Component({
  selector: 'app-hiker-profile-page',
  imports: [
    FormsModule,
    MatAutocompleteModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    NgTemplateOutlet,
  ],
  template: `
    <section class="profile-page">
      @if (loading()) {
        <p role="status" aria-live="polite">Loading profile…</p>
      } @else if (loadError()) {
        <div class="error-banner" role="alert">
          <p>{{ loadError() }}</p>
          <button mat-button type="button" (click)="loadProfile()">Try again</button>
        </div>
      } @else if (profile(); as currentProfile) {
        <p class="eyebrow">{{ isAdmin() ? 'Administrator · Hiker Profile' : 'Your account' }}</p>
        <h1 class="page-heading">
          {{ isAdmin() ? currentProfile.firstName + ' ' + currentProfile.lastName : 'My Profile' }}
        </h1>
        <p class="page-intro">
          {{
            isAdmin()
              ? 'Review and manage personal details, membership status, and leader certification.'
              : 'Review and update your personal details and emergency contact information.'
          }}
        </p>

        <mat-card class="section-card">
          <mat-card-content>
            <h2 class="card-heading">Personal Details</h2>

            @if (personalError()) {
              <p class="error-banner" role="alert">{{ personalError() }}</p>
            }
            @if (personalSuccess()) {
              <p class="success-banner" role="status">{{ personalSuccess() }}</p>
            }

            <ng-template #scalarFieldTpl let-field>
              <div class="field-item">
                <span class="field-label">
                  {{ field.label }}
                  @if (isFieldModifiedOrEditing(field.key)) {
                    <span class="modified-badge">modified</span>
                  }
                </span>

                @if (isEditing(field.key)) {
                  <div class="field-box field-box--modified">
                    <mat-form-field appearance="outline" class="full-width">
                      <mat-label>{{ field.label }}</mat-label>
                      <input
                        matInput
                        [type]="field.type"
                        [name]="field.key"
                        [attr.autocomplete]="field.autocomplete ?? null"
                        [max]="field.type === 'date' ? today : null"
                        [ngModel]="scalarDraft(field.key)"
                        (ngModelChange)="setScalarDraft(field.key, $event)"
                      />
                    </mat-form-field>
                    @if (scalarDraftError(field.key); as err) {
                      <p class="field-error" role="alert">{{ err }}</p>
                    }
                  </div>
                  <div class="field-actions">
                    <button
                      mat-flat-button
                      color="primary"
                      type="button"
                      [disabled]="savingPersonal() || !!scalarDraftError(field.key)"
                      (click)="acceptScalar(field.key)"
                    >
                      Accept
                    </button>
                    <button
                      mat-button
                      type="button"
                      [disabled]="savingPersonal()"
                      (click)="cancelEdit(field.key)"
                    >
                      Cancel
                    </button>
                  </div>
                } @else {
                  <div class="field-box" [class.field-box--modified]="isFieldModified(field.key)">
                    {{ displayScalar(field.key) }}
                  </div>
                  <div class="field-actions">
                    <button
                      mat-stroked-button
                      type="button"
                      [disabled]="savingPersonal()"
                      [attr.aria-label]="'Edit ' + field.label"
                      (click)="startScalarEdit(field.key)"
                    >
                      Edit
                    </button>
                  </div>
                }
              </div>
            </ng-template>

            <div class="two-col">
              @for (field of preAddressFields; track field.key) {
                <ng-container *ngTemplateOutlet="scalarFieldTpl; context: { $implicit: field }" />
              }

              <div class="field-item">
                <span class="field-label">
                  Home address
                  @if (isFieldModifiedOrEditing('homeAddress')) {
                    <span class="modified-badge">modified</span>
                  }
                </span>

                @if (isEditing('homeAddress')) {
                  @if (addressDraft(); as draft) {
                    <div class="field-box field-box--modified address-edit-grid">
                      <mat-form-field appearance="outline">
                        <mat-label>Street</mat-label>
                        <input
                          matInput
                          name="street"
                          autocomplete="street-address"
                          [ngModel]="draft.street"
                          (ngModelChange)="updateAddressDraft('street', $event)"
                        />
                      </mat-form-field>
                      <mat-form-field appearance="outline">
                        <mat-label>City</mat-label>
                        <input
                          matInput
                          name="city"
                          autocomplete="address-level2"
                          [ngModel]="draft.city"
                          (ngModelChange)="updateAddressDraft('city', $event)"
                        />
                      </mat-form-field>
                      <mat-form-field appearance="outline">
                        <mat-label>Province</mat-label>
                        <input
                          matInput
                          name="province"
                          autocomplete="address-level1"
                          [ngModel]="draft.province"
                          (ngModelChange)="updateAddressDraft('province', $event)"
                          [matAutocomplete]="provinceOptions"
                        />
                        <mat-autocomplete #provinceOptions="matAutocomplete">
                          @for (province of filteredProvinces(); track province) {
                            <mat-option [value]="province">{{ province }}</mat-option>
                          }
                        </mat-autocomplete>
                      </mat-form-field>
                      <mat-form-field appearance="outline">
                        <mat-label>Postal code</mat-label>
                        <input
                          matInput
                          name="postalCode"
                          autocomplete="postal-code"
                          [ngModel]="draft.postalCode"
                          (ngModelChange)="updateAddressDraft('postalCode', $event)"
                        />
                      </mat-form-field>
                      @if (addressDraftError(); as err) {
                        <p class="field-error address-span" role="alert">{{ err }}</p>
                      }
                    </div>
                  }
                  <div class="field-actions">
                    <button
                      mat-flat-button
                      color="primary"
                      type="button"
                      [disabled]="savingPersonal() || !!addressDraftError()"
                      (click)="acceptAddress()"
                    >
                      Accept
                    </button>
                    <button
                      mat-button
                      type="button"
                      [disabled]="savingPersonal()"
                      (click)="cancelEdit('homeAddress')"
                    >
                      Cancel
                    </button>
                  </div>
                } @else {
                  <div class="field-box" [class.field-box--modified]="isFieldModified('homeAddress')">
                    {{ formatAddress(staged().homeAddress) }}
                  </div>
                  <div class="field-actions">
                    <button
                      mat-stroked-button
                      type="button"
                      [disabled]="savingPersonal()"
                      aria-label="Edit Home address"
                      (click)="startAddressEdit()"
                    >
                      Edit
                    </button>
                  </div>
                }
              </div>

              @for (field of postAddressFields; track field.key) {
                <ng-container *ngTemplateOutlet="scalarFieldTpl; context: { $implicit: field }" />
              }

              <div class="field-item">
                <span class="field-label">
                  Skill level
                  @if (isFieldModifiedOrEditing('skillLevel')) {
                    <span class="modified-badge">modified</span>
                  }
                </span>

                @if (isEditing('skillLevel')) {
                  <div class="field-box field-box--modified">
                    <mat-form-field appearance="outline" class="full-width">
                      <mat-label>Skill level</mat-label>
                      <mat-select
                        name="skillLevel"
                        [ngModel]="skillDraft()"
                        (ngModelChange)="skillDraft.set($event)"
                      >
                        @for (level of skillLevels; track level) {
                          <mat-option [value]="level">{{ formatEnumLabel(level) }}</mat-option>
                        }
                      </mat-select>
                    </mat-form-field>
                  </div>
                  <div class="field-actions">
                    <button
                      mat-flat-button
                      color="primary"
                      type="button"
                      [disabled]="savingPersonal()"
                      (click)="acceptSkillLevel()"
                    >
                      Accept
                    </button>
                    <button
                      mat-button
                      type="button"
                      [disabled]="savingPersonal()"
                      (click)="cancelEdit('skillLevel')"
                    >
                      Cancel
                    </button>
                  </div>
                } @else {
                  <div class="field-box" [class.field-box--modified]="isFieldModified('skillLevel')">
                    {{ formatEnumLabel(staged().skillLevel) }}
                  </div>
                  <div class="field-actions">
                    <button
                      mat-stroked-button
                      type="button"
                      [disabled]="savingPersonal()"
                      aria-label="Edit Skill level"
                      (click)="startSkillEdit()"
                    >
                      Edit
                    </button>
                  </div>
                }
              </div>
            </div>

            @if (currentProfile.legalGuardianName) {
              <p class="guardian-note">
                Legal guardian on file: <strong>{{ currentProfile.legalGuardianName }}</strong>
              </p>
            }

            @if (hasOpenEdits()) {
              <p class="muted-hint">Accept or cancel active field edits before saving changes.</p>
            }

            <div class="form-actions personal-save-bar">
              <button
                mat-flat-button
                color="primary"
                type="button"
                [disabled]="savingPersonal() || hasOpenEdits() || !hasStagedChanges()"
                (click)="savePersonalChanges()"
              >
                {{ savingPersonal() ? 'Saving…' : 'Save Changes' }}
              </button>
              <button
                mat-button
                type="button"
                [disabled]="savingPersonal() || (!hasOpenEdits() && !hasStagedChanges())"
                (click)="discardAllPersonalChanges()"
              >
                Cancel
              </button>
            </div>
          </mat-card-content>
        </mat-card>

        <h2 class="section-title">Membership &amp; Certification</h2>

        @if (!isAdmin()) {
          <mat-card class="section-card">
            <mat-card-content>
              <dl class="detail-grid">
                <dt>Membership status</dt>
                <dd>
                  <span [class]="statusBadgeClass(currentProfile.membershipStatus)">
                    {{ formatEnumLabel(currentProfile.membershipStatus) }}
                  </span>
                </dd>
                <dt>Certificate number</dt>
                <dd>{{ currentProfile.certification?.certificateNumber ?? 'Not on file' }}</dd>
                <dt>Issue date</dt>
                <dd>
                  {{
                    currentProfile.certification
                      ? formatDisplayDate(currentProfile.certification.issueDate)
                      : '—'
                  }}
                </dd>
                <dt>Expiry date</dt>
                <dd>
                  {{
                    currentProfile.certification
                      ? formatDisplayDate(currentProfile.certification.expiryDate)
                      : '—'
                  }}
                </dd>
                <dt>Organizer level</dt>
                <dd>
                  {{ currentProfile.organizerLevel ? formatEnumLabel(currentProfile.organizerLevel) : '—' }}
                </dd>
              </dl>
            </mat-card-content>
          </mat-card>
        } @else {
          <div class="admin-grid">
            <mat-card class="section-card">
              <mat-card-content>
                <h3 class="sub-heading">Update Membership Status</h3>
                <p class="current-meta">
                  Current status:
                  <span [class]="statusBadgeClass(currentProfile.membershipStatus)">
                    {{ formatEnumLabel(currentProfile.membershipStatus) }}
                  </span>
                </p>
                @if (statusError()) {
                  <p class="error-banner" role="alert">{{ statusError() }}</p>
                }
                @if (statusSuccess()) {
                  <p class="success-banner" role="status">{{ statusSuccess() }}</p>
                }
                <mat-form-field appearance="outline" class="full-width">
                  <mat-label>Membership status</mat-label>
                  <mat-select
                    name="adminMembershipStatus"
                    [ngModel]="adminStatus()"
                    (ngModelChange)="adminStatus.set($event)"
                  >
                    @for (status of membershipStatuses; track status) {
                      <mat-option [value]="status">{{ formatEnumLabel(status) }}</mat-option>
                    }
                  </mat-select>
                </mat-form-field>
                <div class="form-actions">
                  <button
                    mat-flat-button
                    color="primary"
                    type="button"
                    [disabled]="savingStatus() || adminStatus() === currentProfile.membershipStatus"
                    (click)="updateMembershipStatus()"
                  >
                    {{ savingStatus() ? 'Updating…' : 'Update Status' }}
                  </button>
                </div>
              </mat-card-content>
            </mat-card>

            <mat-card class="section-card">
              <mat-card-content>
                <h3 class="sub-heading">Record Leader Certification</h3>
                @if (certError()) {
                  <p class="error-banner" role="alert">{{ certError() }}</p>
                }
                @if (certSuccess()) {
                  <p class="success-banner" role="status">{{ certSuccess() }}</p>
                }
                <mat-form-field appearance="outline" class="full-width">
                  <mat-label>Certificate number</mat-label>
                  <input
                    matInput
                    name="certificateNumber"
                    [ngModel]="certNumber()"
                    (ngModelChange)="certNumber.set($event)"
                    required
                  />
                </mat-form-field>
                <div class="two-col">
                  <mat-form-field appearance="outline">
                    <mat-label>Issue date</mat-label>
                    <input
                      matInput
                      type="date"
                      name="issueDate"
                      [ngModel]="certIssueDate()"
                      (ngModelChange)="certIssueDate.set($event)"
                      required
                    />
                  </mat-form-field>
                  <mat-form-field appearance="outline">
                    <mat-label>Expiry date</mat-label>
                    <input
                      matInput
                      type="date"
                      name="expiryDate"
                      [ngModel]="certExpiryDate()"
                      (ngModelChange)="certExpiryDate.set($event)"
                      required
                    />
                  </mat-form-field>
                </div>
                @if (certDateError(); as dateErr) {
                  <p class="field-error" role="alert">{{ dateErr }}</p>
                }
                <mat-form-field appearance="outline" class="full-width">
                  <mat-label>Organizer level</mat-label>
                  <mat-select
                    name="organizerLevel"
                    [ngModel]="certOrganizerLevel()"
                    (ngModelChange)="certOrganizerLevel.set($event)"
                    required
                  >
                    @for (level of organizerLevels; track level) {
                      <mat-option [value]="level">{{ formatEnumLabel(level) }}</mat-option>
                    }
                  </mat-select>
                </mat-form-field>
                <div class="form-actions">
                  <button
                    mat-flat-button
                    color="primary"
                    type="button"
                    [disabled]="savingCert() || !isCertFormValid()"
                    (click)="recordCertification()"
                  >
                    {{ savingCert() ? 'Recording…' : 'Record Certification' }}
                  </button>
                </div>
              </mat-card-content>
            </mat-card>
          </div>
        }
      }
    </section>
  `,
  styles: `
    .profile-page {
      max-width: 60rem;
    }
    .eyebrow {
      margin: 0 0 0.75rem;
      color: #397455;
      font-size: 0.8rem;
      font-weight: 750;
      letter-spacing: 0.12em;
      text-transform: uppercase;
    }
    .section-card {
      border: 1px solid #e3e8e4;
    }
    mat-card-content {
      padding: 1.5rem !important;
    }
    .card-heading,
    .sub-heading {
      margin: 0 0 1rem;
      color: #173a2c;
    }
    .card-heading {
      font-size: 1.2rem;
    }
    .sub-heading {
      font-size: 1.05rem;
    }
    .two-col,
    .admin-grid {
      display: grid;
      grid-template-columns: repeat(2, minmax(0, 1fr));
      gap: 1rem 1.25rem;
    }
    .field-item {
      display: flex;
      flex-direction: column;
      gap: 0.45rem;
    }
    .field-label {
      display: inline-flex;
      align-items: center;
      gap: 0.5rem;
      color: #36493d;
      font-size: 0.85rem;
      font-weight: 650;
    }
    .field-box {
      min-height: 2.75rem;
      padding: 0.65rem 0.85rem;
      border: 1px solid #d5ded8;
      border-radius: 0.4rem;
      background: #f7f9f7;
      color: #1b2b23;
      line-height: 1.45;
      word-break: break-word;
    }
    .field-box--modified {
      border: 2px dashed #236548;
      background: #edf7ef;
    }
    .modified-badge {
      display: inline-block;
      padding: 0.1rem 0.55rem;
      border-radius: 999px;
      background: #173a2c;
      color: #fff;
      font-size: 0.72rem;
      font-weight: 600;
      letter-spacing: 0.02em;
    }
    .field-actions {
      display: flex;
      flex-wrap: wrap;
      gap: 0.5rem;
    }
    .address-edit-grid {
      display: grid;
      grid-template-columns: repeat(2, minmax(0, 1fr));
      gap: 0.5rem 0.75rem;
    }
    .address-span {
      grid-column: 1 / -1;
    }
    .full-width {
      width: 100%;
    }
    .field-error {
      margin: 0.25rem 0 0;
      color: #9c2525;
      font-size: 0.82rem;
    }
    .guardian-note {
      margin: 1.25rem 0 0;
      color: #536159;
      font-size: 0.92rem;
    }
    .muted-hint {
      margin: 1rem 0 0;
      color: #617168;
      font-size: 0.88rem;
    }
    .personal-save-bar {
      margin-top: 1.25rem;
      padding-top: 1rem;
      border-top: 1px solid #e3e8e4;
    }
    .detail-grid {
      display: grid;
      grid-template-columns: minmax(10rem, 0.35fr) 1fr;
      gap: 0.85rem 1rem;
      margin: 0;
    }
    .detail-grid dt {
      color: #617168;
    }
    .detail-grid dd {
      margin: 0;
      color: #173a2c;
      font-weight: 600;
    }
    .current-meta {
      display: flex;
      align-items: center;
      gap: 0.5rem;
      margin: 0 0 1rem;
      color: #536159;
    }
    .status-badge {
      display: inline-block;
      padding: 0.15rem 0.65rem;
      border: 1px solid #658370;
      border-radius: 999px;
      font-size: 0.82rem;
      font-weight: 600;
    }
    .status-badge--active {
      border-color: #397455;
      background: #edf7ef;
      color: #236548;
    }
    .status-badge--expired {
      border-color: #c7862b;
      background: #fff8e9;
      color: #8c5812;
    }
    .status-badge--suspended {
      border-color: #a32d25;
      background: #fff0ef;
      color: #9c2525;
    }
    .error-banner,
    .success-banner {
      margin: 0 0 1rem;
      padding: 0.75rem 1rem;
      border-left: 4px solid;
      border-radius: 0.25rem;
    }
    .error-banner {
      border-color: #a32d25;
      background: #fff0ef;
      color: #76251f;
    }
    .error-banner p {
      margin: 0 0 0.5rem;
    }
    .success-banner {
      border-color: #397455;
      background: #edf7ef;
      color: #28573d;
    }
    @media (max-width: 700px) {
      .two-col,
      .admin-grid,
      .address-edit-grid,
      .detail-grid {
        grid-template-columns: 1fr;
      }
      .detail-grid dd {
        margin-bottom: 0.5rem;
      }
    }
  `,
})
export class HikerProfilePage {
  private readonly api = inject(HikerApiService);
  private readonly auth = inject(AuthService);
  private readonly route = inject(ActivatedRoute);
  private readonly destroyRef = inject(DestroyRef);

  protected readonly preAddressFields = PRE_ADDRESS_FIELDS;
  protected readonly postAddressFields = POST_ADDRESS_FIELDS;
  protected readonly skillLevels = SKILL_LEVELS;
  protected readonly membershipStatuses = MEMBERSHIP_STATUSES;
  protected readonly organizerLevels = ORGANIZER_LEVELS;
  protected readonly today = localDateInputValue(new Date());

  protected readonly routeHikerId = signal<string | null>(null);
  protected readonly isAdmin = computed(() => this.auth.user()?.role === 'ROLE_ADMIN');

  readonly profile = signal<HikerView | null>(null);
  readonly loading = signal(true);
  readonly loadError = signal('');

  protected readonly staged = signal<UpdateHikerRequest>(emptyRequest());
  protected readonly editingFields = signal<Partial<Record<PersonalFieldKey, boolean>>>({});
  protected readonly scalarDrafts = signal<Partial<Record<ScalarFieldKey, string>>>({});
  protected readonly addressDraft = signal<AddressRequest | null>(null);
  protected readonly skillDraft = signal<SkillLevel>('BEGINNER');

  readonly savingPersonal = signal(false);
  readonly personalError = signal('');
  readonly personalSuccess = signal('');

  readonly adminStatus = signal<MembershipStatus>('ACTIVE');
  readonly savingStatus = signal(false);
  readonly statusError = signal('');
  readonly statusSuccess = signal('');

  readonly certNumber = signal('');
  readonly certIssueDate = signal('');
  readonly certExpiryDate = signal('');
  readonly certOrganizerLevel = signal<OrganizerLevel | ''>('');
  readonly savingCert = signal(false);
  readonly certError = signal('');
  readonly certSuccess = signal('');

  protected readonly filteredProvinces = computed(() => {
    const query = (this.addressDraft()?.province ?? '').trim().toLowerCase();
    return CANADIAN_PROVINCES.filter((province) => province.toLowerCase().includes(query));
  });

  constructor() {
    this.route.paramMap.pipe(takeUntilDestroyed(this.destroyRef)).subscribe((params) => {
      this.routeHikerId.set(params.get('hikerId'));
      this.loadProfile();
    });
  }

  protected loadProfile(): void {
    const hikerId = this.routeHikerId();
    if (this.isAdmin() && !hikerId) {
      this.loading.set(false);
      this.loadError.set('Select a hiker from the Users list to view their profile.');
      return;
    }

    this.loading.set(true);
    this.loadError.set('');
    this.personalError.set('');
    this.personalSuccess.set('');
    this.statusError.set('');
    this.statusSuccess.set('');
    this.certError.set('');
    this.certSuccess.set('');

    this.fetchTargetProfile(hikerId).subscribe({
      next: (hiker) => {
        this.applyLoadedProfile(hiker);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loadError.set(profileErrorMessage(error, 'Unable to load the hiker profile. Please try again.'));
        this.loading.set(false);
      },
    });
  }

  protected isEditing(key: PersonalFieldKey): boolean {
    return this.editingFields()[key] === true;
  }

  protected isFieldModified(key: PersonalFieldKey): boolean {
    const current = this.profile();
    if (!current) return false;
    const base = toUpdateRequest(current);
    const staged = this.staged();
    if (key === 'homeAddress') {
      return (
        staged.homeAddress.street !== base.homeAddress.street ||
        staged.homeAddress.city !== base.homeAddress.city ||
        staged.homeAddress.province !== base.homeAddress.province ||
        staged.homeAddress.postalCode !== base.homeAddress.postalCode
      );
    }
    return staged[key] !== base[key];
  }

  protected isFieldModifiedOrEditing(key: PersonalFieldKey): boolean {
    return this.isEditing(key) || this.isFieldModified(key);
  }

  protected hasOpenEdits(): boolean {
    return Object.values(this.editingFields()).some(Boolean);
  }

  protected hasStagedChanges(): boolean {
    const allKeys: PersonalFieldKey[] = [
      'emailAddress',
      'firstName',
      'lastName',
      'phoneNum',
      'homeAddress',
      'dateOfBirth',
      'emergencyContactName',
      'emergencyContactNum',
      'skillLevel',
    ];
    return allKeys.some((key) => this.isFieldModified(key));
  }

  protected scalarDraft(key: ScalarFieldKey): string {
    return this.scalarDrafts()[key] ?? this.staged()[key];
  }

  protected setScalarDraft(key: ScalarFieldKey, value: string): void {
    this.scalarDrafts.update((drafts) => ({ ...drafts, [key]: value }));
  }

  protected displayScalar(key: ScalarFieldKey): string {
    const value = this.staged()[key];
    return key === 'dateOfBirth' ? this.formatDisplayDate(value) : value;
  }

  protected startScalarEdit(key: ScalarFieldKey): void {
    this.personalSuccess.set('');
    this.personalError.set('');
    this.scalarDrafts.update((drafts) => ({ ...drafts, [key]: this.staged()[key] }));
    this.editingFields.update((editing) => ({ ...editing, [key]: true }));
  }

  protected acceptScalar(key: ScalarFieldKey): void {
    if (this.scalarDraftError(key)) return;
    const raw = this.scalarDraft(key).trim();
    const normalized = key === 'emailAddress' ? raw.toLowerCase() : raw;
    this.staged.update((current) => ({ ...current, [key]: normalized }));
    this.closeFieldEdit(key);
  }

  protected startAddressEdit(): void {
    this.personalSuccess.set('');
    this.personalError.set('');
    this.addressDraft.set({ ...this.staged().homeAddress });
    this.editingFields.update((editing) => ({ ...editing, homeAddress: true }));
  }

  protected updateAddressDraft(part: keyof AddressRequest, value: string): void {
    this.addressDraft.update((current) => (current ? { ...current, [part]: value } : current));
  }

  protected acceptAddress(): void {
    const draft = this.addressDraft();
    if (!draft || this.addressDraftError()) return;
    this.staged.update((current) => ({
      ...current,
      homeAddress: {
        street: draft.street.trim(),
        city: draft.city.trim(),
        province: draft.province.trim(),
        postalCode: draft.postalCode.trim(),
      },
    }));
    this.closeFieldEdit('homeAddress');
  }

  protected startSkillEdit(): void {
    this.personalSuccess.set('');
    this.personalError.set('');
    this.skillDraft.set(this.staged().skillLevel);
    this.editingFields.update((editing) => ({ ...editing, skillLevel: true }));
  }

  protected acceptSkillLevel(): void {
    this.staged.update((current) => ({ ...current, skillLevel: this.skillDraft() }));
    this.closeFieldEdit('skillLevel');
  }

  protected cancelEdit(key: PersonalFieldKey): void {
    this.closeFieldEdit(key);
  }

  protected discardAllPersonalChanges(): void {
    const current = this.profile();
    if (!current) return;
    this.staged.set(toUpdateRequest(current));
    this.editingFields.set({});
    this.scalarDrafts.set({});
    this.addressDraft.set(null);
    this.personalError.set('');
  }

  protected scalarDraftError(key: ScalarFieldKey): string | null {
    const value = this.scalarDraft(key).trim();
    switch (key) {
      case 'emailAddress':
        return EMAIL_PATTERN.test(value) ? null : 'Enter a valid email address.';
      case 'phoneNum':
      case 'emergencyContactNum':
        return isValidPhoneNumber(value)
          ? null
          : 'Enter a valid Canadian or US phone number, such as 613-555-0100.';
      case 'dateOfBirth':
        return calculateAge(value) !== null ? null : 'Enter a valid date of birth that is not in the future.';
      case 'firstName':
      case 'lastName':
      case 'emergencyContactName':
        return value.length > 0 ? null : 'This field is required.';
    }
  }

  protected addressDraftError(): string | null {
    const draft = this.addressDraft();
    if (!draft) return null;
    if (
      !draft.street.trim() ||
      !draft.city.trim() ||
      !draft.province.trim() ||
      !draft.postalCode.trim()
    ) {
      return 'Street, city, province, and postal code are required.';
    }
    return null;
  }

  protected savePersonalChanges(): void {
    const current = this.profile();
    if (!current || this.savingPersonal() || this.hasOpenEdits() || !this.hasStagedChanges()) {
      return;
    }

    this.savingPersonal.set(true);
    this.personalError.set('');
    this.personalSuccess.set('');
    const request = this.staged();
    const update$ = this.isAdmin()
      ? this.api.updateHiker(current.id, request)
      : this.api.updateMyProfile(request);

    update$.pipe(switchMap(() => this.fetchTargetProfile(this.routeHikerId()))).subscribe({
      next: (updated) => {
        this.applyLoadedProfile(updated);
        this.savingPersonal.set(false);
        this.personalSuccess.set('Personal details updated.');
      },
      error: (error: unknown) => {
        this.personalError.set(
          profileErrorMessage(error, 'Unable to save personal details. Please review your changes and try again.'),
        );
        this.savingPersonal.set(false);
      },
    });
  }

  protected updateMembershipStatus(): void {
    const current = this.profile();
    const status = this.adminStatus();
    if (!current || this.savingStatus() || status === current.membershipStatus) return;

    this.savingStatus.set(true);
    this.statusError.set('');
    this.statusSuccess.set('');

    this.api
      .updateMembershipStatus(current.id, { status })
      .pipe(switchMap(() => this.fetchTargetProfile(current.id)))
      .subscribe({
        next: (updated) => {
          this.profile.set(updated);
          this.adminStatus.set(updated.membershipStatus);
          this.savingStatus.set(false);
          this.statusSuccess.set('Membership status updated.');
        },
        error: (error: unknown) => {
          this.statusError.set(
            profileErrorMessage(error, 'Unable to update membership status. Please try again.'),
          );
          this.savingStatus.set(false);
        },
      });
  }

  protected certDateError(): string | null {
    const issue = this.certIssueDate();
    const expiry = this.certExpiryDate();
    if (!issue || !expiry) return null;
    return expiry > issue ? null : 'Expiry date must be after issue date.';
  }

  protected isCertFormValid(): boolean {
    return (
      this.certNumber().trim().length > 0 &&
      this.certIssueDate().length > 0 &&
      this.certExpiryDate().length > 0 &&
      this.certOrganizerLevel() !== '' &&
      this.certDateError() === null
    );
  }

  protected recordCertification(): void {
    const current = this.profile();
    const organizerLevel = this.certOrganizerLevel();
    if (!current || this.savingCert() || !this.isCertFormValid() || !organizerLevel) return;

    this.savingCert.set(true);
    this.certError.set('');
    this.certSuccess.set('');

    const payload: RecordLeaderCertificationRequest = {
      certificateNumber: this.certNumber().trim(),
      issueDate: this.certIssueDate(),
      expiryDate: this.certExpiryDate(),
      organizerLevel,
    };

    this.api
      .recordLeaderCertification(current.id, payload)
      .pipe(switchMap(() => this.fetchTargetProfile(current.id)))
      .subscribe({
        next: (updated) => {
          this.profile.set(updated);
          this.syncCertificationFields(updated);
          this.savingCert.set(false);
          this.certSuccess.set('Leader certification recorded.');
        },
        error: (error: unknown) => {
          this.certError.set(
            profileErrorMessage(error, 'Unable to record leader certification. Please try again.'),
          );
          this.savingCert.set(false);
        },
      });
  }

  protected formatAddress(address: AddressRequest): string {
    return `${address.street}, ${address.city}, ${address.province} ${address.postalCode}`;
  }

  protected formatDisplayDate(isoDate: string): string {
    const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(isoDate);
    if (!match) return isoDate;
    const localDate = new Date(Number(match[1]), Number(match[2]) - 1, Number(match[3]));
    return new Intl.DateTimeFormat('en-US', {
      year: 'numeric',
      month: 'short',
      day: 'numeric',
    }).format(localDate);
  }

  protected formatEnumLabel(value: string): string {
    return value
      .toLowerCase()
      .replaceAll('_', ' ')
      .replace(/\b\w/g, (letter) => letter.toUpperCase());
  }

  protected statusBadgeClass(status: MembershipStatus): string {
    return `status-badge status-badge--${status.toLowerCase()}`;
  }

  private fetchTargetProfile(hikerId: string | null): Observable<HikerView> {
    return this.isAdmin() && hikerId ? this.api.getHiker(hikerId) : this.api.getMyProfile();
  }

  private applyLoadedProfile(hiker: HikerView): void {
    this.profile.set(hiker);
    this.staged.set(toUpdateRequest(hiker));
    this.editingFields.set({});
    this.scalarDrafts.set({});
    this.addressDraft.set(null);
    this.adminStatus.set(hiker.membershipStatus);
    this.syncCertificationFields(hiker);
  }

  private syncCertificationFields(hiker: HikerView): void {
    this.certNumber.set(hiker.certification?.certificateNumber ?? '');
    this.certIssueDate.set(hiker.certification?.issueDate ?? '');
    this.certExpiryDate.set(hiker.certification?.expiryDate ?? '');
    this.certOrganizerLevel.set(hiker.certification?.organizerLevel ?? hiker.organizerLevel ?? '');
  }

  private closeFieldEdit(key: PersonalFieldKey): void {
    this.editingFields.update((editing) => {
      const next = { ...editing };
      delete next[key];
      return next;
    });
    if (key === 'homeAddress') {
      this.addressDraft.set(null);
    } else if (key !== 'skillLevel') {
      this.scalarDrafts.update((drafts) => {
        const next = { ...drafts };
        delete next[key];
        return next;
      });
    }
  }
}

function toUpdateRequest(hiker: HikerView): UpdateHikerRequest {
  return {
    emailAddress: hiker.email,
    firstName: hiker.firstName,
    lastName: hiker.lastName,
    phoneNum: hiker.phoneNumber,
    homeAddress: { ...hiker.homeAddress },
    dateOfBirth: hiker.dateOfBirth,
    emergencyContactName: hiker.emergencyContactName,
    emergencyContactNum: hiker.emergencyContactPhone,
    skillLevel: hiker.skillLevel,
  };
}

function emptyRequest(): UpdateHikerRequest {
  return {
    emailAddress: '',
    firstName: '',
    lastName: '',
    phoneNum: '',
    homeAddress: { street: '', city: '', province: '', postalCode: '' },
    dateOfBirth: '',
    emergencyContactName: '',
    emergencyContactNum: '',
    skillLevel: 'BEGINNER',
  };
}

function localDateInputValue(date: Date): string {
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${month}-${day}`;
}

function profileErrorMessage(error: unknown, fallback: string): string {
  if (error instanceof HttpErrorResponse) {
    const body: unknown = error.error;
    if (typeof body === 'object' && body !== null && 'message' in body && typeof body.message === 'string') {
      const fieldErrors =
        'fieldErrors' in body && Array.isArray(body.fieldErrors)
          ? body.fieldErrors
              .filter(
                (item): item is { field: string; message: string } =>
                  typeof item === 'object' &&
                  item !== null &&
                  'field' in item &&
                  typeof item.field === 'string' &&
                  'message' in item &&
                  typeof item.message === 'string',
              )
              .map((item) => `${item.field}: ${item.message}`)
          : [];
      return fieldErrors.length ? `${body.message}: ${fieldErrors.join('; ')}` : body.message;
    }
    if (error.status === 0) return 'Could not reach the server. Check that the backend is running and try again.';
    if (error.status === 403) return 'You do not have permission to view or update this profile.';
    if (error.status === 404) return 'The requested hiker profile could not be found.';
  }
  return fallback;
}
