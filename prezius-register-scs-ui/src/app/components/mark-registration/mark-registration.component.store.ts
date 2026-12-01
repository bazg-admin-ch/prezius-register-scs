import { inject, Injectable } from '@angular/core';
import { ComponentStore } from '@ngrx/component-store';
import { GetMarkRegistrationResponseDto, RegistrationService } from '../../modules/openapi';
import { Observable, of } from 'rxjs';
import { catchError, map, startWith, switchMap } from 'rxjs/operators';
import { TranslateService } from '@ngx-translate/core';
import { HeaderFacetsInfos } from './mark-registration-header-data-resolver.service';
import { ToTranslatedStatusPipe } from '../../pipes/to-translated-status.pipe';
import { DatePipe } from '@angular/common';
import { Store } from '@ngrx/store';
import { AppState } from '../../store/reducers/app.reducer';
import { FF_DFEA_3318, FF_PREZIUS_3_0 } from '../../store/selectors/feature-flags.selector';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';

export interface RegistrationComponentState {
  markRegistration: GetMarkRegistrationResponseDto;
}

export interface ViewModel {
  data: GetMarkRegistrationResponseDto;
  translations: string[];
  featureFlagRenewalsAndDeletionsEnabled: boolean | null;
  featureFlagCompanionDocumentsEnabled: boolean;
  isOwner: boolean;
  hasUpdateRole?: boolean;
}

@Injectable()
export class MarkRegistrationComponentStore extends ComponentStore<RegistrationComponentState> {
  private readonly getMarkRegistrationApiService: RegistrationService = inject(RegistrationService);
  private readonly translate: TranslateService = inject(TranslateService);
  private readonly toTranslatedStatus: ToTranslatedStatusPipe = inject(ToTranslatedStatusPipe);
  private readonly datePipe: DatePipe = inject(DatePipe);
  private readonly globalStore: Store<AppState> = inject(Store<AppState>);
  private readonly authorizationService: QdAuthorizationService = inject(QdAuthorizationService);

  constructor() {
    super({
      markRegistration: {} as GetMarkRegistrationResponseDto,
    });
  }

  readonly markRegistrationDetails$: Observable<GetMarkRegistrationResponseDto> = this.select((state: RegistrationComponentState) => state.markRegistration);
  readonly featureFlagRenewalsAndDeletionsEnabled$: Observable<boolean | null> = this.globalStore.select(FF_PREZIUS_3_0).pipe(map((v) => v ?? null));
  readonly featureFlagCompanionDocumentsEnabled$: Observable<boolean> = this.globalStore.select(FF_DFEA_3318).pipe(map((enabled: boolean | undefined): boolean => !!enabled));
  readonly userBpIds$: Observable<string[]> = this.authorizationService.getPartnersMatchingRole({ resource: 'registration', operation: 'read' }).pipe(startWith([] as string[]));
  readonly isOwner$: Observable<boolean> = this.select(this.markRegistrationDetails$, this.userBpIds$, (registration, bpIds) => {
    return !!registration.businessPartnerId && bpIds.includes(registration.businessPartnerId);
  });
  readonly hasUpdateRole$: Observable<boolean> = this.select(
    this.authorizationService.hasRoleForAllPartners({ system: 'prezius', resource: 'marklicence-registration', operation: 'update' }).pipe(startWith(false)),
    (hasRole: boolean): boolean => hasRole,
  );
  readonly translations$: Observable<string[]> = this.translate.stream([
    'i18n.detailview.characteristics.markType.responsibilityMark',
    'i18n.detailview.characteristics.markType.meltersMark',
    'i18n.detailview.characteristics.markType.individualMeltersMark',
    'i18n.detailview.characteristics.markType.assayersMark',
    'i18n.detailview.characteristics.markType.collectiveResponsibilityMark',
    'i18n.mainView.table.headers.status.INACTIVE',
    'i18n.mainView.table.headers.status.ACTIVE',
    'i18n.detailview.characteristics.licenceType.meltersLicence',
    'i18n.detailview.characteristics.licenceType.individualMeltersLicence',
    'i18n.detailview.characteristics.licenceType.assayersLicence',
    'i18n.detailview.characteristics.licenceType.purchaseLicence',
    'i18n.detailview.characteristics.licenceType.purchaseRegistration',
    'i18n.detailview.characteristics.licenceType.additionalLicenceForTradingInBanking',
    'i18n.detailview.characteristics.changelogtable.businessPartnerChanged',
    'i18n.detailview.characteristics.changelogtable.deletion',
    'i18n.detailview.characteristics.changelogtable.registration',
    'i18n.detailview.characteristics.changelogtable.renewal',
    'i18n.detailview.characteristics.changelogtable.transferOfMark',
  ]);

  readonly viewModel$: Observable<ViewModel> = this.select({
    data: this.markRegistrationDetails$,
    translations: this.translations$,
    featureFlagRenewalsAndDeletionsEnabled: this.featureFlagRenewalsAndDeletionsEnabled$,
    featureFlagCompanionDocumentsEnabled: this.featureFlagCompanionDocumentsEnabled$,
    isOwner: this.isOwner$,
    hasUpdateRole: this.hasUpdateRole$,
  });

  readonly updateMarkRegistrationDetails = this.updater((state: RegistrationComponentState, response: GetMarkRegistrationResponseDto) => ({
    ...state,
    markRegistration: response,
  }));

  readonly headerFacetsInfos$: Observable<HeaderFacetsInfos> = this.select(
    this.markRegistrationDetails$,
    this.translate.stream([
      'i18n.detailview.characteristics.markType.responsibilityMark',
      'i18n.detailview.characteristics.markType.meltersMark',
      'i18n.detailview.characteristics.markType.individualMeltersMark',
      'i18n.detailview.characteristics.markType.assayersMark',
      'i18n.detailview.characteristics.markType.collectiveResponsibilityMark',
      'i18n.mainView.table.headers.status.INACTIVE',
      'i18n.mainView.table.headers.status.ACTIVE',
      'i18n.detailview.action.shabPublication',
    ]),
    (markRegistrations: GetMarkRegistrationResponseDto, translations: string[]): HeaderFacetsInfos => {
      return {
        status: translations[this.toTranslatedStatus.transform(markRegistrations.status)],
        id: markRegistrations.businessId || '',
        registeredAt: this.datePipe.transform(markRegistrations.registeredOn, 'dd.MM.yyyy') || '',
        ...(markRegistrations.shabPublicationDeeplink && {
          shabPublication: [{ label: translations['i18n.detailview.action.shabPublication'], url: markRegistrations.shabPublicationDeeplink }],
        }),
      };
    },
  );

  readonly getMarkRegistrationDetails = this.effect(
    (
      props$: Observable<{
        markRegistrationId: string;
      }>,
    ): Observable<void> => {
      return props$.pipe(
        switchMap((props: { markRegistrationId: string }): Observable<void> => {
          return this.getMarkRegistrationApiService.getMarkRegistration(props.markRegistrationId).pipe(
            map((response: GetMarkRegistrationResponseDto): void => {
              this.updateMarkRegistrationDetails(response);
            }),
            catchError((error: Error): Observable<never> => {
              console.error(error);
              return of();
            }),
          );
        }),
      );
    },
  );

  readonly regenerateRegistrationPdfDocument = this.effect((registrationId$: Observable<string>): Observable<void> => {
    return registrationId$.pipe(
      switchMap(
        (registrationId: string): Observable<void> =>
          this.getMarkRegistrationApiService.regenerateRegistrationPdfDocument(registrationId).pipe(
            map((): void => undefined),
            catchError((error: Error): Observable<never> => {
              console.error(error);
              return of();
            }),
          ),
      ),
    );
  });

  readonly deleteMarkRegistration = this.effect(
    (
      props$: Observable<{
        markRegistrationId: string;
      }>,
    ): Observable<void> => {
      return props$.pipe(
        switchMap((props: { markRegistrationId: string }): Observable<void> => {
          return this.getMarkRegistrationApiService.deleteRegistration(props.markRegistrationId).pipe(
            map((): void => {
              this.getMarkRegistrationDetails({ markRegistrationId: props.markRegistrationId });
            }),
            catchError((error: Error): Observable<never> => {
              console.error(error);
              return of();
            }),
          );
        }),
      );
    },
  );
}
