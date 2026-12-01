import { inject, Pipe, PipeTransform } from '@angular/core';
import { DomSanitizer, SafeResourceUrl } from '@angular/platform-browser';

@Pipe({
  name: 'trustShabImageUrl',
  standalone: true,
})
export class TrustShabImageUrlPipe implements PipeTransform {
  private readonly sanitizer = inject(DomSanitizer);
  private readonly shabImageRegex = /^https:\/\/www\.shab\.ch\/static\/marken\/(?:pv|ps|pm|pp)\d+\.png$/;

  transform(url: string): SafeResourceUrl | null {
    if (!this.isShabImageUrl(url)) {
      return null;
    }

    return this.sanitizer.bypassSecurityTrustResourceUrl(url);
  }

  private isShabImageUrl(url: string): boolean {
    return this.shabImageRegex.test(url);
  }
}
