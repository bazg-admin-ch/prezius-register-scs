import { AsyncPipe } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormControl, FormGroup, ReactiveFormsModule, Validators } from '@angular/forms';
import { DialogRef } from '@angular/cdk/dialog';
import { TranslatePipe, TranslateService } from '@ngx-translate/core';
import {
  QdButtonModule,
  QdColumnDirective,
  QdDialogModule,
  QdFilterConfigData,
  QdFilterItem,
  QdFilterModule,
  QdFilterPostBodyCategory,
  QdFilterPostBodyData,
  QdFormInputConfiguration,
  QdFormModule,
  QdGridModule,
  QdSectionConfig,
  QdSectionModule,
  QdSpinnerModule,
} from '@quadrel-enterprise-ui/framework';
import { EMPTY, Observable, catchError, finalize, forkJoin, map, shareReplay } from 'rxjs';
import {
  GetMarkRegistrationResponseDto,
  MarkAttributesService,
  MarkDescriptorDto,
  MarkFrameDto,
  TranslatedItemDto,
  UpdateMarkRegistrationAttributesRequestDto,
} from '../../../modules/openapi';

export interface MarkAttributesEditDialogData {
  registration: GetMarkRegistrationResponseDto;
  onUpdated: () => void;
}

export interface MarkAttributesEditOptions {
  frames: QdFilterConfigData;
  descriptors: QdFilterConfigData;
}

interface MarkAttributesEditForm {
  charactersCombination: FormControl<string>;
  numbersCombination: FormControl<string>;
  markFrameIds: FormControl<string[]>;
  markDescriptorIds: FormControl<string[]>;
}

@Component({
  selector: 'app-mark-attributes-edit-dialog',
  templateUrl: './mark-attributes-edit-dialog.component.html',
  imports: [
    AsyncPipe,
    ReactiveFormsModule,
    TranslatePipe,
    QdDialogModule,
    QdButtonModule,
    QdFilterModule,
    QdFormModule,
    QdGridModule,
    QdColumnDirective,
    QdSpinnerModule,
    QdSectionModule,
  ],
})
export class MarkAttributesEditDialogComponent {
  private readonly dialogRef: DialogRef<boolean> = inject<DialogRef<boolean>>(DialogRef);
  private readonly markAttributesService: MarkAttributesService = inject(MarkAttributesService);
  private readonly translateService: TranslateService = inject(TranslateService);

  readonly data: MarkAttributesEditDialogData = this.dialogRef.config.data;
  options$!: Observable<MarkAttributesEditOptions>;
  readonly form: FormGroup<MarkAttributesEditForm> = new FormGroup<MarkAttributesEditForm>({
    charactersCombination: new FormControl<string>(this.data.registration.charactersCombination ?? '', {
      nonNullable: true,
      validators: Validators.maxLength(255),
    }),
    numbersCombination: new FormControl<string>(this.data.registration.numbersCombination ?? '', {
      nonNullable: true,
      validators: Validators.maxLength(255),
    }),
    markFrameIds: new FormControl<string[]>(this.getIds(this.data.registration.markFrames), { nonNullable: true }),
    markDescriptorIds: new FormControl<string[]>(this.getIds(this.data.registration.markDescriptors), { nonNullable: true }),
  });

  isSaving: boolean = false;
  hasSaveError: boolean = false;
  optionsLoading: boolean = true;
  optionsLoadError: boolean = false;

  readonly imageSectionConfig: QdSectionConfig = {
    title: { i18n: 'i18n.detailview.sections.image.title' },
  };

  readonly charactersInputConfig: QdFormInputConfiguration = {
    label: { i18n: 'i18n.detailview.characteristics.title.characters' },
  };

  readonly numbersInputConfig: QdFormInputConfiguration = {
    label: { i18n: 'i18n.detailview.characteristics.title.numbers' },
  };

  constructor() {
    this.loadOptions();
  }

  loadOptions(): void {
    this.optionsLoading = true;
    this.optionsLoadError = false;
    this.options$ = forkJoin({
      frames: this.markAttributesService.getMarkFrames(),
      descriptors: this.markAttributesService.getMarkDescriptors(),
    }).pipe(
      map(
        ({ frames, descriptors }: { frames: TranslatedItemDto[]; descriptors: TranslatedItemDto[] }): MarkAttributesEditOptions => ({
          frames: this.getFilterConfig('markFrameIds', 'i18n.detailview.characteristics.title.frames', frames),
          descriptors: this.getFilterConfig('markDescriptorIds', 'i18n.detailview.characteristics.title.characteristics', descriptors),
        }),
      ),
      catchError((error: unknown): Observable<never> => {
        console.error(error);
        this.optionsLoadError = true;
        return EMPTY;
      }),
      finalize((): void => {
        this.optionsLoading = false;
      }),
      shareReplay(1),
    );
    this.options$.subscribe();
  }

  getOptionLabel(option: TranslatedItemDto): string {
    const language: string = this.translateService.currentLang || this.translateService.defaultLang || 'de';
    return option[language as keyof TranslatedItemDto] as string;
  }

  getFilterConfig(category: keyof Pick<MarkAttributesEditForm, 'markFrameIds' | 'markDescriptorIds'>, label: string, options: TranslatedItemDto[]): QdFilterConfigData {
    const selectedIds: string[] = this.form.controls[category].value;
    return {
      isInstantFiltering: true,
      connectWithRouter: false,
      categories: [
        {
          category,
          type: 'multiSelect',
          i18n: label,
          filter: true,
          items: options.map(
            (option: TranslatedItemDto): QdFilterItem => ({
              item: option.id,
              i18n: this.getOptionLabel(option),
              active: selectedIds.includes(option.id),
            }),
          ),
        },
      ],
    };
  }

  updateSelection(category: keyof Pick<MarkAttributesEditForm, 'markFrameIds' | 'markDescriptorIds'>, selection: QdFilterPostBodyData): void {
    const selectedCategory: QdFilterPostBodyCategory | undefined = selection.categories.find(
      (postBodyCategory: QdFilterPostBodyCategory): boolean => postBodyCategory.category === category,
    );
    this.form.controls[category].setValue(selectedCategory?.items ?? []);
  }

  save(): void {
    if (this.form.invalid || this.isSaving) {
      this.form.markAllAsTouched();
      return;
    }

    const formValue: ReturnType<FormGroup<MarkAttributesEditForm>['getRawValue']> = this.form.getRawValue();
    const request: UpdateMarkRegistrationAttributesRequestDto = {
      charactersCombination: formValue.charactersCombination,
      numbersCombination: formValue.numbersCombination,
      markFrameIds: formValue.markFrameIds,
      markDescriptorIds: formValue.markDescriptorIds,
    };

    this.isSaving = true;
    this.hasSaveError = false;
    this.markAttributesService.updateMarkRegistrationAttributes(this.data.registration.id, request).subscribe({
      next: (): void => {
        this.data.onUpdated();
        this.dialogRef.close(true);
      },
      error: (): void => {
        this.isSaving = false;
        this.hasSaveError = true;
      },
    });
  }

  close(): void {
    this.dialogRef.close(false);
  }

  private getIds(items: Array<MarkFrameDto | MarkDescriptorDto> | undefined): string[] {
    return items?.flatMap((item: MarkFrameDto | MarkDescriptorDto): string[] => (item.id ? [item.id] : [])) ?? [];
  }
}
