import { TestBed } from '@angular/core/testing';
import { MatDialog } from '@angular/material/dialog';
import { provideRouter } from '@angular/router';
import { AuthApiService } from '../../api/auth-api.service';
import { AuthService } from '../../auth';
import { calculateAge, isValidPhoneNumber, isValidPostalCode, LiabilityWaiverDialog, RegisterPage } from './auth-pages';

describe('registration input validation', () => {
  it('calculates age relative to the current date and rejects future or invalid dates', () => {
    const today = new Date(2026, 11, 2);

    expect(calculateAge('2008-12-03', today)).toBe(17);
    expect(calculateAge('2008-12-02', today)).toBe(18);
    expect(calculateAge('2027-01-01', today)).toBeNull();
    expect(calculateAge('2026-02-30', today)).toBeNull();
  });

  it('accepts formatted Canadian and US phone numbers and rejects malformed values', () => {
    expect(isValidPhoneNumber('613-555-0100')).toBe(true);
    expect(isValidPhoneNumber('+1 (613) 555-0100')).toBe(true);
    expect(isValidPhoneNumber('123-555-0100')).toBe(false);
    expect(isValidPhoneNumber('613-ABC-0100')).toBe(false);
  });

  it('accepts only well-formed Canadian postal codes', () => {
    for (const valid of ['K1A 0B1', 'k1a0b1', 'J8X 1A2', ' M5V 3L9 ']) {
      expect(isValidPostalCode(valid), valid).toBe(true);
    }
    for (const invalid of ['', '12345', 'K1A  0B1', 'K1A-0B1', 'D1A 0B1', 'K1A 0U1', 'W1A 0B1', 'K1A 0B', 'KKK 000']) {
      expect(isValidPostalCode(invalid), invalid).toBe(false);
    }
  });
});

describe('registration liability waiver', () => {
  it('opens the waiver from a button above the acceptance checkbox', async () => {
    const dialog = { open: vi.fn() };
    await TestBed.configureTestingModule({
      imports: [RegisterPage],
      providers: [
        provideRouter([]),
        { provide: AuthApiService, useValue: {} },
        { provide: AuthService, useValue: {} },
        { provide: MatDialog, useValue: dialog },
      ],
    }).compileComponents();

    const fixture = TestBed.createComponent(RegisterPage);
    fixture.detectChanges();

    const compiled = fixture.nativeElement as HTMLElement;
    const button = [...compiled.querySelectorAll('button')].find(
      (element) => element.textContent?.trim() === 'View liability waiver',
    );
    const checkbox = compiled.querySelector('mat-checkbox[name="waiverAccepted"]');
    expect(button).toBeDefined();
    expect(button?.nextElementSibling).toBe(checkbox);

    button?.click();
    expect(dialog.open).toHaveBeenCalledWith(
      LiabilityWaiverDialog,
      expect.objectContaining({ width: 'min(92vw, 48rem)', maxHeight: '90vh' }),
    );
  });
});
