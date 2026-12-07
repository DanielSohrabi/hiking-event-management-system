import { TitleCasePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, inject, signal } from '@angular/core';
import { FormsModule, NgForm } from '@angular/forms';
import { MatAutocompleteModule } from '@angular/material/autocomplete';
import { MatButtonModule } from '@angular/material/button';
import { MatCardModule } from '@angular/material/card';
import { MatCheckboxModule } from '@angular/material/checkbox';
import { MatDialog, MatDialogModule, MatDialogRef } from '@angular/material/dialog';
import { MatFormFieldModule } from '@angular/material/form-field';
import { MatInputModule } from '@angular/material/input';
import { MatSelectModule } from '@angular/material/select';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';
import { finalize, TimeoutError, timeout } from 'rxjs';
import { AuthApiService, RegisterHikerRequest, SkillLevel } from '../../api/auth-api.service';
import { AuthService } from '../../auth';

export const CANADIAN_PROVINCES = [
  'Alberta',
  'British Columbia',
  'Manitoba',
  'New Brunswick',
  'Newfoundland and Labrador',
  'Northwest Territories',
  'Nova Scotia',
  'Nunavut',
  'Ontario',
  'Prince Edward Island',
  'Quebec',
  'Saskatchewan',
  'Yukon',
];

const NORTH_AMERICAN_PHONE_PATTERN =
  /^(?:\+?1(?:\s|\.|-)?)?(?:\([2-9]\d{2}\)|[2-9]\d{2})(?:\s|\.|-)?[2-9]\d{2}(?:\s|\.|-)?\d{4}$/;

// Canadian postal code, e.g. K1A 0B1. D, F, I, O, Q, U are never used and W, Z are never first.
const POSTAL_FIRST = 'ABCEGHJKLMNPRSTVXY';
const POSTAL_LETTER = 'ABCEGHJKLMNPRSTVWXYZ';
export const CANADIAN_POSTAL_CODE_PATTERN = new RegExp(
  `^[${POSTAL_FIRST}${POSTAL_FIRST.toLowerCase()}]\\d[${POSTAL_LETTER}${POSTAL_LETTER.toLowerCase()}] ?\\d[${POSTAL_LETTER}${POSTAL_LETTER.toLowerCase()}]\\d$`,
);

@Component({
  selector: 'app-liability-waiver-dialog',
  imports: [MatButtonModule, MatDialogModule],
  template: `
    <h2 mat-dialog-title>PathFinder Hiking Club: Liability Waiver and Release of Claims</h2>
    <mat-dialog-content>
      <p>Please read this document carefully before registering. By accepting, you acknowledge that you understand and agree to its terms.</p>

      <h3>1. Acknowledgment of Risk</h3>
      <p>
        I understand that hiking and related outdoor activities in Gatineau Park and surrounding areas involve inherent risks. These include uneven or
        slippery terrain, steep slopes, changing weather, wildlife encounters, insects, falls, sprains, fractures, exhaustion, exposure to heat or
        cold, and, in rare cases, serious injury or death. Some of these risks may not be foreseeable and may occur despite reasonable care by
        organizers.
      </p>

      <h3>2. Voluntary Participation</h3>
      <p>
        I am participating in club hikes voluntarily. I confirm that I am in sufficient physical condition for the hikes I choose, and that I have
        chosen hikes appropriate to my skill level. I will tell the hike organizer about any medical condition, injury or limitation that could affect
        my safety or that of others.
      </p>

      <h3>3. Following Instructions</h3>
      <p>
        I agree to follow the instructions of hike organizers, stay with the group, respect posted trail rules and closures, and carry appropriate
        clothing, footwear, food and water. I understand that an organizer may remove me from a hike if they believe my safety or the group's safety is
        at risk.
      </p>

      <h3>4. Weather and Changes</h3>
      <p>
        I understand that hikes may be modified, shortened, delayed or cancelled because of weather, trail conditions or safety concerns, and that the
        club is not responsible for related costs or inconvenience.
      </p>

      <h3>5. Emergency Care</h3>
      <p>
        I authorize hike organizers to arrange emergency medical assistance on my behalf if needed, and to contact the emergency contact I provided. I
        understand that I am responsible for any resulting medical or transport costs.
      </p>

      <h3>6. Release and Waiver</h3>
      <p>
        To the fullest extent permitted by law, I release and agree not to hold liable PathFinder Hiking Club, its organizers, volunteers and
        administrators from any claims, damages or losses arising from my participation, except where caused by gross negligence or wilful misconduct.
      </p>

      <h3>7. Personal Information</h3>
      <p>
        I consent to the club collecting and using the personal and emergency contact information I provide, for the purpose of organizing hikes,
        ensuring safety and communicating about events.
      </p>

      <h3>8. Participants Under 18</h3>
      <p>
        If the participant is under 18, a parent or legal guardian must also accept this waiver on the participant's behalf. By doing so, the guardian
        confirms they have read and understood this document, consent to the minor's participation, and agree to be bound by its terms.
      </p>

      <h3>9. Acceptance</h3>
      <p>
        I have read this waiver, understand it, and agree to it. I understand I am giving up certain legal rights.
      </p>
    </mat-dialog-content>
    <mat-dialog-actions align="end">
      <button mat-flat-button color="primary" type="button" (click)="dialog.close()">Close</button>
    </mat-dialog-actions>
  `,
  styles: `
    h2 { color: #173a2c; }
    h3 { margin: 1.25rem 0 0.4rem; color: #173a2c; font-size: 1rem; }
    p { line-height: 1.55; }
  `,
})
export class LiabilityWaiverDialog {
  readonly dialog = inject(MatDialogRef<LiabilityWaiverDialog>);
}

export function calculateAge(dateOfBirth: string, today = new Date()): number | null {
  const match = /^(\d{4})-(\d{2})-(\d{2})$/.exec(dateOfBirth);
  if (!match) return null;

  const year = Number(match[1]);
  const month = Number(match[2]);
  const day = Number(match[3]);
  const birthday = new Date(year, month - 1, day);
  const todayDate = new Date(today.getFullYear(), today.getMonth(), today.getDate());
  if (
    birthday.getFullYear() !== year ||
    birthday.getMonth() !== month - 1 ||
    birthday.getDate() !== day ||
    birthday > todayDate
  ) {
    return null;
  }

  let age = today.getFullYear() - year;
  if (today.getMonth() + 1 < month || (today.getMonth() + 1 === month && today.getDate() < day)) age--;
  return age;
}

export function isValidPhoneNumber(value: string): boolean {
  return NORTH_AMERICAN_PHONE_PATTERN.test(value.trim());
}

export function isValidPostalCode(value: string): boolean {
  return CANADIAN_POSTAL_CODE_PATTERN.test(value.trim());
}

@Component({
  selector: 'app-sign-in-page',
  imports: [FormsModule, MatButtonModule, MatCardModule, MatFormFieldModule, MatInputModule, RouterLink],
  template: `
    <section class="auth-layout">
      <mat-card class="auth-card">
        <mat-card-header>
          <mat-card-title>Welcome back</mat-card-title>
          <mat-card-subtitle>Sign in to manage your hikes and profile.</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          @if (errorMessage()) {
            <p class="form-error" role="alert">{{ errorMessage() }}</p>
          }
          <form (ngSubmit)="submit()">
            <mat-form-field appearance="outline">
              <mat-label>Email address</mat-label>
              <input matInput type="email" name="email" autocomplete="email" [(ngModel)]="email" required />
            </mat-form-field>
            <mat-form-field appearance="outline">
              <mat-label>Password</mat-label>
              <input matInput type="password" name="password" autocomplete="current-password" [(ngModel)]="password" required />
            </mat-form-field>
            <button mat-flat-button color="primary" type="submit" [disabled]="submitting()">
              {{ submitting() ? 'Signing in…' : 'Sign in' }}
            </button>
          </form>
          <p class="secondary-link">New to PathFinder? <a routerLink="/register">Register as a hiker</a></p>
        </mat-card-content>
      </mat-card>
    </section>
  `,
  styles: `
    .auth-layout { display: grid; min-height: 60vh; place-items: center; }
    .auth-card { width: min(100%, 32rem); padding: 1.25rem; }
    mat-card-title { color: #173a2c; font-size: 1.7rem; }
    mat-card-content { padding-top: 1.25rem; }
    form { display: grid; gap: 0.25rem; }
    .secondary-link { margin: 1.25rem 0 0; color: #617168; }
    .form-error { padding: 0.75rem 1rem; border-radius: 0.5rem; background: #fff0ef; color: #9d2922; }
  `,
})
export class SignInPage {
  private readonly api = inject(AuthApiService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly route = inject(ActivatedRoute);
  protected email = '';
  protected password = '';
  protected readonly errorMessage = signal('');
  protected readonly submitting = signal(false);

  protected submit(): void {
    this.submitting.set(true);
    this.errorMessage.set('');
    this.api
      .login({ email: this.email, password: this.password })
      .pipe(
        timeout({ first: 30_000 }),
        finalize(() => {
          this.submitting.set(false);
        }),
      )
      .subscribe({
        next: (session) => {
          try {
            this.auth.setSession(session);
          } catch {
            this.errorMessage.set(
              'Sign-in succeeded, but this browser could not save the session. Check browser storage settings and try again.',
            );
            return;
          }
          const returnUrl = this.route.snapshot.queryParamMap.get('returnUrl');
          const destination = returnUrl?.startsWith('/') && !returnUrl.startsWith('//') ? returnUrl : '/hikes';
          void this.router.navigateByUrl(destination);
        },
        error: (error: unknown) => {
          this.errorMessage.set(authErrorMessage(error));
        },
      });
  }
}

@Component({
  selector: 'app-register-page',
  imports: [
    FormsModule,
    MatAutocompleteModule,
    MatButtonModule,
    MatCardModule,
    MatCheckboxModule,
    MatFormFieldModule,
    MatInputModule,
    MatSelectModule,
    RouterLink,
    TitleCasePipe,
  ],
  template: `
    <section class="auth-layout">
      <mat-card class="register-card">
        <mat-card-header>
          <mat-card-title>Create your hiker account</mat-card-title>
          <mat-card-subtitle>Enter your invitation code and hiker details to get started.</mat-card-subtitle>
        </mat-card-header>
        <mat-card-content>
          @if (errorMessage()) {
            <p class="form-error" role="alert">{{ errorMessage() }}</p>
          }
          <form #registrationForm="ngForm" (ngSubmit)="submit(registrationForm)" novalidate>
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>First name</mat-label>
                <input matInput name="firstName" autocomplete="given-name" [(ngModel)]="firstName" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Last name</mat-label>
                <input matInput name="lastName" autocomplete="family-name" [(ngModel)]="lastName" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Email address</mat-label>
                <input
                  matInput
                  type="email"
                  name="email"
                  autocomplete="email"
                  [(ngModel)]="email"
                  #emailControl="ngModel"
                  required
                  email
                />
                @if (emailControl.invalid && (emailControl.touched || registrationForm.submitted)) {
                  <mat-error>Enter a valid email address.</mat-error>
                }
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Password</mat-label>
                <input matInput type="password" name="password" autocomplete="new-password" [(ngModel)]="password" required minlength="8" />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Invitation code</mat-label>
                <input matInput name="invitationCode" [(ngModel)]="invitationCode" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Phone number</mat-label>
                <input
                  matInput
                  type="tel"
                  name="phoneNumber"
                  autocomplete="tel"
                  [(ngModel)]="phoneNumber"
                  [pattern]="phonePattern"
                  #phoneControl="ngModel"
                  required
                />
                @if (phoneControl.invalid && (phoneControl.touched || registrationForm.submitted)) {
                  <mat-error>Enter a valid Canadian or US phone number, such as 613-555-0100.</mat-error>
                }
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Date of birth</mat-label>
                <input matInput type="date" name="dateOfBirth" [max]="today" [(ngModel)]="dateOfBirth" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Skill level</mat-label>
                <mat-select name="skillLevel" [(ngModel)]="skillLevel" required>
                  @for (level of skillLevels; track level) {
                    <mat-option [value]="level">{{ level | titlecase }}</mat-option>
                  }
                </mat-select>
              </mat-form-field>
            </div>

            <h2 class="section-title">Home address</h2>
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>Street</mat-label>
                <input matInput name="street" autocomplete="street-address" [(ngModel)]="homeAddress.street" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>City</mat-label>
                <input matInput name="city" autocomplete="address-level2" [(ngModel)]="homeAddress.city" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Province</mat-label>
                <input
                  matInput
                  name="province"
                  autocomplete="address-level1"
                  [(ngModel)]="homeAddress.province"
                  (input)="filterProvinces($event)"
                  [matAutocomplete]="provinceOptions"
                  #provinceControl="ngModel"
                  required
                />
                <mat-autocomplete #provinceOptions="matAutocomplete" requireSelection>
                  @for (province of filteredProvinces; track province) {
                    <mat-option [value]="province">{{ province }}</mat-option>
                  }
                </mat-autocomplete>
                @if (
                  provinceControl.touched &&
                  homeAddress.province &&
                  !isProvinceSelected()
                ) {
                  <mat-error>Select a province or territory from the list.</mat-error>
                }
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Postal code</mat-label>
                <input
                  matInput
                  name="postalCode"
                  autocomplete="postal-code"
                  placeholder="K1A 0B1"
                  [(ngModel)]="homeAddress.postalCode"
                  [pattern]="postalPattern"
                  #postalControl="ngModel"
                  required
                />
                @if (postalControl.invalid && (postalControl.touched || registrationForm.submitted)) {
                  <mat-error>Enter a valid Canadian postal code, such as K1A 0B1.</mat-error>
                }
              </mat-form-field>
            </div>

            <h2 class="section-title">Emergency contact</h2>
            <div class="form-grid">
              <mat-form-field appearance="outline">
                <mat-label>Contact name</mat-label>
                <input matInput name="emergencyContactName" [(ngModel)]="emergencyContactName" required />
              </mat-form-field>
              <mat-form-field appearance="outline">
                <mat-label>Contact phone</mat-label>
                <input
                  matInput
                  type="tel"
                  name="emergencyContactPhone"
                  [(ngModel)]="emergencyContactPhone"
                  [pattern]="phonePattern"
                  #emergencyPhoneControl="ngModel"
                  required
                />
                @if (emergencyPhoneControl.invalid && (emergencyPhoneControl.touched || registrationForm.submitted)) {
                  <mat-error>Enter a valid Canadian or US phone number, such as 613-555-0100.</mat-error>
                }
              </mat-form-field>
            </div>

            @if (isMinor) {
              <mat-form-field appearance="outline" class="full-width">
                <mat-label>Legal guardian name and signature</mat-label>
                <input matInput name="legalGuardianName" [(ngModel)]="legalGuardianName" required />
                <mat-hint>Enter the guardian's full legal name as their typed signature.</mat-hint>
              </mat-form-field>
              <mat-checkbox name="guardianConsent" [(ngModel)]="guardianConsent" required>
                I am the legal guardian and consent to this hiker's registration.
              </mat-checkbox>
            }

            <button mat-button type="button" (click)="viewWaiver()">View liability waiver</button>
            <mat-checkbox name="waiverAccepted" [(ngModel)]="waiverAccepted" required>
              I have read and accept the liability waiver.
            </mat-checkbox>
            <p class="form-hint">Complete every required field and accept the statements above to create an account.</p>
            <div class="form-actions">
              <button
                mat-flat-button
                color="primary"
                type="submit"
                [disabled]="submitting() || !canSubmit(registrationForm)"
              >
                {{ submitting() ? 'Creating account…' : 'Create account' }}
              </button>
              <a mat-button routerLink="/sign-in">Already registered? Sign in</a>
            </div>
          </form>
        </mat-card-content>
      </mat-card>
    </section>
  `,
  styles: `
    .auth-layout { display: grid; place-items: start center; }
    .register-card { width: min(100%, 54rem); padding: 1.25rem; }
    mat-card-title { color: #173a2c; font-size: 1.7rem; }
    mat-card-content { padding-top: 1.25rem; }
    .full-width { width: 100%; }
    .form-hint { margin: 0.75rem 0; color: #617168; font-size: 0.875rem; }
    .form-error { padding: 0.75rem 1rem; border-radius: 0.5rem; background: #fff0ef; color: #9d2922; }
  `,
})
export class RegisterPage {
  private readonly api = inject(AuthApiService);
  private readonly auth = inject(AuthService);
  private readonly router = inject(Router);
  private readonly dialogs = inject(MatDialog);
  protected readonly skillLevels: SkillLevel[] = ['BEGINNER', 'INTERMEDIATE', 'ADVANCED', 'EXPERT'];
  protected readonly phonePattern = NORTH_AMERICAN_PHONE_PATTERN.source;
  protected readonly postalPattern = CANADIAN_POSTAL_CODE_PATTERN.source;
  protected readonly today = localDateInputValue(new Date());
  protected filteredProvinces = [...CANADIAN_PROVINCES];
  protected email = '';
  protected password = '';
  protected firstName = '';
  protected lastName = '';
  protected invitationCode = '';
  protected phoneNumber = '';
  protected homeAddress = { street: '', city: '', province: '', postalCode: '' };
  protected emergencyContactName = '';
  protected emergencyContactPhone = '';
  protected legalGuardianName = '';
  protected skillLevel: SkillLevel | '' = '';
  protected dateOfBirth = '';
  protected guardianConsent = false;
  protected waiverAccepted = false;
  protected readonly errorMessage = signal('');
  protected readonly submitting = signal(false);

  protected get age(): number | null {
    return calculateAge(this.dateOfBirth);
  }

  protected get isMinor(): boolean {
    return this.age !== null && this.age < 18;
  }

  protected viewWaiver(): void {
    this.dialogs.open(LiabilityWaiverDialog, {
      width: 'min(92vw, 48rem)',
      maxHeight: '90vh',
    });
  }

  protected filterProvinces(event: Event): void {
    if (!(event.target instanceof HTMLInputElement)) return;
    const query = event.target.value.trim().toLowerCase();
    this.filteredProvinces = CANADIAN_PROVINCES.filter((province) => province.toLowerCase().includes(query));
  }

  protected isProvinceSelected(): boolean {
    return CANADIAN_PROVINCES.includes(this.homeAddress.province);
  }

  protected canSubmit(form: NgForm): boolean {
    const requiredText = [
      this.email,
      this.firstName,
      this.lastName,
      this.invitationCode,
      this.phoneNumber,
      this.dateOfBirth,
      this.homeAddress.street,
      this.homeAddress.city,
      this.homeAddress.province,
      this.homeAddress.postalCode,
      this.emergencyContactName,
      this.emergencyContactPhone,
    ];
    const requiredTextIsPresent = requiredText.every((value) => (value ?? '').trim().length > 0);

    return (
      form.valid === true &&
      requiredTextIsPresent &&
      this.password.trim().length > 0 &&
      this.age !== null &&
      this.isProvinceSelected() &&
      isValidPostalCode(this.homeAddress.postalCode) &&
      isValidPhoneNumber(this.phoneNumber) &&
      isValidPhoneNumber(this.emergencyContactPhone) &&
      this.waiverAccepted &&
      (!this.isMinor || (this.legalGuardianName.trim().length > 0 && this.guardianConsent))
    );
  }

  protected submit(form: NgForm): void {
    if (this.submitting()) return;
    const skillLevel = this.skillLevel;
    if (!this.canSubmit(form) || !skillLevel) {
      form.form.markAllAsTouched();
      return;
    }

    this.submitting.set(true);
    this.errorMessage.set('');
    const request: RegisterHikerRequest = {
      email: this.email.trim(),
      invitationCode: this.invitationCode.trim(),
      password: this.password,
      firstName: this.firstName.trim(),
      lastName: this.lastName.trim(),
      phoneNumber: this.phoneNumber,
      homeAddress: {
        street: this.homeAddress.street.trim(),
        city: this.homeAddress.city.trim(),
        province: this.homeAddress.province,
        postalCode: this.homeAddress.postalCode.trim(),
      },
      dateOfBirth: this.dateOfBirth,
      emergencyContactName: this.emergencyContactName.trim(),
      emergencyContactPhone: this.emergencyContactPhone,
      skillLevel,
      legalGuardianName: this.isMinor ? this.legalGuardianName : null,
    };
    this.api
      .register(request)
      .pipe(
        timeout({ first: 30_000 }),
        finalize(() => {
          this.submitting.set(false);
        }),
      )
      .subscribe({
        next: (session) => {
          try {
            this.auth.setSession(session);
          } catch {
            this.errorMessage.set('Registration succeeded, but this browser could not save the session. Sign in to continue.');
            return;
          }
          void this.router.navigateByUrl('/profile');
        },
        error: (error: unknown) => {
          this.errorMessage.set(authErrorMessage(error));
        },
      });
  }
}

@Component({
  selector: 'app-sign-out-page',
  imports: [MatButtonModule, MatCardModule, RouterLink],
  template: `
    <section class="auth-layout">
      <mat-card class="auth-card">
        <mat-card-header>
          <mat-card-title>Sign out</mat-card-title>
        </mat-card-header>
        <mat-card-content>
          @if (signingOut()) {
            <p aria-live="polite">Signing you out securely…</p>
          } @else if (signedOut()) {
            <p aria-live="polite">You have been signed out.</p>
            <a mat-flat-button color="primary" routerLink="/hikes">Browse hikes</a>
          } @else {
            <p class="form-error" role="alert">{{ errorMessage() }}</p>
            <button mat-flat-button color="primary" type="button" (click)="signOut()">Try again</button>
          }
        </mat-card-content>
      </mat-card>
    </section>
  `,
  styles: `
    .auth-layout { display: grid; min-height: 50vh; place-items: center; }
    .auth-card { width: min(100%, 32rem); padding: 1.25rem; }
    mat-card-title { color: #173a2c; font-size: 1.7rem; }
    mat-card-content { padding-top: 1.25rem; }
    .form-error { padding: 0.75rem 1rem; border-radius: 0.5rem; background: #fff0ef; color: #9d2922; }
  `,
})
export class SignOutPage {
  private readonly api = inject(AuthApiService);
  private readonly auth = inject(AuthService);
  protected readonly signingOut = signal(false);
  protected readonly signedOut = signal(false);
  protected readonly errorMessage = signal('');

  constructor() {
    this.signOut();
  }

  protected signOut(): void {
    if (this.signingOut()) return;
    this.signingOut.set(true);
    this.errorMessage.set('');
    this.api.logout().subscribe({
      next: () => {
        this.auth.clear();
        this.signedOut.set(true);
        this.signingOut.set(false);
      },
      error: (error: unknown) => {
        if (error instanceof HttpErrorResponse && error.status === 401) {
          this.auth.clear();
          this.signedOut.set(true);
        } else {
          this.errorMessage.set(signOutErrorMessage(error));
        }
        this.signingOut.set(false);
      },
    });
  }
}

function signOutErrorMessage(error: unknown): string {
  if (error instanceof HttpErrorResponse) {
    const body: unknown = error.error;
    if (typeof body === 'object' && body !== null && 'message' in body && typeof body.message === 'string') {
      return body.message;
    }
    return error.status === 0
      ? 'Could not reach the server. Your session is still active; try again to sign out.'
      : 'The server could not complete sign out. Try again.';
  }
  return 'The server could not complete sign out. Try again.';
}
function authErrorMessage(error: unknown): string {
  if (error instanceof TimeoutError) {
    return 'The server did not respond within 30 seconds. Check whether your account was created before trying again.';
  }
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
      return fieldErrors.length ? `${body.message} ${fieldErrors.join('; ')}` : body.message;
    }
    if (error.status === 0) return 'Could not reach the server. Check that the backend is running and try again.';
    if (error.status === 403) return 'The backend blocked this request. Check the frontend origin in CORS_ALLOWED_ORIGINS.';
    if (error.status === 400 && error.url?.endsWith('/api/auth/register')) {
      return 'Registration was rejected. Check that the invitation code is valid and the email is not already registered.';
    }
    return `The request failed (${error.status}). Please try again.`;
  }
  return 'An unexpected error occurred. Please try again.';
}

function localDateInputValue(date: Date): string {
  const month = String(date.getMonth() + 1).padStart(2, '0');
  const day = String(date.getDate()).padStart(2, '0');
  return `${date.getFullYear()}-${month}-${day}`;
}
