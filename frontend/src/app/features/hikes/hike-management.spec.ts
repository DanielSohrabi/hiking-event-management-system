import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { TestbedHarnessEnvironment } from '@angular/cdk/testing/testbed';
import { NgForm } from '@angular/forms';
import { MatAutocompleteHarness } from '@angular/material/autocomplete/testing';
import { MAT_DIALOG_DATA, MatDialog, MatDialogRef } from '@angular/material/dialog';
import { Router, provideRouter } from '@angular/router';
import { CreateHikePage } from './create-hike-page';
import { CancelHikeDialog, ManageHikesPage } from './manage-hikes-page';

describe('Hike management', () => {
  let http: HttpTestingController;
  const dialog = { close: vi.fn(), disableClose: false };
  beforeEach(() => {
    dialog.close.mockReset(); dialog.disableClose = false;
    TestBed.configureTestingModule({
      imports: [CreateHikePage, CancelHikeDialog, ManageHikesPage],
      providers: [provideRouter([]), provideHttpClient(), provideHttpClientTesting(),
        { provide: MatDialog, useValue: { open: vi.fn() } },
        { provide: MAT_DIALOG_DATA, useValue: { id: 'hike-1', title: 'Club hike' } },
        { provide: MatDialogRef, useValue: dialog }],
    });
    http = TestBed.inject(HttpTestingController);
  });
  afterEach(() => http.verify());

  it('searches and selects trails in one field and clears an edited selection', async () => {
    const fixture = TestBed.createComponent(CreateHikePage);
    http.expectOne('/api/manage/trails').flush([
      { id: 'mer-bleue', name: 'Mer Bleue Boardwalk', difficulty: 'EASY', openSeason: 'Year round', latitude: 45.4, longitude: -75.5, hikingPermitted: true, routePoints: [{ latitude: 45.4, longitude: -75.5 }, { latitude: 45.401, longitude: -75.501 }] },
      { id: 'pink-lake', name: 'Pink Lake', difficulty: 'MODERATE', openSeason: 'Summer', latitude: 45.5, longitude: -75.8, hikingPermitted: true, routePoints: [{ latitude: 45.5, longitude: -75.8 }, { latitude: 45.501, longitude: -75.801 }] },
    ]);
    fixture.detectChanges();
    const field = await TestbedHarnessEnvironment.loader(fixture).getHarness(MatAutocompleteHarness);
    expect(fixture.nativeElement.querySelector('[name="trailSearch"]')).toBeNull();

    await field.enterText('bleue');
    expect(await Promise.all((await field.getOptions()).map((option) => option.getText()))).toEqual(['Mer Bleue Boardwalk']);
    await field.selectOption({ text: 'Mer Bleue Boardwalk' });
    expect(await field.getValue()).toBe('Mer Bleue Boardwalk');
    expect(fixture.componentInstance.selectedTrail()?.id).toBe('mer-bleue');
    expect(fixture.nativeElement.querySelector('.trail-summary').textContent).toContain('EASY');

    await field.clear();
    await field.enterText('pink');
    expect(fixture.componentInstance.selectedTrail()).toBeUndefined();
    fixture.componentInstance.submit({ invalid: false } as NgForm);
    http.expectNone('/api/hikes');
    expect(await Promise.all((await field.getOptions()).map((option) => option.getText()))).toEqual(['Pink Lake']);
    await field.selectOption({ text: 'Pink Lake' });
    expect(fixture.componentInstance.selectedTrail()?.id).toBe('pink-lake');
  });

  it('requires selecting a real trail when the search has no matches', async () => {
    const fixture = TestBed.createComponent(CreateHikePage);
    http.expectOne('/api/manage/trails').flush([
      { id: 'trail-1', name: 'Mer Bleue Boardwalk', hikingPermitted: true, routePoints: [] },
    ]);
    fixture.detectChanges();
    const field = await TestbedHarnessEnvironment.loader(fixture).getHarness(MatAutocompleteHarness);
    await field.enterText('not a trail');
    const options = await field.getOptions();
    expect(await options[0].getText()).toBe('No matching trails');
    expect(await options[0].isDisabled()).toBe(true);
    await field.blur();
    fixture.componentInstance.submit({ invalid: false } as NgForm);
    http.expectNone('/api/hikes');
    expect(fixture.componentInstance.trailId()).toBe('');
  });

  it('submits the organizer-selected meeting point with the hike', () => {
    const navigate = vi.spyOn(TestBed.inject(Router), 'navigate').mockResolvedValue(true);
    const fixture = TestBed.createComponent(CreateHikePage);
    const page = fixture.componentInstance;
    const trail = {
      id: 'trail-1',
      name: 'Mer Bleue Boardwalk',
      difficulty: 'EASY',
      openSeason: 'Year round',
      latitude: 45.4,
      longitude: -75.5,
      hikingPermitted: true,
      routePoints: [
        { latitude: 45.4, longitude: -75.5 },
        { latitude: 45.401, longitude: -75.501 },
      ],
    };
    http.expectOne('/api/manage/trails').flush([trail]);
    page.selectTrail(trail);
    page.setMeetingPoint({ latitude: 45.402, longitude: -75.502 });
    Object.assign(page.model, {
      title: 'Boardwalk hike',
      description: 'Meet by the south entrance',
      startDate: '2027-01-10',
      startTime: '10:00',
      registrationDeadline: '2027-01-09T10:00',
    });

    page.submit({ invalid: false } as NgForm);

    const request = http.expectOne('/api/hikes');
    expect(request.request.body.meetingLatitude).toBe(45.402);
    expect(request.request.body.meetingLongitude).toBe(-75.502);
    request.flush({ id: 'hike-1' });
    expect(navigate).toHaveBeenCalledWith(
      ['/my-hikes'],
      { queryParams: { created: 'hike-1' } },
    );
    navigate.mockRestore();
  });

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
    http.expectOne('/api/manage/trails').flush([{ id: 'trail-1', name: 'Trail', hikingPermitted: true, latitude: 45.4, longitude: -75.5, routePoints: [] }]);
    page.trailId.set('trail-1');
    Object.assign(page.model, { title: 'Club hike', description: 'A walk', startDate: '2027-01-10', startTime: '10:00', registrationDeadline: '2027-01-09T10:00' });
    page.submit({ invalid: false } as NgForm);
    const request = http.expectOne('/api/hikes');
    expect(request.request.body.trailId).toBe('trail-1');
    expect(request.request.body.creatorId).toBeUndefined();
    expect(request.request.body.meetingLatitude).toBeUndefined();
    request.flush({ message: 'Outside trail season' }, { status: 400, statusText: 'Bad Request' });
    expect(page.model.title).toBe('Club hike');
    expect(page.error()).toBe('Outside trail season');
    expect(page.saving()).toBe(false);
  });

  it('confirms admin trigger actions and shows the server result', () => {
    const confirm = vi.spyOn(window, 'confirm').mockReturnValue(true);
    const fixture = TestBed.createComponent(ManageHikesPage);
    http.expectOne('/api/manage/hikes').flush({ canCreate: false, administrator: true, hikes: [] });
    const page = fixture.componentInstance;

    page.runTrigger('close');

    const request = http.expectOne('/api/admin/triggers/close-hikes');
    expect(request.request.method).toBe('POST');
    request.flush({ selected: 2, succeeded: 1, failedHikeIds: ['hike-2'] });
    expect(page.triggerMessage()).toContain('1 of 2 selected hikes processed successfully');
    expect(page.triggerMessage()).toContain('hike-2');
    expect(page.triggering()).toBeNull();
    http.expectOne('/api/manage/hikes').flush({ canCreate: false, administrator: true, hikes: [] });

    const hike = {
      id: 'hike-1',
      title: 'Club hike',
      description: 'A club outing',
      trailName: 'Trail',
      startDate: '2027-01-10T10:00:00',
      registrationDeadline: '2027-01-09T10:00:00',
      durationMinutes: 120,
      capacity: 4,
      remainingSpots: 4,
      difficulty: 'EASY',
      status: 'OPEN',
      latitude: 45.4,
      longitude: -75.5,
      canCancel: false,
      cancellationReason: null,
      routePoints: [],
    };
    page.runHikeTrigger(hike, 'reminders');
    const individualRequest = http.expectOne('/api/admin/triggers/send-reminders/hike-1');
    expect(individualRequest.request.method).toBe('POST');
    individualRequest.flush({ selected: 1, succeeded: 1, failedHikeIds: [] });
    expect(page.hikeTriggerMessages()['hike-1']).toBe('Reminder sent.');
    http.expectOne('/api/manage/hikes').flush({ canCreate: false, administrator: true, hikes: [] });

    fixture.destroy();
    confirm.mockRestore();
  });
});
