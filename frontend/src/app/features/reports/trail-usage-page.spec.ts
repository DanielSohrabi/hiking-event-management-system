import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { TrailUsagePage } from './trail-usage-page';

describe('TrailUsagePage', () => {
  let http: HttpTestingController;
  const query = { trailId: 'trail-1', startDate: '2026-11-01', endDate: '2026-11-30' };
  const result = { ...query, trailName: 'Pine Trail', generatedDate: '2026-12-06',
    numHikes: 2, numParticipants: 3, numCancelledHikes: 1 };

  beforeEach(() => {
    TestBed.configureTestingModule({ imports: [TrailUsagePage], providers: [provideHttpClient(), provideHttpClientTesting()] });
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  function setup() {
    const fixture = TestBed.createComponent(TrailUsagePage);
    http.expectOne('/api/admin/reports/trail-usage/trails').flush([{ id: 'trail-1', name: 'Pine Trail' }]);
    fixture.detectChanges();
    return fixture;
  }

  it('submits the selected dates and trail and renders the returned totals', () => {
    const fixture = setup();
    fixture.componentInstance.form.setValue(query);
    fixture.nativeElement.querySelector('form').dispatchEvent(new Event('submit', { bubbles: true, cancelable: true }));
    const request = http.expectOne((req) => req.url === '/api/admin/reports/trail-usage');
    expect(request.request.method).toBe('GET');
    expect(request.request.params.get('trailId')).toBe(query.trailId);
    expect(request.request.params.get('startDate')).toBe(query.startDate);
    expect(request.request.params.get('endDate')).toBe(query.endDate);
    expect(fixture.componentInstance.form.disabled).toBe(true);
    request.flush(result);
    fixture.detectChanges();
    expect(fixture.nativeElement.querySelector('h2').textContent).toContain('Pine Trail');
    expect(Array.from(fixture.nativeElement.querySelectorAll('dd'), (el: any) => el.textContent.trim())).toEqual(['2', '3', '1']);
    expect(fixture.componentInstance.form.enabled).toBe(true);
  });

  it('rejects missing fields and reversed dates without an API request', () => {
    const fixture = setup();
    const page = fixture.componentInstance;
    page.generate();
    expect(page.form.invalid).toBe(true);
    page.form.setValue({ ...query, startDate: '2026-12-01' });
    page.generate();
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Start date must be on or before end date');
    http.expectNone((req) => req.url === '/api/admin/reports/trail-usage');
  });

  it('shows zero totals and an empty message for a valid period without hikes', () => {
    const fixture = setup();
    fixture.componentInstance.form.setValue({ ...query, endDate: query.startDate });
    fixture.componentInstance.generate();
    http.expectOne((req) => req.url === '/api/admin/reports/trail-usage')
      .flush({ ...result, endDate: query.startDate, numHikes: 0, numParticipants: 0, numCancelledHikes: 0 });
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('No hikes match this trail and period');
    expect(fixture.nativeElement.querySelectorAll('dd').length).toBe(3);
  });

  it('clears old results when filters change and shows errors without stale totals', () => {
    const fixture = setup();
    const page = fixture.componentInstance;
    page.form.setValue(query);
    page.generate();
    http.expectOne((req) => req.url === '/api/admin/reports/trail-usage').flush(result);
    page.form.controls.endDate.setValue('2026-12-01');
    expect(page.report()).toBeNull();
    page.generate();
    http.expectOne((req) => req.url === '/api/admin/reports/trail-usage')
      .flush({ message: 'Report data is unavailable. Please try again.' }, { status: 503, statusText: 'Unavailable' });
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Report data is unavailable');
    expect(fixture.nativeElement.querySelector('.report-results')).toBeNull();
    expect(page.generating()).toBe(false);
  });

  it('allows retrying a failed trail load', () => {
    const fixture = TestBed.createComponent(TrailUsagePage);
    http.expectOne('/api/admin/reports/trail-usage/trails').flush({}, { status: 503, statusText: 'Unavailable' });
    fixture.detectChanges();
    expect(fixture.nativeElement.textContent).toContain('Could not load trails');
    fixture.nativeElement.querySelector('.error-banner button').click();
    http.expectOne('/api/admin/reports/trail-usage/trails').flush([{ id: 'trail-1', name: 'Pine Trail' }]);
    expect(fixture.componentInstance.trailError()).toBe('');
  });
});
