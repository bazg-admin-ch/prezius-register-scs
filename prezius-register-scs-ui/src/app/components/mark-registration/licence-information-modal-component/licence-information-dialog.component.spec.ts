import { ComponentFixture, TestBed } from '@angular/core/testing';
import { LicenceInformationDialogComponent } from './licence-information-dialog.component';
import { QdDialogService } from '@quadrel-enterprise-ui/framework';
import { TranslateLoader, TranslateModule, TranslatePipe, TranslateService } from '@ngx-translate/core';
import { DialogRef } from '@angular/cdk/dialog';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { ToTranslatedLicenceTypePipe } from '../../../pipes/to-translated-licence-type.pipe';
import { LicenceType } from '../../../modules/openapi';
import { FakeTranslateLoader } from '../../../test/fake-translate-loader';
import { EMPTY } from 'rxjs';
import { provideMockStore } from '@ngrx/store/testing';
import { StoreModule } from '@ngrx/store';

let dialogRefMock: any;

describe('LicenceInformationDialogComponent', (): void => {
  let fixture: ComponentFixture<LicenceInformationDialogComponent>;
  let component: LicenceInformationDialogComponent;

  beforeEach(async (): Promise<void> => {
    dialogRefMock = {
      close: jest.fn(),
      config: {
        data: {
          id: 'id',
          businessId: 'businessId',
          businessPartnerName: 'BP_TEST_2',
          registrationDate: '2025-12-14',
          licenceType: LicenceType.PurchaseLicence,
        },
      },
      keydownEvents: EMPTY,
      backdropClick: EMPTY,
      closed: EMPTY,
    };
    await TestBed.configureTestingModule({
      imports: [
        LicenceInformationDialogComponent,
        StoreModule.forRoot({}),
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader },
        }),
        ToTranslatedLicenceTypePipe,
      ],
      providers: [
        provideMockStore({}),
        { provide: DialogRef, useValue: dialogRefMock },
        {
          provide: QdDialogService,
          useValue: {
            pageDialogCanClose$: EMPTY,
            clearPageDialogCanClose: jest.fn(),
          },
        },
        TranslateService,
        TranslatePipe,
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();
    fixture = TestBed.createComponent(LicenceInformationDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create component', (): void => {
    expect(component).toBeTruthy();
  });

  it('should call the close function when the user redirects to the licence', (): void => {
    const spy = jest.spyOn(dialogRefMock, 'close');
    component.openLicence();
    expect(spy).toHaveBeenCalled();
  });
});
