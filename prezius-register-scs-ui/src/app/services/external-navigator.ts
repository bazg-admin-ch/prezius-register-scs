import { InjectionToken } from '@angular/core';

export const EXTERNAL_NAVIGATOR = new InjectionToken<(url: string) => void>('EXTERNAL_NAVIGATOR', {
  providedIn: 'root',
  factory:
    () =>
    (url: string): void => {
      window.location.href = url;
    },
});
