import { MarkDescriptorDto, MarkFrameDto } from '../modules/openapi';
import { ToTranslatedDescriptionsPipe } from './to-translated-descriptions.pipe';

describe('ToTranslatedDescriptionsPipe', (): void => {
  const pipe: ToTranslatedDescriptionsPipe = new ToTranslatedDescriptionsPipe();

  const markFrameDtoOne: MarkFrameDto = {
    translatedDescription: {
      descriptionDe: 'Rahmen',
      descriptionFr: 'Cadre',
      descriptionIt: 'Cornice',
      descriptionEn: 'Frame',
    },
  };

  const markFrameDtoTwo: MarkFrameDto = {
    translatedDescription: {
      descriptionDe: 'Ausgefüllter Rahmen',
      descriptionFr: 'Cadre Rempli',
      descriptionIt: 'Cornice Riempita',
      descriptionEn: 'Filled Frame',
    },
  };

  const markDescriptorOne: MarkDescriptorDto = {
    translatedDescription: {
      descriptionDe: 'Rund',
      descriptionFr: 'Rond',
      descriptionIt: 'Rotondo',
      descriptionEn: 'Round',
    },
  };

  const markDescriptorTwo: MarkDescriptorDto = {
    translatedDescription: {
      descriptionDe: 'Eckig',
      descriptionFr: 'Anguleux',
      descriptionIt: 'Squadrato',
      descriptionEn: 'Angular',
    },
  };

  test.each([
    [[], 'de', [] as MarkFrameDto[]],
    [[], 'de', [] as MarkDescriptorDto[]],
    [['Rahmen', 'Ausgefüllter Rahmen'], 'de', [markFrameDtoOne, markFrameDtoTwo]],
    [['Cadre', 'Cadre Rempli'], 'fr', [markFrameDtoOne, markFrameDtoTwo]],
    [['Cornice', 'Cornice Riempita'], 'it', [markFrameDtoOne, markFrameDtoTwo]],
    [['Frame', 'Filled Frame'], 'en', [markFrameDtoOne, markFrameDtoTwo]],
    [['Rund', 'Eckig'], 'de', [markDescriptorOne, markDescriptorTwo]],
    [['Rond', 'Anguleux'], 'fr', [markDescriptorOne, markDescriptorTwo]],
    [['Rotondo', 'Squadrato'], 'it', [markDescriptorOne, markDescriptorTwo]],
    [['Round', 'Angular'], 'en', [markDescriptorOne, markDescriptorTwo]],
    [['Rund'], 'de', [markDescriptorOne]],
    [['Rond'], 'fr', [markDescriptorOne]],
    [['Rotondo'], 'it', [markDescriptorOne]],
    [['Round'], 'en', [markDescriptorOne]],
  ])('Should return %s when %s is the language', (expected: string[], language: string, input: MarkFrameDto[] | MarkDescriptorDto[]): void => {
    expect(pipe.transform(input, language)).toStrictEqual(expected);
  });
});
