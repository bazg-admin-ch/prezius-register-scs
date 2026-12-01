import { patchState, signalStore, withComputed, withHooks, withMethods, withState } from '@ngrx/signals';
import { Signal, computed, inject } from '@angular/core';
import { QdFilterCategory, QdFilterConfigData, QdFilterType, QdTableConfig } from '@quadrel-enterprise-ui/framework';
import { MarkAndLicenceFilterData, MarkData, RegistrationsTableColumnDefinition } from './registrations.component';
import { MarkAttributesService, LicenceType, MarkType, TranslatedItemDto } from '../../modules/openapi';
import { ToMarktypePipe } from '../../pipes/to-marktype.pipe';
import { ToTranslatedLicenceTypePipe } from '../../pipes/to-translated-licence-type.pipe';
import { Router } from '@angular/router';
import { rxMethod } from '@ngrx/signals/rxjs-interop';
import { forkJoin, pipe, switchMap, tap } from 'rxjs';
import { TranslateService } from '@ngx-translate/core';
import { tapResponse } from '@ngrx/operators';

enum Table {
  BP_REGISTRATIONS = 'bp_registrations',
  ALL_REGISTRATIONS = 'all_registrations',
  MARK_IMAGES = 'mark_images',
}

interface RegistrationsState {
  loading: boolean;
  baseTableConfig: QdTableConfig<RegistrationsTableColumnDefinition>;
  markFrames: TranslatedItemDto[];
  markDescriptors: TranslatedItemDto[];
  currentLang: string;
}

const initialState: RegistrationsState = {
  loading: false,
  baseTableConfig: null,
  markFrames: [],
  markDescriptors: [],
  currentLang: 'de',
};

export const RegistrationsStore = signalStore(
  { providedIn: 'root' },
  withState(initialState),
  withMethods((store) => {
    const router = inject(Router);
    const markAttributesApiService = inject(MarkAttributesService);

    const loadAll = rxMethod<void>(
      pipe(
        tap(() => patchState(store, { loading: true })),
        switchMap(() =>
          forkJoin({
            markFrames: markAttributesApiService.getMarkFrames(),
            markDescriptors: markAttributesApiService.getMarkDescriptors(),
          }).pipe(
            tapResponse({
              next: ({ markFrames, markDescriptors }) => patchState(store, { markFrames, markDescriptors, loading: false }),
              error: (error) => {
                patchState(store, { loading: false });
                console.error(error);
              },
            }),
          ),
        ),
      ),
    );
    const generateTableConfig = () => patchState(store, { baseTableConfig: tableConfig(router) });

    return { loadAll, generateTableConfig };
  }),
  withComputed((store) => {
    const services = {
      toTranslatedMarkType: inject(ToMarktypePipe),
      toTranslatedLicenceType: inject(ToTranslatedLicenceTypePipe),
    };

    return {
      bpRegistrationsConfig: computed(() => ({
        ...store.baseTableConfig(),
        uid: Table.BP_REGISTRATIONS.toString(),
      })),
      bpRegistrationsFilters: computed(() => buildFilterConfig(store, services, Table.BP_REGISTRATIONS)),
      registrationsConfig: computed(() => ({
        ...store.baseTableConfig(),
        uid: Table.ALL_REGISTRATIONS.toString(),
      })),
      registrationsFilters: computed(() => buildFilterConfig(store, services, Table.ALL_REGISTRATIONS)),
      imagesSearchFilters: computed(() => buildFilterConfig(store, services, Table.MARK_IMAGES)),
    };
  }),
  withHooks((store) => {
    const translate = inject(TranslateService);

    return {
      onInit() {
        store.generateTableConfig();
        store.loadAll();
        translate.onLangChange.subscribe((event) => patchState(store, { currentLang: event.lang }));
      },
    };
  }),
);

function tableConfig(router: Router): QdTableConfig<RegistrationsTableColumnDefinition> {
  return {
    columns: [
      { column: 'subType', type: 'text', options: { isTranslated: true } },
      { column: 'businessId', type: 'text' },
      { column: 'businessPartnerName', type: 'text' },
      { column: 'registeredOn', type: 'date', options: { format: 'short', hasTime: false } },
      {
        column: 'status',
        type: 'chip',
        options: {
          isTranslated: true,
          state: {
            ACTIVE: 'positive',
            INACTIVE: 'inactive',
          },
        },
      },
    ],
    pagination: {
      pageSizeDefault: 10,
      hasFirstLastPageNavigation: true,
      pageSizes: [5, 10, 20, 50],
      connectWithRouter: true,
    },
    primaryAction: {
      handler: (data): void => {
        navigateToRegistrationDetailPage(router, {
          id: data.rowData.id,
          type: data.rowData.type,
        } as MarkData);
      },
    },
    i18ns: 'i18n.mainView.table.headers',
    uid: 'registrations.table',
    emptyStateView: {
      action: false,
    },
  };
}

function buildFilterConfig(
  data: { currentLang: Signal<string>; markDescriptors: Signal<TranslatedItemDto[]>; markFrames: Signal<TranslatedItemDto[]> },
  services: { toTranslatedMarkType: ToMarktypePipe; toTranslatedLicenceType: ToTranslatedLicenceTypePipe },
  table: Table,
): QdFilterConfigData {
  const lang: string = data.currentLang();
  const translateItem = (item: TranslatedItemDto) => ({
    item: item.id,
    i18n: item[lang as keyof TranslatedItemDto] ?? item.en,
  });

  return {
    categories: [
      {
        type: 'dateRange',
        category: 'registeredOn',
        i18n: 'i18n.mainView.filter.registeredOn',
        items: [],
      },
      {
        type: 'singleSelect',
        category: 'status',
        i18n: 'i18n.mainView.filter.status',
        items: [
          { item: 'ACTIVE', i18n: 'i18n.mainView.table.headers.status.ACTIVE' },
          { item: 'INACTIVE', i18n: 'i18n.mainView.table.headers.status.INACTIVE' },
        ],
      },
      {
        type: 'freeText',
        category: 'charactersCombination',
        i18n: 'i18n.mainView.filter.characterCombination',
        items: [],
      },
      {
        type: 'freeText',
        category: 'numbersCombination',
        i18n: 'i18n.mainView.filter.numberCombination',
        items: [],
      },
      {
        type: 'multiSelect' as QdFilterType,
        category: 'descriptorId',
        i18n: 'i18n.mainView.filter.descriptor',
        items: data.markDescriptors().map(translateItem),
        filter: true,
      },
      ...(table === Table.MARK_IMAGES
        ? [
            {
              type: 'multiSelect' as QdFilterType,
              category: 'markTypes',
              i18n: 'i18n.mainView.filter.mark-type',
              items: generateFilterDataForMarks(services.toTranslatedMarkType),
            },
          ]
        : [
            {
              type: 'multiSelect' as QdFilterType,
              category: 'markAndLicenceTypes',
              i18n: 'i18n.mainView.filter.type',
              items: generateFilterDataForMarksAndLicences(services),
            },
          ]),
      {
        type: 'multiSelect' as QdFilterType,
        category: 'frameId',
        i18n: 'i18n.mainView.filter.frame',
        items: data.markFrames().map(translateItem),
        filter: true,
      },
      {
        type: 'freeText',
        category: 'registrationNumber',
        i18n: 'i18n.mainView.filter.registrationNumber',
        items: [],
      },
      ...(table !== Table.BP_REGISTRATIONS
        ? [
            {
              type: 'freeText',
              category: 'ownerId',
              i18n: 'i18n.mainView.filter.businessPartnerId',
              items: [],
            } as QdFilterCategory,
          ]
        : []),
    ],
    uid: table.toString(),
    connectWithRouter: true,
  };
}

function generateFilterDataForMarksAndLicences(services: {
  toTranslatedMarkType: ToMarktypePipe;
  toTranslatedLicenceType: ToTranslatedLicenceTypePipe;
}): MarkAndLicenceFilterData[] {
  const translateMarkType: (item: MarkType) => MarkAndLicenceFilterData = (item: MarkType): MarkAndLicenceFilterData => ({
    item: item,
    i18n: services.toTranslatedMarkType.transform(item),
  });

  const translateLicenceType = (item: LicenceType): MarkAndLicenceFilterData => ({
    item: item,
    i18n: services.toTranslatedLicenceType.transform(item),
  });

  return [...Object.values(MarkType).map(translateMarkType), ...Object.values(LicenceType).map(translateLicenceType)];
}

function generateFilterDataForMarks(toTranslatedMarkType: ToMarktypePipe): MarkAndLicenceFilterData[] {
  const translateMarkType: (item: MarkType) => MarkAndLicenceFilterData = (item: MarkType): MarkAndLicenceFilterData => ({
    item: item,
    i18n: toTranslatedMarkType.transform(item),
  });
  return [...Object.values(MarkType).map(translateMarkType)];
}

function navigateToRegistrationDetailPage(router: Router, registration: MarkData): void {
  if (registration.type === 'MARK') {
    router.navigate([`views/mark-registrations/${registration.id}`]);
  }
  if (registration.type === 'LICENCE') {
    router.navigate([`views/licence-registrations/${registration.id}`]);
  }
}
