import { calculateAge, isValidPhoneNumber } from './auth-pages';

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
});
