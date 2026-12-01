import { ComponentFixture, TestBed } from '@angular/core/testing';

import { MarkInformationDialogComponent } from './mark-information-dialog.component';
import { QdDialogService } from '@quadrel-enterprise-ui/framework';
import { ToTranslatedLicenceTypePipe } from '../../../pipes/to-translated-licence-type.pipe';
import { TranslateLoader, TranslateModule, TranslatePipe, TranslateService } from '@ngx-translate/core';
import { DialogRef } from '@angular/cdk/dialog';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { MarkType } from '../../../modules/openapi';
import { ToMarktypePipe } from '../../../pipes/to-marktype.pipe';
import { Router } from '@angular/router';
import { By } from '@angular/platform-browser';
import { mockRouter } from '../../../test/service-mocks';
import { FakeTranslateLoader } from '../../../test/fake-translate-loader';
import { EMPTY } from 'rxjs';
import { provideMockStore } from '@ngrx/store/testing';
import { StoreModule } from '@ngrx/store';

const fakeDialogRefFunctions: Partial<DialogRef<any>> = {
  close(_?: any): void {},
  config: {
    data: {
      id: 'markId',
      businessId: 'MARK-452069',
      businessPartnerName: 'Hermes Jeskinn',
      registrationDate: '2025-12-14',
      markType: MarkType.MeltersMark,
    },
  },
  keydownEvents: EMPTY,
  backdropClick: EMPTY,
  closed: EMPTY,
};

describe('MarkInformationDialogComponent', () => {
  let component: MarkInformationDialogComponent;
  let fixture: ComponentFixture<MarkInformationDialogComponent>;

  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [
        MarkInformationDialogComponent,
        StoreModule.forRoot({}),
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader },
        }),
        ToTranslatedLicenceTypePipe,
        ToMarktypePipe,
      ],
      providers: [
        provideMockStore({}),
        { provide: DialogRef, useValue: fakeDialogRefFunctions },
        {
          provide: QdDialogService,
          useValue: {
            pageDialogCanClose$: EMPTY,
            clearPageDialogCanClose: jest.fn(),
          },
        },
        TranslateService,
        TranslatePipe,
        {
          provide: Router,
          useValue: mockRouter,
        },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();

    fixture = TestBed.createComponent(MarkInformationDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('close button', () => {
    it('should close dialog', () => {
      const closeSpy = jest.spyOn(fakeDialogRefFunctions, 'close');
      const button = fixture.debugElement.query(By.css('button[data-test-id=e2e-mark-registration-dialog-close-button]')).nativeElement;
      button.click();
      expect(closeSpy).toHaveBeenCalled();
    });
  });

  describe('go to mark details button', () => {
    it('should should close dialog', () => {
      const closeSpy = jest.spyOn(fakeDialogRefFunctions, 'close');

      const button = fixture.debugElement.query(By.css('button[data-test-id=e2e-mark-registration-dialog-go-to-mark-details-button]')).nativeElement;
      button.click();

      expect(closeSpy).toHaveBeenCalled();
    });

    it('should navigate to mark details', () => {
      const button = fixture.debugElement.query(By.css('button[data-test-id=e2e-mark-registration-dialog-go-to-mark-details-button]')).nativeElement;
      button.click();
      expect(mockRouter.navigate).toHaveBeenCalledWith(['views/mark-registrations/markId']);
    });
  });
});
