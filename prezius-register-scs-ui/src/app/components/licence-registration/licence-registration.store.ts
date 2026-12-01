import { GetLicenceRegistrationResponseDto, RegistrationService } from '../../modules/openapi';
import { ComponentStore } from '@ngrx/component-store';
import { inject, Injectable } from '@angular/core';
import { EMPTY, Observable, switchMap, tap } from 'rxjs';
import { catchError, map, startWith } from 'rxjs/operators';
import { Store } from '@ngrx/store';
import { AppState } from '../../store/reducers/app.reducer';
import { FF_DFEA_3318, FF_PREZIUS_3_0 } from '../../store/selectors/feature-flags.selector';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';

export enum LicenceRegistrationLoadingStatus {
  INITIAL,
  IN_PROGRESS,
  SUCCESS,
  ERROR,
}

export interface LicenceRegistrationState {
  licenceRegistration: GetLicenceRegistrationResponseDto;
  loadingStatus: LicenceRegistrationLoadingStatus;
}

export interface ViewModel {
  licenceRegistration: GetLicenceRegistrationResponseDto;
  loadingStatus: LicenceRegistrationLoadingStatus;
  isOwner: boolean;
  hasUpdateRole: boolean;
  featureFlagRenewalsAndDeletionsEnabled: boolean;
  featureFlagCompanionDocumentsEnabled: boolean;
}

@Injectable()
export class LicenceRegistrationStore extends ComponentStore<LicenceRegistrationState> {
  private readonly getLicenceRegistrationsService = inject(RegistrationService);
  private readonly authorizationService = inject(QdAuthorizationService);
  private readonly globalStore = inject(Store<AppState>);

  constructor() {
    super({
      loadingStatus: LicenceRegistrationLoadingStatus.INITIAL,
      licenceRegistration: null,
    });
  }

  private readonly loadingStatus$ = this.select((state) => state.loadingStatus);
  readonly licenceRegistration$ = this.select((state) => state.licenceRegistration);

  readonly userBpIds$: Observable<string[]> = this.authorizationService.getPartnersMatchingRole({ resource: 'registration', operation: 'read' }).pipe(startWith([] as string[]));

  readonly isOwner$: Observable<boolean> = this.select(this.licenceRegistration$, this.userBpIds$, (licenceRegistration, bpIds): boolean => {
    return !!licenceRegistration?.businessPartnerId && bpIds.includes(licenceRegistration.businessPartnerId);
  });

  readonly hasUpdateRole$: Observable<boolean> = this.select(
    this.authorizationService.hasRoleForAllPartners({ system: 'prezius', resource: 'marklicence-registration', operation: 'update' }).pipe(startWith(false)),
    (hasRole: boolean): boolean => hasRole,
  );

  readonly featureFlagRenewalsAndDeletionsEnabled$: Observable<boolean> = this.globalStore.select(FF_PREZIUS_3_0).pipe(map((enabled) => !!enabled));
  readonly featureFlagCompanionDocumentsEnabled$: Observable<boolean> = this.globalStore.select(FF_DFEA_3318).pipe(map((enabled: boolean | undefined): boolean => !!enabled));

  readonly viewModel$: Observable<ViewModel> = this.select({
    loadingStatus: this.loadingStatus$,
    licenceRegistration: this.licenceRegistration$,
    isOwner: this.isOwner$,
    hasUpdateRole: this.hasUpdateRole$,
    featureFlagRenewalsAndDeletionsEnabled: this.featureFlagRenewalsAndDeletionsEnabled$,
    featureFlagCompanionDocumentsEnabled: this.featureFlagCompanionDocumentsEnabled$,
  });

  private readonly setLicenceRegistrationLoadingInProgress = this.updater((state) => ({
    ...state,
    loadingStatus: LicenceRegistrationLoadingStatus.IN_PROGRESS,
  }));
  private readonly setLicenceRegistrationLoadingFailed = this.updater((state) => ({
    ...state,
    loadingStatus: LicenceRegistrationLoadingStatus.ERROR,
  }));

  private readonly setLicenceRegistration = this.updater((state: LicenceRegistrationState, licenceRegistration: GetLicenceRegistrationResponseDto) => ({
    ...state,
    licenceRegistration,
    loadingStatus: LicenceRegistrationLoadingStatus.SUCCESS,
  }));

  readonly loadLicenceRegistration = this.effect((id$: Observable<string>) =>
    id$.pipe(
      switchMap((id) => {
        this.setLicenceRegistrationLoadingInProgress();
        return this.getLicenceRegistrationsService.getLicenceRegistration(id).pipe(
          tap({
            next: (loadedLicenceRegistration) => {
              this.setLicenceRegistration(loadedLicenceRegistration);
            },
            error: () => this.setLicenceRegistrationLoadingFailed(),
          }),
          catchError(() => EMPTY),
        );
      }),
    ),
  );

  readonly regenerateRegistrationPdfDocument = this.effect((id$: Observable<string>) =>
    id$.pipe(
      switchMap((id) =>
        this.getLicenceRegistrationsService.regenerateRegistrationPdfDocument(id).pipe(
          tap({
            error: (error: Error) => console.error(error),
          }),
          catchError(() => EMPTY),
        ),
      ),
    ),
  );

  readonly deleteLicenceRegistration = this.effect((id$: Observable<string>) =>
    id$.pipe(
      switchMap((id) =>
        this.getLicenceRegistrationsService.deleteRegistration(id).pipe(
          tap({
            next: () => this.loadLicenceRegistration(id),
            error: (error: Error) => console.error(error),
          }),
          catchError(() => EMPTY),
        ),
      ),
    ),
  );
}
