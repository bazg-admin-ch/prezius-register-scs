import { TranslateLoader } from '@ngx-translate/core';
import { Observable, of } from 'rxjs';

export class FakeTranslateLoader implements TranslateLoader {
  getTranslation(_: string): Observable<Record<string, string>> {
    return of({});
  }
}
