import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DeactivationDialogComponent } from './deactivation-dialog.component';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { DialogRef } from '@angular/cdk/dialog';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { FakeTranslateLoader } from '../../../test/fake-translate-loader';
import { provideMockStore } from '@ngrx/store/testing';
import { EMPTY } from 'rxjs';

describe('DeactivationDialogComponent', (): void => {
  let component: DeactivationDialogComponent;
  let fixture: ComponentFixture<DeactivationDialogComponent>;
  let dialogRef: Partial<jest.Mocked<DialogRef<boolean>>>;

  beforeEach(async (): Promise<void> => {
    dialogRef = {
      close: jest.fn(),
      config: { data: { registrationId: 'test-registration-id' } } as DialogRef<boolean>['config'],
      keydownEvents: EMPTY,
    };

    await TestBed.configureTestingModule({
      imports: [
        DeactivationDialogComponent,
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader },
        }),
      ],
      providers: [provideMockStore({}), { provide: DialogRef, useValue: dialogRef }],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();
    fixture = TestBed.createComponent(DeactivationDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', (): void => {
    expect(component).toBeTruthy();
  });

  it('should set registrationId from dialog data', (): void => {
    expect(component.registrationId).toBe('test-registration-id');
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
