import { HttpErrorResponse } from '@angular/common/http';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import {
  FormControl,
  NonNullableFormBuilder,
  ReactiveFormsModule,
  ValidatorFn,
  Validators,
} from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, RouterLink } from '@angular/router';
import { AddressRequest, SkillLevel } from '../../api/auth-api.service';
import {
  HikerApiService,
  HikerView,
  MembershipStatus,
  OrganizerLevel,
  UpdateHikerRequest,
} from '../../api/hiker-api.service';
import { AuthService } from '../../auth';
import { calculateAge, CANADIAN_PROVINCES, isValidPhoneNumber, isValidPostalCode } from '../auth/auth-pages';

type ScalarFieldKey =
  | 'firstName'
  | 'lastName'
  | 'phoneNum'
  | 'dateOfBirth'
  | 'emergencyContactName'
  | 'emergencyContactNum';

type PersonalFieldKey = keyof UpdateHikerRequest;

interface ScalarField {
  key: ScalarFieldKey;
  label: string;
  type: 'text' | 'email' | 'tel' | 'date';
  autocomplete?: string;
}

const SCALAR_FIELDS: ScalarField[] = [
  { key: 'firstName', label: 'First name', type: 'text', autocomplete: 'given-name' },
  { key: 'lastName', label: 'Last name', type: 'text', autocomplete: 'family-name' },
  { key: 'phoneNum', label: 'Phone', type: 'tel', autocomplete: 'tel' },
  { key: 'dateOfBirth', label: 'Date of birth', type: 'date' },
  { key: 'emergencyContactName', label: 'Emergency contact name', type: 'text' },
  { key: 'emergencyContactNum', label: 'Emergency contact phone', type: 'tel' },
];

const SKILL_LEVELS: SkillLevel[] = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'];
const MEMBERSHIP_STATUSES: MembershipStatus[] = ['ACTIVE', 'EXPIRED', 'SUSPENDED'];
const ORGANIZER_LEVELS: OrganizerLevel[] = ['EASY', 'MODERATE', 'DIFFICULT', 'EXPERT'];

const nonBlank: ValidatorFn = (control) =>
  typeof control.value === 'string' && control.value.trim().length > 0 ? null : { required: true };

const validPhone: ValidatorFn = (control) =>
  typeof control.value === 'string' && isValidPhoneNumber(control.value)
    ? null
    : { invalidPhone: true };

const validPostalCode: ValidatorFn = (control) =>
  typeof control.value === 'string' && isValidPostalCode(control.value)
    ? null
    : { invalidPostalCode: true };

const validBirthDate: ValidatorFn = (control) =>
  typeof control.value === 'string' && calculateAge(control.value) !== null
    ? null
    : { invalidDateOfBirth: true };

const validProvince: ValidatorFn = (control) =>
  typeof control.value === 'string' &&
  (CANADIAN_PROVINCES as readonly string[]).includes(control.value.trim())
    ? null
    : { invalidProvince: true };

const validCertDates: ValidatorFn = (group) => {
  const issue = group.get('issueDate')?.value;
  const expiry = group.get('expiryDate')?.value;
  return typeof issue === 'string' && typeof expiry === 'string' && issue && expiry && expiry <= issue
    ? { invalidDateRange: true }
    : null;
};

@Component({
  selector: 'app-hiker-profile-page',
  imports: [
    MatAutocompleteModule,
    MatButtonModule,
    MatCardModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    ReactiveFormsModule,
    RouterLink,
  ],
  templateUrl: './profile-page.html',
  styleUrl: './profile-page.css',
})
export class HikerProfilePage {
  private readonly api = inject(HikerApiService);
  private readonly auth = inject(AuthService);
  private readonly fb = inject(NonNullableFormBuilder);
  private readonly route = inject(ActivatedRoute);

  protected readonly scalarFields = SCALAR_FIELDS;
  protected readonly skillLevels = SKILL_LEVELS;
  protected readonly membershipStatuses = MEMBERSHIP_STATUSES;
  protected readonly organizerLevels = ORGANIZER_LEVELS;
  protected readonly today = localDateInputValue(new Date());
  protected filteredProvinces = [...CANADIAN_PROVINCES];

  protected readonly routeHikerId = signal<string | null>(null);
  protected readonly isAdmin = computed(() => this.auth.user()?.role === 'ROLE_ADMIN');

  readonly profile = signal<HikerView | null>(null);
  readonly loading = signal(true);
  readonly loadError = signal('');

  protected readonly editingField = signal<PersonalFieldKey | null>(null);
  private savedPersonal: UpdateHikerRequest | null = null;
  private beforeEditSnapshot: UpdateHikerRequest | null = null;

  readonly personalForm = this.fb.group({
    emailAddress: ['', [nonBlank, Validators.email]],
    firstName: ['', [nonBlank]],
    lastName: ['', [nonBlank]],
    phoneNum: ['', [nonBlank, validPhone]],
    homeAddress: this.fb.group({
      street: ['', [nonBlank]],
      city: ['', [nonBlank]],
      province: ['', [nonBlank, validProvince]],
      postalCode: ['', [nonBlank, validPostalCode]],
    }),
    dateOfBirth: ['', [nonBlank, validBirthDate]],
    emergencyContactName: ['', [nonBlank]],
    emergencyContactNum: ['', [nonBlank, validPhone]],
    skillLevel: ['BEGINNER' as SkillLevel, [Validators.required]],
  });

  readonly statusForm = this.fb.group({
    status: ['ACTIVE' as MembershipStatus, [Validators.required]],
  });

  readonly certForm = this.fb.group(
    {
      certificateNumber: ['', [nonBlank]],
      issueDate: ['', [nonBlank]],
      expiryDate: ['', [nonBlank]],
      organizerLevel: ['' as OrganizerLevel | '', [Validators.required]],
    },
    { validators: [validCertDates] },
  );

  readonly savingPersonal = signal(false);
  readonly personalError = signal('');
  readonly personalSuccess = signal('');

  readonly savingStatus = signal(false);
  readonly statusError = signal('');
  readonly statusSuccess = signal('');

  readonly savingCert = signal(false);
  readonly certError = signal('');
  readonly certSuccess = signal('');

  constructor() {
    this.route.paramMap.pipe(takeUntilDestroyed()).subscribe((params) => {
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

    const request$ = hikerId ? this.api.getHiker(hikerId) : this.api.getMyProfile();
    request$.subscribe({
      next: (hiker) => {
        this.applyProfile(hiker);
        this.loading.set(false);
      },
      error: (error: unknown) => {
        this.loadError.set(
          profileErrorMessage(error, 'Unable to load the hiker profile. Please try again.'),
        );
        this.loading.set(false);
      },
    });
  }

  protected scalarControl(key: ScalarFieldKey): FormControl<string> {
    return this.personalForm.controls[key];
  }

  protected isEditing(key: PersonalFieldKey): boolean {
    return this.editingField() === key;
  }

  protected isModified(key: PersonalFieldKey): boolean {
    if (!this.savedPersonal) return false;
    if (key === 'homeAddress') {
      const current = this.personalForm.controls.homeAddress.getRawValue();
      const saved = this.savedPersonal.homeAddress;
      return (
        current.street !== saved.street ||
        current.city !== saved.city ||
        current.province !== saved.province ||
        current.postalCode !== saved.postalCode
      );
    }
    return this.personalForm.controls[key].value !== this.savedPersonal[key];
  }

  protected hasStagedChanges(): boolean {
    return (
      SCALAR_FIELDS.some((field) => this.isModified(field.key)) ||
      this.isModified('homeAddress') ||
      this.isModified('skillLevel')
    );
  }

  protected displayScalar(key: ScalarFieldKey): string {
    const value = this.personalForm.controls[key].value;
    return key === 'dateOfBirth' ? this.formatDisplayDate(value) : value;
  }

  protected filterProvinces(event: Event): void {
    if (!(event.target instanceof HTMLInputElement)) return;
    const query = event.target.value.trim().toLowerCase();
    this.filteredProvinces = CANADIAN_PROVINCES.filter((province) =>
      province.toLowerCase().includes(query),
    );
  }

  protected startEdit(key: PersonalFieldKey): void {
    const openField = this.editingField();
    if (openField) {
      this.cancelEdit(openField);
    }
    this.personalSuccess.set('');
    this.personalError.set('');
    this.beforeEditSnapshot = this.personalForm.getRawValue();
    this.editingField.set(key);
    this.personalForm.controls[key].markAllAsTouched();
    if (key === 'homeAddress') {
      this.filteredProvinces = [...CANADIAN_PROVINCES];
    }
  }

  protected acceptEdit(key: PersonalFieldKey): void {
    const control = this.personalForm.controls[key];
    control.markAllAsTouched();
    if (control.invalid) return;

    if (key === 'homeAddress') {
      const addr = this.personalForm.controls.homeAddress;
      addr.setValue({
        street: addr.controls.street.value.trim(),
        city: addr.controls.city.value.trim(),
        province: addr.controls.province.value.trim(),
        postalCode: addr.controls.postalCode.value.trim(),
      });
    } else if (key !== 'skillLevel') {
      const trimmed = this.personalForm.controls[key].value.trim();
      this.personalForm.controls[key].setValue(
        key === 'emailAddress' ? trimmed.toLowerCase() : trimmed,
      );
    }

    this.editingField.set(null);
    this.beforeEditSnapshot = null;
  }

  protected cancelEdit(key: PersonalFieldKey): void {
    if (this.beforeEditSnapshot) {
      if (key === 'homeAddress') {
        this.personalForm.controls.homeAddress.reset(this.beforeEditSnapshot.homeAddress);
      } else if (key === 'skillLevel') {
        this.personalForm.controls.skillLevel.reset(this.beforeEditSnapshot.skillLevel);
      } else {
        this.personalForm.controls[key].reset(this.beforeEditSnapshot[key]);
      }
    }
    this.editingField.set(null);
    this.beforeEditSnapshot = null;
  }

  protected discardAllPersonalChanges(): void {
    if (!this.savedPersonal) return;
    this.personalForm.reset(this.savedPersonal);
    this.editingField.set(null);
    this.beforeEditSnapshot = null;
    this.personalError.set('');
  }

  protected scalarErrorText(key: ScalarFieldKey): string {
    const errors = this.personalForm.controls[key].errors;
    if (!errors) return '';
    if (errors['email']) return 'Enter a valid email address.';
    if (errors['invalidPhone']) {
      return 'Enter a valid Canadian or US phone number, such as 613-555-0100.';
    }
    if (errors['invalidDateOfBirth']) {
      return 'Enter a valid date of birth that is not in the future.';
    }
    return 'This field is required.';
  }

  protected savePersonalChanges(): void {
    const current = this.profile();
    if (
      !current ||
      this.savingPersonal() ||
      this.editingField() !== null ||
      !this.hasStagedChanges() ||
      this.personalForm.invalid
    ) {
      return;
    }

    this.savingPersonal.set(true);
    this.personalError.set('');
    this.personalSuccess.set('');
    const request = this.personalForm.getRawValue();
    const update$ = this.isAdmin()
      ? this.api.updateHiker(current.id, request)
      : this.api.updateMyProfile(request);

    update$.subscribe({
      next: () => {
        this.reloadAfterSave(() => {
          this.savingPersonal.set(false);
          this.personalSuccess.set('Personal details updated.');
        });
      },
      error: (error: unknown) => {
        this.personalError.set(
          profileErrorMessage(
            error,
            'Unable to save personal details. Please review your changes and try again.',
          ),
        );
        this.savingPersonal.set(false);
      },
    });
  }

  protected updateMembershipStatus(): void {
    const current = this.profile();
    const status = this.statusForm.controls.status.value;
    if (!current || this.savingStatus() || status === current.membershipStatus) return;

    this.savingStatus.set(true);
    this.statusError.set('');
    this.statusSuccess.set('');

    this.api.updateMembershipStatus(current.id, { status }).subscribe({
      next: () => {
        this.reloadAfterSave(() => {
          this.savingStatus.set(false);
          this.statusSuccess.set('Membership status updated.');
        });
      },
      error: (error: unknown) => {
        this.statusError.set(
          profileErrorMessage(error, 'Unable to update membership status. Please try again.'),
        );
        this.savingStatus.set(false);
      },
    });
  }

  protected recordCertification(): void {
    const current = this.profile();
    if (!current || this.savingCert() || this.certForm.invalid) {
      this.certForm.markAllAsTouched();
      return;
    }

    const raw = this.certForm.getRawValue();
    if (!raw.organizerLevel) return;

    this.savingCert.set(true);
    this.certError.set('');
    this.certSuccess.set('');

    this.api
      .recordLeaderCertification(current.id, {
        certificateNumber: raw.certificateNumber.trim(),
        issueDate: raw.issueDate,
        expiryDate: raw.expiryDate,
        organizerLevel: raw.organizerLevel,
      })
      .subscribe({
        next: () => {
          this.reloadAfterSave(() => {
            this.savingCert.set(false);
            this.certSuccess.set('Leader certification recorded.');
          });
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

  private reloadAfterSave(onDone: () => void): void {
    const hikerId = this.routeHikerId();
    const request$ = hikerId ? this.api.getHiker(hikerId) : this.api.getMyProfile();
    request$.subscribe({
      next: (updated) => {
        this.applyProfile(updated);
        onDone();
      },
      error: () => onDone(),
    });
  }

  private applyProfile(hiker: HikerView): void {
    this.profile.set(hiker);
    this.savedPersonal = toUpdateRequest(hiker);
    this.personalForm.reset(this.savedPersonal);
    this.editingField.set(null);
    this.beforeEditSnapshot = null;
    this.statusForm.reset({ status: hiker.membershipStatus });
    this.certForm.reset({
      certificateNumber: hiker.certification?.certificateNumber ?? '',
      issueDate: hiker.certification?.issueDate ?? '',
      expiryDate: hiker.certification?.expiryDate ?? '',
      organizerLevel: hiker.certification?.organizerLevel ?? hiker.organizerLevel ?? '',
    });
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
