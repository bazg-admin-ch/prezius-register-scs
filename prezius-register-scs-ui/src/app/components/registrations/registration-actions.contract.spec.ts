import { DatePipe } from '@angular/common';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { TestBed } from '@angular/core/testing';
import { provideMockStore } from '@ngrx/store/testing';
import { TranslateModule } from '@ngx-translate/core';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { of } from 'rxjs';
import { GetLicenceRegistrationResponseDto, GetMarkRegistrationResponseDto, RegistrationStatus } from '../../modules/openapi';
import { ToTranslatedStatusPipe } from '../../pipes/to-translated-status.pipe';
import { LicenceRegistrationStore } from '../licence-registration/licence-registration.store';
import { MarkRegistrationComponentStore } from '../mark-registration/mark-registration.component.store';
import markResponse from '../../../../../prezius-register-scs-web/src/test/resources/rest-bodies/response/get-mark-registration-actions.json';
import licenceResponse from '../../../../../prezius-register-scs-web/src/test/resources/rest-bodies/response/get-licence-registration-actions.json';

describe('Registration detail action HTTP contracts', () => {
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [TranslateModule.forRoot()],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        MarkRegistrationComponentStore,
        LicenceRegistrationStore,
        DatePipe,
        ToTranslatedStatusPipe,
        provideMockStore({ initialState: { featureFlags: {} } }),
        { provide: QdAuthorizationService, useValue: { getPartnersMatchingRole: () => of([]), hasRoleForAllPartners: () => of(false) } },
      ],
    });
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('should consume the exact shared mark endpoint response without recalculating its actions', () => {
    const storeUnderTest = TestBed.inject(MarkRegistrationComponentStore);
    let actual: GetMarkRegistrationResponseDto;
    storeUnderTest.markRegistrationDetails$.subscribe((detail) => (actual = detail));

    storeUnderTest.getMarkRegistrationDetails({ markRegistrationId: markResponse.id });

    const request = http.expectOne(`/ui-api/mark-registrations/${markResponse.id}`);
    expect(request.request.method).toBe('GET');
    request.flush(markResponse);
    expect(actual).toEqual(markResponse);
    expect(actual.actions[1].targetRegistrationId).toBe(markResponse.licenceRegistration.id);
  });

  it('should consume the exact shared licence endpoint response without recalculating its actions', () => {
    const storeUnderTest = TestBed.inject(LicenceRegistrationStore);
    let actual: GetLicenceRegistrationResponseDto;
    storeUnderTest.licenceRegistration$.subscribe((detail) => (actual = detail));

    storeUnderTest.loadLicenceRegistration(licenceResponse.id);

    const request = http.expectOne(`/ui-api/licence-registrations/${licenceResponse.id}`);
    expect(request.request.method).toBe('GET');
    request.flush(licenceResponse);
    expect(actual).toEqual(licenceResponse);
  });

  it('should reload and consume server actions after successful employee deactivation', () => {
    const storeUnderTest = TestBed.inject(LicenceRegistrationStore);
    let actual: GetLicenceRegistrationResponseDto;
    storeUnderTest.licenceRegistration$.subscribe((detail) => (actual = detail));
    const inactiveResponse = { ...licenceResponse, status: RegistrationStatus.Inactive, actions: [licenceResponse.actions[0]] };

    storeUnderTest.deleteLicenceRegistration(licenceResponse.id);

    const deletion = http.expectOne(`/ui-api/registrations/${licenceResponse.id}`);
    expect(deletion.request.method).toBe('DELETE');
    deletion.flush(null, { status: 204, statusText: 'No Content' });
    const reload = http.expectOne(`/ui-api/licence-registrations/${licenceResponse.id}`);
    expect(reload.request.method).toBe('GET');
    reload.flush(inactiveResponse);
    expect(actual).toEqual(inactiveResponse);
  });
});
