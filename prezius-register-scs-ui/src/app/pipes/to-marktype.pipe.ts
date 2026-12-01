import { Injectable, Pipe, PipeTransform } from '@angular/core';
import { MarkType } from '../modules/openapi';

@Injectable({ providedIn: 'root' })
@Pipe({
  standalone: true,
  name: 'marktype',
})
export class ToMarktypePipe implements PipeTransform {
  transform(markType: MarkType | undefined): string {
    switch (markType) {
      case MarkType.ResponsibilityMark:
        return 'i18n.detailview.characteristics.markType.responsibilityMark';
      case MarkType.MeltersMark:
        return 'i18n.detailview.characteristics.markType.meltersMark';
      case MarkType.IndividualMeltersMark:
        return 'i18n.detailview.characteristics.markType.individualMeltersMark';
      case MarkType.AssayersMark:
        return 'i18n.detailview.characteristics.markType.assayersMark';
      case MarkType.CollectiveResponsibilityMark:
        return 'i18n.detailview.characteristics.markType.collectiveResponsibilityMark';
      default:
        return '';
    }
  }
}
