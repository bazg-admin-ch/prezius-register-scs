import { Component, inject, OnInit } from '@angular/core';
import {
  QD_PAGE_OBJECT_RESOLVER_TOKEN,
  QdButtonModule,
  QdColumnDirective,
  QdContactCardModule,
  QdContactData,
  QdDialogConfig,
  QdDialogService,
  QdDialogSize,
  QdFormInputConfiguration,
  QdFormModule,
  QdGridModule,
  QdMenuButtonActionConfig,
  QdPageConfigCustom,
  QdPageHeaderFacetConfig,
  QdPageModule,
  QdSectionConfig,
  QdSectionModule,
  QdTableConfig,
  QdTableData,
  QdTableDataRow,
  QdTableModule,
} from '@quadrel-enterprise-ui/framework';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import { GetMarkRegistrationResponseDto, MarkType, RegistrationActionDto, RegistrationActionKindDto, ServiceUrlsResponseDto } from '../../modules/openapi';
import { MarkRegistrationComponentStore, ViewModel } from './mark-registration.component.store';
import { filter, map, Observable, take } from 'rxjs';
import { ToChangetypePipe } from '../../pipes/to-changetype.pipe';
import { ActivatedRoute, Router } from '@angular/router';
import { MarkRegistrationHeaderDataResolverService } from './mark-registration-header-data-resolver.service';
import { ToMarktypePipe } from '../../pipes/to-marktype.pipe';
import { ToTranslatedStatusPipe } from '../../pipes/to-translated-status.pipe';
import { ToTranslatedLicenceTypePipe } from '../../pipes/to-translated-licence-type.pipe';
import { LicenceInformationDialogComponent } from './licence-information-modal-component/licence-information-dialog.component';
import { ExpiryWarningDialogComponent } from './expiry-warning-dialog/expiry-warning-dialog.component';
import { DeactivationDialogComponent, DeactivationDialogData } from '../shared/deactivation-dialog/deactivation-dialog.component';
import { MarkActionDialogComponent, MarkActionDialogData } from '../shared/mark-action-dialog/mark-action-dialog.component';
import { ToTranslatedDescriptionsPipe } from '../../pipes/to-translated-descriptions.pipe';
import { AsyncPipe, DatePipe } from '@angular/common';
import { ServiceUrlsService } from '../../services/service-urls.service';
import { removeTrailingSlashes } from '../../services/url-utils';
import { EXTERNAL_NAVIGATOR } from '../../services/external-navigator';
import { Store } from '@ngrx/store';
import { FF_PREZIUS_3_0 } from '../../store/selectors/feature-flags.selector';
import { loadFeatureFlags } from '../../store/actions/feature-flag.action';
import { MarkAttributesEditDialogComponent, MarkAttributesEditDialogData } from './mark-attributes-edit-dialog/mark-attributes-edit-dialog.component';

@Component({
  selector: 'app-registration',
  templateUrl: './mark-registration.component.html',
  providers: [
    MarkRegistrationComponentStore,
    ToChangetypePipe,
    ToMarktypePipe,
    ToTranslatedStatusPipe,
    ToTranslatedLicenceTypePipe,
    ToTranslatedDescriptionsPipe,
    DatePipe,
    {
      provide: QD_PAGE_OBJECT_RESOLVER_TOKEN,
      useClass: MarkRegistrationHeaderDataResolverService,
    },
  ],
  imports: [QdPageModule, QdSectionModule, QdContactCardModule, QdButtonModule, QdGridModule, QdFormModule, QdColumnDirective, QdTableModule, AsyncPipe, TranslatePipe],
})
export class MarkRegistrationComponent implements OnInit {
  readonly translate = inject(TranslateService);
  private readonly store = inject(MarkRegistrationComponentStore);
  private readonly globalStore = inject(Store);
  private readonly dialogService = inject(QdDialogService);
  private readonly serviceUrlsService = inject(ServiceUrlsService);
  private readonly externalNavigator = inject(EXTERNAL_NAVIGATOR);
  private readonly changeTypePipe = inject(ToChangetypePipe);
  private readonly licenceTypePipe = inject(ToTranslatedLicenceTypePipe);
  private readonly markTypePipe = inject(ToMarktypePipe);
  private readonly translatedDescriptionsPipe = inject(ToTranslatedDescriptionsPipe);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  readonly viewModel$: Observable<ViewModel> = this.store.viewModel$;
  readonly isPrezius3_0Active$: Observable<boolean> = this.globalStore.select(FF_PREZIUS_3_0);

  // Sections Configs
  ownerSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.owner.title',
    },
  };

  ownerSectionConfigCertificates: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.owner.title.certificates',
    },
  };

  participantSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.participants.title',
    },
  };

  imageSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.image.title',
    },
  };

  licenceSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.licence.title',
    },
  };

  characteristicsSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.characteristics.title',
    },
  };

  historySectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.detailview.sections.history.title',
    },
  };

  // Input Configs
  charactersCombinationInputConfig: QdFormInputConfiguration = {
    label: {
      i18n: 'i18n.detailview.characteristics.title.characters',
    },
    viewonly: true,
  };

  numbersCombinationInputConfig: QdFormInputConfiguration = {
    label: {
      i18n: 'i18n.detailview.characteristics.title.numbers',
    },
    viewonly: true,
  };

  characteristicsInputConfig: QdFormInputConfiguration = {
    label: {
      i18n: 'i18n.detailview.characteristics.title.characteristics',
    },
    viewonly: true,
  };

  frameInputConfig: QdFormInputConfiguration = {
    label: {
      i18n: 'i18n.detailview.characteristics.title.frames',
    },
    viewonly: true,
  };

  // Page Config with Facets
  pageConfig: QdPageConfigCustom<HeaderFacetsItems> = {
    title: {
      i18n: 'PageType: Overview',
    },
    pageType: 'custom',
    pageTypeConfig: {
      customActions: [],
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
            Inaktiv: 'inactive',
            Inactif: 'inactive',
            Inactive: 'inactive',
            Inattivo: 'inactive',
          },
        },
      },
      {
        name: 'id',
        label: {
          i18n: 'i18n.detailview.header.mark',
        },
        options: {
          type: 'value',
        },
      },
      {
        name: 'registeredAt',
        label: {
          i18n: 'i18n.detailview.header.registratedAt',
        },
        options: {
          type: 'value',
        },
      },
    ],
  };

  private readonly shabPublicationFacet: QdPageHeaderFacetConfig<HeaderFacetsItems> = {
    name: 'shabPublication',
    label: { i18n: 'i18n.detailview.header.shabPublication' },
    options: { type: 'references' },
  };

  historyTableConfig: QdTableConfig<historyTableColumns> = {
    whichColumnFillsWidth: 'harmonized',
    columns: [
      { column: 'action', type: 'text' },
      { column: 'details', type: 'text' },
      { column: 'date', type: 'date', options: { format: 'short', hasTime: false } },
    ],
    i18ns: 'i18n.detailview.historytable.headers',
    emptyStateView: {
      disabled: false,
    },
  };

  pageConfig$!: Observable<QdPageConfigCustom<HeaderFacetsItems>>;

  ngOnInit(): void {
    this.globalStore.dispatch(loadFeatureFlags());

    this.pageConfig$ = this.store.viewModel$.pipe(map((vm: ViewModel) => this.resolveQdPageConfig(vm)));

    const registrationId: string = this.route.snapshot.paramMap.get('registrationId')!;
    this.store.getMarkRegistrationDetails({ markRegistrationId: registrationId });
    this.store.regenerateRegistrationPdfDocument(registrationId);

    this.store.markRegistrationDetails$
      .pipe(
        filter((registration) => !!registration.id),
        take(1),
      )
      .subscribe((registration) => {
        const warning = registration.actions?.find((action) => action.expiryWarningDays != null);
        if (warning) {
          this.showExpiryWarningModal(warning.expiryWarningDays, warning.targetRegistrationId);
        }
      });
  }

  exportPDF: () => void = (): void => {
    this.store.markRegistrationDetails$.pipe(take(1)).subscribe((registration: GetMarkRegistrationResponseDto) => {
      const { deepLinkDe, deepLinkFr, deepLinkIt, deepLinkEn } = registration.pdfDeepLink;
      const map: Record<string, string> = { de: deepLinkDe, fr: deepLinkFr, it: deepLinkIt, en: deepLinkEn };
      const url = map[this.translate.currentLang] ?? deepLinkEn;
      window.open(url, '_blank');
    });
  };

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
        window.open(`${inputBaseUrl}/views/registration-inputs?correlationId=${encodeURIComponent(registrationId)}&registrationType=MARK`, '_self');
      });
  }

  showExpiryWarningModal(daysUntilExpiry: number, registrationId: string): void {
    const config: QdDialogConfig = {
      dialogSize: QdDialogSize.Small,
      hideCloseHeaderButton: false,
      data: { daysUntilExpiry },
      title: {
        i18n: 'i18n.detailview.expiryWarning.title',
      },
    };
    const dialogRef = this.dialogService.open(ExpiryWarningDialogComponent, config);
    dialogRef.closed.pipe(take(1)).subscribe((result: boolean) => {
      if (result) {
        this.navigateToRenewal(registrationId);
      }
    });
  }

  showDeactivationModal(vm: ViewModel): void {
    const typeLabel: string = vm.translations[this.markTypePipe.transform(vm.data.markType)];
    const config: QdDialogConfig = {
      dialogSize: QdDialogSize.Default,
      hideCloseHeaderButton: false,
      data: { registrationId: vm.data.id } as DeactivationDialogData,
      title: {
        i18n: this.translate.instant('i18n.detailview.deactivation.title', { type: typeLabel, number: vm.data.businessId }),
      },
    };
    const dialogRef = this.dialogService.open(DeactivationDialogComponent, config);
    dialogRef.closed.pipe(take(1)).subscribe((confirmed: boolean) => {
      if (confirmed) {
        this.store.deleteMarkRegistration({ markRegistrationId: vm.data.id });
      }
    });
  }

  handleAction(action: RegistrationActionDto, vm: ViewModel): void {
    if (action.dialog) {
      this.openMarkActionDialog(
        action.dialog.titleKey,
        {
          infoTextI18n: action.dialog.textKey,
          infoTextI18n2: action.dialog.secondTextKey,
          confirmLabelI18n: action.dialog.confirmLabelKey,
        },
        () => this.executeAction(action, vm),
      );
    } else {
      this.executeAction(action, vm);
    }
  }

  private executeAction(action: RegistrationActionDto, vm: ViewModel): void {
    switch (action.kind) {
      case RegistrationActionKindDto.ExportPdf:
        this.exportPDF();
        break;
      case RegistrationActionKindDto.RetrieveDocuments:
        this.openDocumentsDeeplink(vm);
        break;
      case RegistrationActionKindDto.ManageDocuments:
        this.navigateToDocuments(action.targetRegistrationId);
        break;
      case RegistrationActionKindDto.EditMarkAttributes:
        this.editMarkAttributes(vm);
        break;
      case RegistrationActionKindDto.RequestRenewal:
        this.navigateToRenewal(action.targetRegistrationId);
        break;
      case RegistrationActionKindDto.RequestDeletion:
        this.navigateToDeletion(action.targetRegistrationId);
        break;
      case RegistrationActionKindDto.SwitchToLicence:
        this.navigateToRegistration(action.targetRegistrationId);
        break;
      case RegistrationActionKindDto.Deactivate:
        this.showDeactivationModal(vm);
        break;
    }
  }

  private openMarkActionDialog(titleI18n: string, data: MarkActionDialogData, onConfirm: () => void): void {
    const config: QdDialogConfig = {
      dialogSize: QdDialogSize.Default,
      hideCloseHeaderButton: false,
      data,
      title: {
        i18n: titleI18n,
      },
    };
    const dialogRef = this.dialogService.open(MarkActionDialogComponent, config);
    dialogRef.closed.pipe(take(1)).subscribe((confirmed: boolean) => {
      if (confirmed) {
        onConfirm();
      }
    });
  }

  navigateToRegistration(registrationId: string): void {
    this.router.navigate([`views/licence-registrations/${registrationId}`]);
  }

  editMarkAttributes(vm: ViewModel): void {
    const config: QdDialogConfig = {
      dialogSize: QdDialogSize.Default,
      hideCloseHeaderButton: true,
      data: {
        registration: vm.data,
        onUpdated: (): void => {
          this.store.getMarkRegistrationDetails({ markRegistrationId: vm.data.id });
        },
      } satisfies MarkAttributesEditDialogData,
      title: {
        i18n: 'i18n.detailview.editAttributes.title',
      },
    };
    this.dialogService.open(MarkAttributesEditDialogComponent, config);
  }

  resolveHistoryTableData(vm: ViewModel): QdTableData<historyTableColumns> {
    let entries: QdTableData<historyTableColumns> = [] as QdTableData<historyTableColumns>;
    vm.data.changeLogs?.forEach((changeLog): void => {
      entries.push({
        action: vm.translations[this.changeTypePipe.transform(changeLog.changeType)],
        details: changeLog.oldBusinessPartnerName || '',
        date: changeLog.changedOn || '',
      });
    });
    return entries.sort((a: QdTableDataRow<historyTableColumns>, b: QdTableDataRow<historyTableColumns>): number => (a.date >= b.date ? -1 : 1));
  }

  resolveLicenceTableData(vm: ViewModel): QdTableData<licenceTableColumns> {
    if (!vm.data.licenceRegistration) {
      return [];
    }

    return [
      {
        id: vm.data.licenceRegistration?.businessId,
        owner: vm.data.licenceRegistration?.businessPartnerName,
        type: vm.translations[this.licenceTypePipe.transform(vm.data.licenceRegistration?.licenceType)],
      },
    ] as QdTableData<licenceTableColumns>;
  }

  resolveCharacteristicData(vm: ViewModel): string {
    const currentLang: string = this.translate.currentLang || this.translate.defaultLang;
    return this.translatedDescriptionsPipe.transform(vm.data.markDescriptors, currentLang).join(', ');
  }

  resolveFrameData(vm: ViewModel): string {
    const currentLang: string = this.translate.currentLang || this.translate.defaultLang;
    return this.translatedDescriptionsPipe.transform(vm.data.markFrames, currentLang).join(', ')!;
  }

  resolveContactCardData(vm: ViewModel): QdContactData {
    return {
      contactFunction: {
        i18n: 'i18n.contact.function.owner',
      },

      companyName: vm.data.businessPartnerName,

      address: {
        street: vm.data.businessPartnerStreet,
        countryCode: vm.data.businessPartnerCountry,
        postalCode: vm.data.businessPartnerZipCode,
        city: vm.data.businessPartnerCity,
      },
    } as QdContactData;
  }

  resolveLicenceTableConfig(vm: ViewModel): QdTableConfig<licenceTableColumns> {
    return {
      whichColumnFillsWidth: 'harmonized',
      columns: [
        { column: 'id', type: 'text' },
        { column: 'owner', type: 'text' },
        { column: 'type', type: 'text' },
      ],
      i18ns: 'i18n.detailview.licencetable.headers',
      primaryAction: {
        handler: (): void => {
          const config: QdDialogConfig = {
            dialogSize: QdDialogSize.Small,
            hideCloseHeaderButton: false,
            data: vm.data.licenceRegistration,
            title: {
              i18n: this.translate.instant('i18n.detailview.dialog.licence', { id: vm.data.licenceRegistration?.businessId }),
            },
          };
          this.dialogService.open(LicenceInformationDialogComponent, config);
        },
      },
      emptyStateView: {
        disabled: false,
      },
    };
  }

  resolveQdPageConfig(vm: ViewModel): QdPageConfigCustom<HeaderFacetsItems> {
    const customActions: QdMenuButtonActionConfig[] = (vm.data.actions ?? []).map((action) => ({
      label: { i18n: action.labelKey },
      handler: (): void => this.handleAction(action, vm),
    }));

    return {
      ...this.pageConfig,
      headerFacets: vm.data.shabPublicationDeeplink ? [...this.pageConfig.headerFacets, this.shabPublicationFacet] : this.pageConfig.headerFacets,
      pageTypeConfig: {
        customActions,
      },
      title: {
        i18n: `${vm.translations[this.markTypePipe.transform(vm.data.markType)]} ${vm.data.businessPartnerName}`,
      },
    };
  }

  openParticipantLink(): void {
    window.open('https://www.bazg.admin.ch/bazg/de/home/themen/edelmetallkontrolle/verantwortlichkeitsmarke/kollektiv-verantwortlichkeitsmarke.html', '_blank', 'noopener');
  }

  openDocumentsDeeplink(vm: ViewModel): void {
    const url: string = vm.data.registrationBusinessPartnerDocumentsDeeplink;
    if (url) {
      window.open(url, '_blank');
    }
  }

  protected readonly MarkType = MarkType;
}

type licenceTableColumns = 'id' | 'owner' | 'type';
type historyTableColumns = 'action' | 'details' | 'date';

export interface HeaderFacetsItems {
  type: string;
  id: string;
  registeredAt: string;
  status: string;
  shabPublication?: { label: string; url: string }[];
}
