import { Component, inject, OnDestroy, OnInit } from '@angular/core';
import { BehaviorSubject, combineLatest, Observable, Subject } from 'rxjs';
import {
  QdPageConfig,
  QdPageInfoBannerConfig,
  QdPageTabConfig,
  QdSectionConfig,
  QdSectionModule,
  QdTextSectionModule,
  QdPageModule,
  QdPageTabsConfig,
  QdPageTabsComponent,
  QdPageTabComponent,
  QdFilterModule,
  QdSpinnerModule,
  QdGridModule,
  QdColumnDirective,
  QdIconModule,
  QdPageInfoBannerState,
} from '@quadrel-enterprise-ui/framework';
import { TranslateService, TranslatePipe } from '@ngx-translate/core';
import { GetMarkImageGalleryResponseDto, RegistrationImageService, MarkImageDto } from '../../modules/openapi';
import { Router } from '@angular/router';
import { ToMarktypePipe } from '../../pipes/to-marktype.pipe';
import { ToTranslatedLicenceTypePipe } from '../../pipes/to-translated-licence-type.pipe';
import { filter, map } from 'rxjs/operators';
import { RegistrationsStore } from './registrations-store';
import { QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { Store } from '@ngrx/store';
import { FF_DFEA_4162 } from '../../store/selectors/feature-flags.selector';
import { NgTemplateOutlet, AsyncPipe } from '@angular/common';
import { BpRegistrationsTableComponent } from './tables/bp-registrations-table/bp-registrations-table.component';
import { RegistrationsTableComponent } from './tables/registrations-table/registrations-table.component';

export type RegistrationsTableColumnDefinition = 'id' | 'type' | 'subType' | 'businessId' | 'businessPartnerName' | 'registeredOn' | 'status';
interface Image extends MarkImageDto {
  failed: boolean;
}

@Component({
  selector: 'app-registrations',
  styleUrl: './registrations.component.scss',
  templateUrl: './registrations.component.html',
  providers: [ToMarktypePipe, ToTranslatedLicenceTypePipe],
  imports: [
    QdSectionModule,
    QdTextSectionModule,
    QdPageModule,
    QdPageTabsComponent,
    QdPageTabComponent,
    NgTemplateOutlet,
    BpRegistrationsTableComponent,
    RegistrationsTableComponent,
    QdFilterModule,
    QdSpinnerModule,
    QdGridModule,
    QdColumnDirective,
    QdIconModule,
    AsyncPipe,
    TranslatePipe,
  ],
})
export class RegistrationsComponent implements OnInit, OnDestroy {
  private readonly store = inject(Store);
  readonly registrationsStore = inject(RegistrationsStore);
  readonly authorizationService = inject(QdAuthorizationService);
  readonly translate = inject(TranslateService);
  private readonly router = inject(Router);
  private readonly getMarkRegistrationsUIAPIService = inject(RegistrationImageService);
  private readonly destroyed$ = new Subject();

  markRegistrationImages$: BehaviorSubject<Image[]> = new BehaviorSubject(null);
  totalHits$: BehaviorSubject<number> = new BehaviorSubject(0);
  bannerConfig$: Observable<QdPageInfoBannerConfig> = this.totalHits$.pipe(
    map((totalHits: number) => {
      return {
        state: 'info' as QdPageInfoBannerState,
        title: {
          i18n: 'i18n.mainView.tabs.mark-images.banner.title',
        },
        i18n: totalHits > 250 ? 'i18n.mainView.tabs.mark-images.banner.message.to-many-hits' : 'i18n.mainView.tabs.mark-images.banner.message.no-hits',
      };
    }),
  );
  showBpRegistrationsTab$: Observable<boolean> = combineLatest([
    this.store.select(FF_DFEA_4162),
    this.authorizationService.getPartnersMatchingRole({ resource: 'registration', operation: 'read' }),
  ]).pipe(map(([enabled, partners]) => partners.length > 0 && enabled));

  pageConfig: QdPageConfig = {
    title: { i18n: 'i18n.mainView.title' },
    pageType: 'overview',
  };
  readonly pageTabsConfig: QdPageTabsConfig = {
    connectWithRouter: true,
  };
  infoSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.mainView.infoSection.header',
    },
  };
  imagesSearchSectionConfig: QdSectionConfig = {
    title: {
      i18n: 'i18n.mainView.imagesSearchSection.header',
    },
  };
  bpRegistrationsTabConfig: QdPageTabConfig = {
    name: 'bp-registrations',
    label: {
      i18n: 'i18n.mainView.tabs.bp-registrations.title',
    },
  };
  registrationsTabConfig: QdPageTabConfig = {
    name: 'registrations',
    label: {
      i18n: 'i18n.mainView.tabs.registrations.title',
    },
  };
  markImagesSearchTabConfig: QdPageTabConfig = {
    name: 'mark-images',
    label: {
      i18n: 'i18n.mainView.tabs.mark-images.title',
    },
  };

  ngOnInit(): void {
    this.getMarkRegistrationsUIAPIService
      .searchMarkRegistrationImages(null, 250)
      .pipe(filter((value: GetMarkImageGalleryResponseDto): boolean => value !== null))
      .subscribe((markRegistrationImages): void => {
        this.markRegistrationImages$.next(this.toImages(markRegistrationImages.items));
        this.totalHits$.next(markRegistrationImages.totalHits);
      });
  }

  getEmkLink(): string {
    return `https://www.bazg.admin.ch/bazg/${this.translate.getCurrentLang()}/home/themen/edelmetallkontrolle.html`;
  }

  filter($event): void {
    const filter: string = JSON.stringify($event);
    const limit: number = 250;
    this.getMarkRegistrationsUIAPIService.searchMarkRegistrationImages(filter, limit).subscribe((value: GetMarkImageGalleryResponseDto) => {
      this.markRegistrationImages$.next(this.toImages(value.items));
      this.totalHits$.next(value.totalHits);
    });
  }

  onImageClick(id: string) {
    this.router.navigate([`views/mark-registrations/${id}`]);
  }

  ngOnDestroy() {
    this.destroyed$.next('');
  }

  private toImages(items: MarkImageDto[]): Image[] {
    return items.map(
      (item: MarkImageDto): Image => ({
        ...item,
        failed: false,
      }),
    );
  }
}

export interface MarkData {
  type: string;
  id: string;
}

export interface MarkAndLicenceFilterData {
  item: string;
  i18n: string;
}
