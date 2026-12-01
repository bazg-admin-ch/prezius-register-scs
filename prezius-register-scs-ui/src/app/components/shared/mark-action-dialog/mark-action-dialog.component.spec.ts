import { ComponentFixture, TestBed } from '@angular/core/testing';
import { MarkActionDialogComponent } from './mark-action-dialog.component';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { DialogRef } from '@angular/cdk/dialog';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { FakeTranslateLoader } from '../../../test/fake-translate-loader';
import { provideMockStore } from '@ngrx/store/testing';
import { EMPTY } from 'rxjs';

describe('MarkActionDialogComponent', (): void => {
  let component: MarkActionDialogComponent;
  let fixture: ComponentFixture<MarkActionDialogComponent>;
  let dialogRef: Partial<jest.Mocked<DialogRef<boolean>>>;

  beforeEach(async (): Promise<void> => {
    dialogRef = {
      close: jest.fn(),
      config: {
        data: {
          infoTextI18n: 'i18n.detailview.renewal.modal.infoText',
          infoTextI18n2: 'i18n.detailview.renewal.modal.infoText2',
          confirmLabelI18n: 'i18n.detailview.renewal.modal.switchToLicence',
        },
      } as DialogRef<boolean>['config'],
      keydownEvents: EMPTY,
    };

    await TestBed.configureTestingModule({
      imports: [
        MarkActionDialogComponent,
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader },
        }),
      ],
      providers: [provideMockStore({}), { provide: DialogRef, useValue: dialogRef }],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();
    fixture = TestBed.createComponent(MarkActionDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', (): void => {
    expect(component).toBeTruthy();
  });

  it('should set data from dialog config', (): void => {
    expect(component.data.infoTextI18n).toBe('i18n.detailview.renewal.modal.infoText');
    expect(component.data.infoTextI18n2).toBe('i18n.detailview.renewal.modal.infoText2');
    expect(component.data.confirmLabelI18n).toBe('i18n.detailview.renewal.modal.switchToLicence');
  });

  it('should close dialog with false on cancel', (): void => {
    component.cancel();
    expect(dialogRef.close).toHaveBeenCalledWith(false);
  });

  it('should close dialog with true on confirm', (): void => {
    component.confirm();
    expect(dialogRef.close).toHaveBeenCalledWith(true);
  });
});
