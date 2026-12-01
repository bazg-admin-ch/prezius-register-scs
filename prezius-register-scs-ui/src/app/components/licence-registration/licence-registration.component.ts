import { Component, inject, OnInit } from '@angular/core';
import { LicenceRegistrationLoadingStatus, LicenceRegistrationStore, ViewModel } from './licence-registration.store';
import { ActivatedRoute, Router } from '@angular/router';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { ToTranslatedStatusPipe } from '../../pipes/to-translated-status.pipe';
import {
  ContainedMarkRegistrationDto,
  GetLicenceRegistrationResponseDto,
  MarkType,
  RegistrationChangeLogDto,
  RegistrationChangeType,
  ServiceUrlsResponseDto,
  RegistrationActionDto,
  RegistrationActionKindDto,
} from '../../modules/openapi';
import {
  QD_PAGE_OBJECT_RESOLVER_TOKEN,
  QdButtonModule,
  QdContactCardModule,
  QdContactData,
  QdDialogConfig,
  QdDialogService,
  QdDialogSize,
  QdMenuButtonActionConfig,
  QdPageConfigCustom,
  QdPageModule,
  QdSectionConfig,
  QdSectionModule,
  QdSpinnerModule,
  QdTableConfig,
  QdTableData,
  QdTableModule,
} from '@quadrel-enterprise-ui/framework';
import { ToTranslatedLicenceTypePipe } from '../../pipes/to-translated-licence-type.pipe';
import { Observable, switchMap, take } from 'rxjs';
import { filter, map } from 'rxjs/operators';
import { LicenceRegistrationHeaderDataResolverService } from './licence-registration-header-data-resolver.service';
import { ToMarktypePipe } from '../../pipes/to-marktype.pipe';
import { MarkInformationDialogComponent } from './mark-information-dialog/mark-information-dialog.component';
import { DeactivationDialogComponent, DeactivationDialogData } from '../shared/deactivation-dialog/deactivation-dialog.component';
import { ToChangetypePipe } from '../../pipes/to-changetype.pipe';
import { AsyncPipe, DatePipe } from '@angular/common';
import { Store } from '@ngrx/store';
import { loadFeatureFlags } from '../../store/actions/feature-flag.action';
import { ServiceUrlsService } from '../../services/service-urls.service';
import { removeTrailingSlashes } from '../../services/url-utils';
import { EXTERNAL_NAVIGATOR } from '../../services/external-navigator';
import { MarkActionDialogComponent } from '../shared/mark-action-dialog/mark-action-dialog.component';

@Component({
  selector: 'app-licence-registration',
  templateUrl: './licence-registration.component.html',
  providers: [
    LicenceRegistrationStore,
    ToTranslatedStatusPipe,
    ToTranslatedLicenceTypePipe,
    ToMarktypePipe,
    ToChangetypePipe,
    DatePipe,
    {
      provide: QD_PAGE_OBJECT_RESOLVER_TOKEN,
      useClass: LicenceRegistrationHeaderDataResolverService,
    },
  ],
  imports: [QdPageModule, QdSectionModule, QdContactCardModule, QdButtonModule, QdTableModule, QdSpinnerModule, AsyncPipe, TranslatePipe],
})
export class LicenceRegistrationComponent implements OnInit {
  private readonly store = inject(LicenceRegistrationStore);
  private readonly route = inject(ActivatedRoute);
  private readonly translate = inject(TranslateService);
  private readonly dialogService = inject(QdDialogService);
  private readonly toTranslatedLicence = inject(ToTranslatedLicenceTypePipe);
  private readonly toTranslatedMark = inject(ToMarktypePipe);
  private readonly changeTypePipe = inject(ToChangetypePipe);
  private readonly datePipe: DatePipe = inject(DatePipe);
  private readonly globalStore = inject(Store);
  private readonly serviceUrlsService = inject(ServiceUrlsService);
  private readonly externalNavigator = inject(EXTERNAL_NAVIGATOR);
  private readonly router = inject(Router);

  readonly viewModel$: Observable<ViewModel> = this.store.viewModel$;

  ownerSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.licence.sections.owner.title',
    },
  };

  ownerSectionConfigCertificates: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.owner.title.certificates',
    },
  };

  containedMarksSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.licence.sections.containedMarks.title',
    },
  };

  historySectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.history.title',
    },
  };

  historyTableConfig: QdTableConfig<historyTableColumns> = {
    whichColumnFillsWidth: 'harmonized',
    columns: [
      { column: 'action', type: 'text' },
      { column: 'details', type: 'text' },
      { column: 'date', type: 'text' },
    ],
    emptyStateView: {
      disabled: false,
    },
    i18ns: 'i18n.detailview.historytable.headers',
  };

  pageConfig$!: Observable<QdPageConfigCustom<HeaderFacetsItems>>;

  ngOnInit(): void {
    this.globalStore.dispatch(loadFeatureFlags());

    this.loadLicenceRegistration();

    this.pageConfig$ = this.store.viewModel$.pipe(
      filter((viewModel): viewModel is ViewModel & { licenceRegistration: GetLicenceRegistrationResponseDto } => !!viewModel.licenceRegistration),
      switchMap((viewModel) => this.resolveQdPageConfig(viewModel)),
    );
  }

  loadLicenceRegistration(): void {
    const registrationId: string = this.route.snapshot.paramMap.get('registrationId');
    this.store.loadLicenceRegistration(registrationId);
    this.store.regenerateRegistrationPdfDocument(registrationId);
  }

  protected readonly LicenceRegistrationLoadingStatus = LicenceRegistrationLoadingStatus;

  resolveContactCardData(licenceRegistration: GetLicenceRegistrationResponseDto): QdContactData {
    return {
      contactFunction: {
        i18n: 'i18n.contact.function.owner',
      },
      companyName: licenceRegistration.businessPartnerName,

      address: {
        street: licenceRegistration.businessPartnerStreet,
        countryCode: licenceRegistration.businessPartnerCountry,
        postalCode: licenceRegistration.businessPartnerZipCode,
        city: licenceRegistration.businessPartnerCity,
      },
    } as QdContactData;
  }

  resolveQdPageConfig(viewModel: ViewModel): Observable<QdPageConfigCustom<HeaderFacetsItems>> {
    const licenceRegistration = viewModel.licenceRegistration;

    return this.translate.get(this.toTranslatedLicence.transform(licenceRegistration.licenceType)).pipe(
      map((licenceTranslation: string): QdPageConfigCustom<HeaderFacetsItems> => {
        const customActions: QdMenuButtonActionConfig[] = (licenceRegistration.actions ?? []).map((action) => ({
          label: { i18n: action.labelKey },
          handler: (): void => this.handleAction(action, licenceRegistration, licenceTranslation),
        }));

        return {
          title: {
            i18n: `${licenceTranslation} ${licenceRegistration.businessPartnerName}`,
          },
          pageType: 'custom',
          pageTypeConfig: {
            customActions,
          },
          headerFacets: [
            {
              name: 'status',
              label: {
                i18n: 'i18n.detailview.header.status',
              },
              options: {
                type: 'status',
                state: {
                  Aktiv: 'positive',
                  Active: 'positive',
                  Actif: 'positive',
                  Attivo: 'positive',
                  Inaktiv: 'critical',
                  Inactif: 'critical',
                  Inactive: 'critical',
                  Inattivo: 'critical',
                },
              },
            },
            {
              name: 'id',
              label: {
                i18n: 'i18n.detailview.header.licenceNumber',
              },
              options: {
                type: 'value',
              },
            },
            {
              name: 'registeredAt',
              label: {
                i18n: 'i18n.detailview.header.licence.registrationDate',
              },
              options: {
                type: 'value',
              },
            },
            ...(licenceRegistration.shabPublicationDeeplink
              ? [
                  {
                    name: 'shabPublication' as const,
                    label: { i18n: 'i18n.detailview.header.shabPublication' },
                    options: { type: 'references' as const },
                  },
                ]
              : []),
          ],
        };
      }),
    );
  }

  resolveMarksTableData(markRegistrations: ContainedMarkRegistrationDto[]): Observable<QdTableData<markTableColumns>> {
    return this.translate.get(Object.values(MarkType).map((markType: MarkType): string => this.toTranslatedMark.transform(markType))).pipe(
      map((translations): QdTableData<markTableColumns> => {
        return markRegistrations.map((mark) => ({
          id: mark.businessId,
          owner: mark.businessPartnerName,
          type: translations[this.toTranslatedMark.transform(mark.markType)],
        })) as QdTableData<markTableColumns>;
      }),
    );
  }

  resolveMarksTableConfig(markRegistrations: ContainedMarkRegistrationDto[]): QdTableConfig<markTableColumns> {
    return {
      whichColumnFillsWidth: 'harmonized',
      columns: [
        { column: 'id', type: 'text' },
        { column: 'owner', type: 'text' },
        { column: 'type', type: 'text' },
      ],
      emptyStateView: {
        disabled: false,
      },
      i18ns: 'i18n.detailview.marktable.headers',
      primaryAction: {
        handler: ({ index }): void => {
          const config: QdDialogConfig = {
            dialogSize: QdDialogSize.Default,
            hideCloseHeaderButton: false,
            data: markRegistrations[index],
            title: {
              i18n: this.translate.instant('i18n.detailview.dialog.mark', { id: markRegistrations[index].businessId }),
            },
          };
          this.dialogService.open(MarkInformationDialogComponent, config);
        },
      },
    };
  }

  resolveHistoryTableData(changeLogs: RegistrationChangeLogDto[]): Observable<QdTableData<historyTableColumns>> {
    return this.translate.get(Object.values(RegistrationChangeType).map((changeType: RegistrationChangeType): string => this.changeTypePipe.transform(changeType))).pipe(
      map((translations) =>
        changeLogs
          .map((changeLog) => ({
            action: translations[this.changeTypePipe.transform(changeLog.changeType)],
            details: changeLog.oldBusinessPartnerName || '',
            date: this.datePipe.transform(changeLog.changedOn, 'dd.MM.yyyy') || '',
          }))
          .sort((a, b): number => (a.date >= b.date ? -1 : 1)),
      ),
    );
  }

  exportPDF: () => void = (): void => {
    this.store.viewModel$.pipe(take(1)).subscribe((viewModel: ViewModel) => {
      const { deepLinkDe, deepLinkFr, deepLinkIt, deepLinkEn } = viewModel.licenceRegistration.pdfDeepLink;
      const map: Record<string, string> = { de: deepLinkDe, fr: deepLinkFr, it: deepLinkIt, en: deepLinkEn };
      const url = map[this.translate.currentLang] ?? deepLinkEn;
      window.open(url, '_blank');
    });
  };

  openDocumentsDeeplink(licenceRegistration: GetLicenceRegistrationResponseDto): void {
    const url: string = licenceRegistration.registrationBusinessPartnerDocumentsDeeplink;
    if (url) {
      window.open(url, '_blank');
    }
  }

  navigateToRenewal(registrationId: string): void {
    this.serviceUrlsService
      .getServiceUrls()
      .pipe(take(1))
      .subscribe((serviceUrls) => {
        this.externalNavigator(
          `${removeTrailingSlashes(serviceUrls.preziusApplicationBaseUrl)}/views/create-application?applicationType=RENEWAL&subjectRegistrationId=${registrationId}`,
        );
      });
  }

  navigateToDeletion(registrationId: string): void {
    this.serviceUrlsService
      .getServiceUrls()
      .pipe(take(1))
      .subscribe((serviceUrls) => {
        this.externalNavigator(
          `${removeTrailingSlashes(serviceUrls.preziusApplicationBaseUrl)}/views/create-application?applicationType=DELETION&subjectRegistrationId=${registrationId}`,
        );
      });
  }

  navigateToDocuments(registrationId: string): void {
    this.serviceUrlsService
      .getServiceUrls()
      .pipe(take(1))
      .subscribe((serviceUrls: ServiceUrlsResponseDto): void => {
        const inputBaseUrl: string = removeTrailingSlashes(serviceUrls.preziusInputServiceBaseUrl);
        window.open(`${inputBaseUrl}/views/registration-inputs?correlationId=${encodeURIComponent(registrationId)}&registrationType=LICENCE`, '_self');
      });
  }

  handleAction(action: RegistrationActionDto, registration: GetLicenceRegistrationResponseDto, typeLabel: string): void {
    if (action.dialog) {
      const dialog = action.dialog;
      const dialogRef = this.dialogService.open(MarkActionDialogComponent, {
        dialogSize: QdDialogSize.Default,
        hideCloseHeaderButton: false,
        title: { i18n: dialog.titleKey },
        data: { infoTextI18n: dialog.textKey, infoTextI18n2: dialog.secondTextKey, confirmLabelI18n: dialog.confirmLabelKey },
      });
      dialogRef.closed.pipe(take(1)).subscribe((confirmed: boolean) => {
        if (confirmed) this.executeAction(action, registration, typeLabel);
      });
    } else {
      this.executeAction(action, registration, typeLabel);
    }
  }

  private executeAction(action: RegistrationActionDto, registration: GetLicenceRegistrationResponseDto, typeLabel: string): void {
    switch (action.kind) {
      case RegistrationActionKindDto.ExportPdf:
        this.exportPDF();
        break;
      case RegistrationActionKindDto.RetrieveDocuments:
        this.openDocumentsDeeplink(registration);
        break;
      case RegistrationActionKindDto.ManageDocuments:
        this.navigateToDocuments(action.targetRegistrationId);
        break;
      case RegistrationActionKindDto.RequestRenewal:
        this.navigateToRenewal(action.targetRegistrationId);
        break;
      case RegistrationActionKindDto.RequestDeletion:
        this.navigateToDeletion(action.targetRegistrationId);
        break;
      case RegistrationActionKindDto.SwitchToLicence:
        this.router.navigate([`views/licence-registrations/${action.targetRegistrationId}`]);
        break;
      case RegistrationActionKindDto.Deactivate:
        this.showDeactivationModal(registration, typeLabel);
        break;
    }
  }

  showDeactivationModal(licenceRegistration: GetLicenceRegistrationResponseDto, typeLabel: string): void {
    const config: QdDialogConfig = {
      dialogSize: QdDialogSize.Default,
      hideCloseHeaderButton: false,
      data: { registrationId: licenceRegistration.id } as DeactivationDialogData,
      title: {
        i18n: this.translate.instant('i18n.detailview.deactivation.title', { type: typeLabel, number: licenceRegistration.businessId }),
      },
    };
    const dialogRef = this.dialogService.open(DeactivationDialogComponent, config);
    dialogRef.closed.pipe(take(1)).subscribe((confirmed: boolean) => {
      if (confirmed) {
        this.store.deleteLicenceRegistration(licenceRegistration.id);
      }
    });
  }
}

export interface HeaderFacetsItems {
  type: string;
  id: string;
  registeredAt: string;
  status: string;
  shabPublication?: { label: string; url: string }[];
}

type markTableColumns = 'id' | 'owner' | 'type';
type historyTableColumns = 'action' | 'details' | 'date';
