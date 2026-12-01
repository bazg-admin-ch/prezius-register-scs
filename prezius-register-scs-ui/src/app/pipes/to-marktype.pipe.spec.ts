import { MarkType } from '../modules/openapi';
import { ToMarktypePipe } from './to-marktype.pipe';

describe('ToMarkTypePipe', (): void => {
  const pipe: ToMarktypePipe = new ToMarktypePipe();

  test.each([
    [MarkType.AssayersMark, 'i18n.detailview.characteristics.markType.assayersMark'],
    [MarkType.MeltersMark, 'i18n.detailview.characteristics.markType.meltersMark'],
    [MarkType.ResponsibilityMark, 'i18n.detailview.characteristics.markType.responsibilityMark'],
    [MarkType.CollectiveResponsibilityMark, 'i18n.detailview.characteristics.markType.collectiveResponsibilityMark'],
    [MarkType.IndividualMeltersMark, 'i18n.detailview.characteristics.markType.individualMeltersMark'],
    [undefined, ''],
  ])('%s should be mapped to %s', (input: MarkType | undefined, expected: string): void => {
    expect(pipe.transform(input)).toBe(expected);
  });
});
