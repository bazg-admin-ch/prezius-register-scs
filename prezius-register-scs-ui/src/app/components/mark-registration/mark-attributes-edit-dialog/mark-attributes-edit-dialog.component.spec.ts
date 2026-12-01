import { ComponentFixture, TestBed } from '@angular/core/testing';
import { DialogRef } from '@angular/cdk/dialog';
import { StoreModule } from '@ngrx/store';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { EMPTY, of, throwError } from 'rxjs';
import { MarkAttributesEditDialogComponent, MarkAttributesEditOptions } from './mark-attributes-edit-dialog.component';
import { MarkAttributesService } from '../../../modules/openapi';
import { FakeTranslateLoader } from '../../../test/fake-translate-loader';

describe('MarkAttributesEditDialogComponent', (): void => {
  let component: MarkAttributesEditDialogComponent;
  let fixture: ComponentFixture<MarkAttributesEditDialogComponent>;
  let dialogRef: Partial<jest.Mocked<DialogRef<boolean>>>;
  let markAttributesService: jest.Mocked<MarkAttributesService>;

  beforeEach(async (): Promise<void> => {
    markAttributesService = {
      getMarkFrames: jest.fn().mockReturnValue(of([{ id: 'frame-1', de: 'Rahmen 1', en: 'Frame 1', fr: 'Cadre 1', it: 'Cornice 1' }])),
      getMarkDescriptors: jest.fn().mockReturnValue(of([{ id: 'descriptor-1', de: 'Merkmal 1', en: 'Characteristic 1', fr: 'Caractéristique 1', it: 'Caratteristica 1' }])),
      updateMarkRegistrationAttributes: jest.fn().mockReturnValue(of(void 0)),
    } as unknown as jest.Mocked<MarkAttributesService>;
    dialogRef = {
      close: jest.fn(),
      keydownEvents: EMPTY,
      config: {
        data: {
          registration: {
            id: 'registration-1',
            charactersCombination: 'ABC',
            numbersCombination: '123',
            markFrames: [{ id: 'frame-1' }],
            markDescriptors: [{ id: 'descriptor-1' }],
          },
          onUpdated: jest.fn(),
        },
      } as DialogRef<boolean>['config'],
    };

    await TestBed.configureTestingModule({
      imports: [
        MarkAttributesEditDialogComponent,
        StoreModule.forRoot({}),
        TranslateModule.forRoot({
          loader: { provide: TranslateLoader, useClass: FakeTranslateLoader },
        }),
      ],
      providers: [
        { provide: DialogRef, useValue: dialogRef },
        { provide: MarkAttributesService, useValue: markAttributesService },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    }).compileComponents();
    fixture = TestBed.createComponent(MarkAttributesEditDialogComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('prefills text and selected attribute IDs', (): void => {
    expect(component.form.getRawValue()).toEqual({
      charactersCombination: 'ABC',
      numbersCombination: '123',
      markFrameIds: ['frame-1'],
      markDescriptorIds: ['descriptor-1'],
    });
  });

  it('sends the complete payload including cleared values', (): void => {
    component.form.controls.charactersCombination.setValue('');
    component.form.controls.numbersCombination.setValue('');
    component.form.controls.markFrameIds.setValue([]);
    component.form.controls.markDescriptorIds.setValue([]);

    component.save();

    expect(markAttributesService.updateMarkRegistrationAttributes).toHaveBeenCalledWith('registration-1', {
      charactersCombination: '',
      numbersCombination: '',
      markFrameIds: [],
      markDescriptorIds: [],
    });
    expect(dialogRef.close).toHaveBeenCalledWith(true);
  });

  it('sends entered values and selected IDs to the backend', (): void => {
    component.save();

    expect(markAttributesService.updateMarkRegistrationAttributes).toHaveBeenCalledWith('registration-1', {
      charactersCombination: 'ABC',
      numbersCombination: '123',
      markFrameIds: ['frame-1'],
      markDescriptorIds: ['descriptor-1'],
    });
  });

  it('returns the option label in the current language', (): void => {
    expect(component.getOptionLabel({ id: 'frame-1', de: 'Rahmen 1', en: 'Frame 1', fr: 'Cadre 1', it: 'Cornice 1' })).toBe('Rahmen 1');
  });

  it('builds an instant multi-select filter with the current selection active', (): void => {
    expect(
      component.getFilterConfig('markFrameIds', 'frames', [
        { id: 'frame-1', de: 'Rahmen 1', en: 'Frame 1', fr: 'Cadre 1', it: 'Cornice 1' },
        { id: 'frame-2', de: 'Rahmen 2', en: 'Frame 2', fr: 'Cadre 2', it: 'Cornice 2' },
      ]),
    ).toEqual({
      isInstantFiltering: true,
      connectWithRouter: false,
      categories: [
        {
          category: 'markFrameIds',
          type: 'multiSelect',
          i18n: 'frames',
          filter: true,
          items: [
            { item: 'frame-1', i18n: 'Rahmen 1', active: true },
            { item: 'frame-2', i18n: 'Rahmen 2', active: false },
          ],
        },
      ],
    });
  });

  it('updates the selected IDs from the filter selection', (): void => {
    component.updateSelection('markFrameIds', { uid: 'filter', categories: [{ category: 'markFrameIds', items: ['frame-1', 'frame-2'] }] });

    expect(component.form.controls.markFrameIds.value).toEqual(['frame-1', 'frame-2']);
  });

  it('clears the selected IDs when the filter has no selection', (): void => {
    component.updateSelection('markDescriptorIds', { uid: 'filter', categories: [] });

    expect(component.form.controls.markDescriptorIds.value).toEqual([]);
  });

  it('notifies the caller about a successful update', (): void => {
    component.save();

    expect(dialogRef.config?.data.onUpdated).toHaveBeenCalled();
  });

  it('does not notify the caller when saving fails', (): void => {
    markAttributesService.updateMarkRegistrationAttributes.mockReturnValueOnce(throwError(() => new Error('request failed')));

    component.save();

    expect(dialogRef.config?.data.onUpdated).not.toHaveBeenCalled();
  });

  it('cancels without sending a request', (): void => {
    component.close();

    expect(markAttributesService.updateMarkRegistrationAttributes).not.toHaveBeenCalled();
    expect(dialogRef.close).toHaveBeenCalledWith(false);
  });

  it('keeps the dialog open when saving fails', (): void => {
    markAttributesService.updateMarkRegistrationAttributes.mockReturnValueOnce(throwError(() => new Error('request failed')));

    component.save();

    expect(component.hasSaveError).toBe(true);
    expect(component.isSaving).toBe(false);
    expect(dialogRef.close).not.toHaveBeenCalled();
  });

  it('shows an error when loading options fails', (): void => {
    const consoleErrorSpy: jest.SpyInstance = jest.spyOn(console, 'error').mockImplementation();
    markAttributesService.getMarkFrames.mockReturnValueOnce(throwError(() => new Error('request failed')));

    component.loadOptions();

    expect(component.optionsLoadError).toBe(true);
    expect(component.optionsLoading).toBe(false);
    consoleErrorSpy.mockRestore();
  });

  it('resets the error when loading options is retried', (): void => {
    component.optionsLoadError = true;

    component.loadOptions();

    expect(component.optionsLoadError).toBe(false);
    expect(component.optionsLoading).toBe(false);
    expect(markAttributesService.getMarkFrames).toHaveBeenCalledTimes(2);
  });

  it('builds filter configurations from the loaded options', (done: jest.DoneCallback): void => {
    component.options$.subscribe((options: MarkAttributesEditOptions): void => {
      expect(options.frames.categories[0].items).toEqual([{ item: 'frame-1', i18n: 'Rahmen 1', active: true }]);
      expect(options.descriptors.categories[0].items).toEqual([{ item: 'descriptor-1', i18n: 'Merkmal 1', active: true }]);
      done();
    });
  });
});
