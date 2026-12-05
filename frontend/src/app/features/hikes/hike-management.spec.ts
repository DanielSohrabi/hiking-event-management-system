import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { NgForm } from '@angular/forms';
import { MAT_DIALOG_DATA, MatDialogRef } from '@angular/material/dialog';
import { provideRouter } from '@angular/router';
import { CreateHikePage } from './create-hike-page';
import { CancelHikeDialog } from './manage-hikes-page';

describe('Hike management', () => {
  let http: HttpTestingController;
  const dialog = { close: vi.fn(), disableClose: false };
  beforeEach(() => {
    dialog.close.mockReset(); dialog.disableClose = false;
    TestBed.configureTestingModule({
      imports: [CreateHikePage, CancelHikeDialog],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting(),
        { provide: MAT_DIALOG_DATA, useValue: { id: 'hike-1', title: 'Club hike' } },
        { provide: MatDialogRef, useValue: dialog }],
    });
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('keeps the cancellation dialog open and reason intact on a rejected request', () => {
    const page = TestBed.createComponent(CancelHikeDialog).componentInstance;
    page.reason = 'Unsafe conditions'; page.cancel(); page.cancel();
    const request = http.expectOne('/api/hikes/hike-1/cancel');
    expect(request.request.body).toEqual({ reason: 'Unsafe conditions' });
    request.flush({ message: 'Hike cannot be cancelled' }, { status: 400, statusText: 'Bad Request' });
    expect(page.reason).toBe('Unsafe conditions');
    expect(page.error()).toBe('Hike cannot be cancelled');
    expect(dialog.close).not.toHaveBeenCalled();
    expect(page.saving()).toBe(false);
  });

  it('does not submit a blank reason and closes only after a successful cancellation', () => {
    const page = TestBed.createComponent(CancelHikeDialog).componentInstance;
    page.reason = '   '; page.cancel(); http.expectNone('/api/hikes/hike-1/cancel');
    page.reason = 'Weather'; page.cancel();
    expect(dialog.close).not.toHaveBeenCalled();
    http.expectOne('/api/hikes/hike-1/cancel').flush({ cancelled: true });
    expect(dialog.close).toHaveBeenCalledWith(true);
  });

  it('preserves create form values after server validation fails', () => {
    const page = TestBed.createComponent(CreateHikePage).componentInstance;
    http.expectOne('/api/manage/trails').flush([{ id: 'trail-1', name: 'Trail', hikingPermitted: true }]);
    page.trailId.set('trail-1');
    Object.assign(page.model, { title: 'Club hike', description: 'A walk', startDate: '2027-01-10', startTime: '10:00', registrationDeadline: '2027-01-09T10:00' });
    page.submit({ invalid: false } as NgForm);
    const request = http.expectOne('/api/hikes');
    expect(request.request.body.trailId).toBe('trail-1');
    expect(request.request.body.creatorId).toBeUndefined();
    request.flush({ message: 'Outside trail season' }, { status: 400, statusText: 'Bad Request' });
    expect(page.model.title).toBe('Club hike');
    expect(page.error()).toBe('Outside trail season');
    expect(page.saving()).toBe(false);
  });
});
