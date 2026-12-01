import { TestBed } from '@angular/core/testing';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';
import { TrustShabImageUrlPipe } from './trust-shab-image-url.pipe';

describe('TrustShabImageUrlPipe', () => {
  let pipe: TrustShabImageUrlPipe;
  let mockSanitizer: DomSanitizer;

  beforeEach(() => {
    const sanitizerSpy = {
      bypassSecurityTrustResourceUrl: jest.fn().mockReturnValue('safe://url' as SafeResourceUrl),
    };

    TestBed.configureTestingModule({
      providers: [TrustShabImageUrlPipe, { provide: DomSanitizer, useValue: sanitizerSpy }],
    });

    mockSanitizer = TestBed.inject(DomSanitizer);
    pipe = TestBed.inject(TrustShabImageUrlPipe);
  });

  test.each([
    ['https://www.shab.ch/static/marken/pv99999.png', true],
    ['https://www.shab.ch/static/marken/pp166.png', true],
    ['https://www.shab.ch/static/marken/pv2.png', true],
    ['https://www.shab.ch/static/marken/yy2.png', false],
    ['https://www.not-shab.ch/static/marken/pv99999.png', false],
    ['https://www.shab.ch/static/marken/pv99999.js', false],
    ['https://my-domain.xyz/myscript.js', false],
    ["http://example.org/results?search=<img src=x onerror=alert('hello')", false],
  ])('Should only accept url for SHAB mark images, otherwise should return null', (url: string, shouldBeAccepted: boolean): void => {
    const result: SafeResourceUrl | null = pipe.transform(url);
    if (shouldBeAccepted) {
      expect(result).toBe('safe://url');
      expect(mockSanitizer.bypassSecurityTrustResourceUrl).toHaveBeenCalledWith(url);
    } else {
      expect(result).toBeNull();
      expect(mockSanitizer.bypassSecurityTrustResourceUrl).not.toHaveBeenCalled();
    }
  });
});
