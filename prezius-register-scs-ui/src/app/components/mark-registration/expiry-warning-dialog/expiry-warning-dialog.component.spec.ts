import { ComponentFixture, TestBed } from '@angular/core/testing';
import { ExpiryWarningDialogComponent } from './expiry-warning-dialog.component';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { DialogRef } from '@angular/cdk/dialog';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { FakeTranslateLoader } from '../../../test/fake-translate-loader';
import { provideMockStore } from '@ngrx/store/testing';
import { EMPTY } from 'rxjs';

describe('ExpiryWarningDialogComponent', (): void => {
  let component: ExpiryWarningDialogComponent;
  let fixture: ComponentFixture<ExpiryWarningDialogComponent>;
  let dialogRef: Partial<jest.Mocked<DialogRef<boolean>>>;

  beforeEach(async (): Promise<void> => {
    dialogRef = {
      close: jest.fn(),
      config: { data: { daysUntilExpiry: 42 } } as DialogRef<boolean>['config'],
      keydownEvents: EMPTY,
    };

    await TestBed.configureTestingModule({
      imports: [
        ExpiryWarningDialogComponent,
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader },
        }),
      ],
      providers: [
        provideMockStore({}),
        {
          provide: DialogRef,
          useValue: dialogRef,
        },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();
    fixture = TestBed.createComponent(ExpiryWarningDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', (): void => {
    expect(component).toBeTruthy();
  });

  it('should set daysUntilExpiry from dialog data', (): void => {
    expect(component.daysUntilExpiry).toBe(42);
  });

  it('should close dialog with true on confirm', (): void => {
    component.confirm();
    expect(dialogRef.close).toHaveBeenCalledWith(true);
  });

  it('should close dialog with false on cancel', (): void => {
    component.cancel();
    expect(dialogRef.close).toHaveBeenCalledWith(false);
  });
});
