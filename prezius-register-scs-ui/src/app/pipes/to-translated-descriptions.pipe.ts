import { Pipe, PipeTransform } from '@angular/core';
import { MarkDescriptorDto, MarkFrameDto } from '../modules/openapi';

@Pipe({
  standalone: true,
  name: 'translatedDescriptions',
})
export class ToTranslatedDescriptionsPipe implements PipeTransform {
  transform(translatedDescriptions: MarkDescriptorDto[] | MarkFrameDto[], currentLang: string): string[] {
    const result: string[] = [];

    if (!translatedDescriptions) {
      return [];
    }

    translatedDescriptions.forEach((item: MarkDescriptorDto | MarkFrameDto): void => {
      switch (currentLang) {
        case 'de':
          result.push(item.translatedDescription?.descriptionDe);
          return;
        case 'it':
          result.push(item.translatedDescription?.descriptionIt);
          return;
        case 'en':
          result.push(item.translatedDescription?.descriptionEn);
          return;
        case 'fr':
          result.push(item.translatedDescription?.descriptionFr);
          return;
      }
    });

    return result;
  }
}
