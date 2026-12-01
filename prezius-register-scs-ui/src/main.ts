import { enableProdMode, importProvidersFrom, provideZoneChangeDetection } from '@angular/core';
import { appSetup, appEnvironment, backendServiceEndpointWithoutTrailingSlash, authConfig } from './environments/environment';
import { APP_ENVIRONMENT, QdFrameworkModule } from '@quadrel-enterprise-ui/framework';
import { BASE_PATH } from './app/modules/openapi';
import { BrowserModule, bootstrapApplication } from '@angular/platform-browser';
import { HttpClient, HttpClientModule } from '@angular/common/http';
import { AppRoutingModule } from './app/app-routing.module';
import { provideAnimations } from '@angular/platform-browser/animations';
import { ReactiveFormsModule } from '@angular/forms';
import { StoreModule } from '@ngrx/store';
import { QdAuthModule } from '@quadrel-enterprise-ui/auth';
import { TranslateLoader, TranslateModule } from '@ngx-translate/core';
import { MultiTranslateHttpLoader } from 'ngx-translate-multi-http-loader';
import { featureFlagsReducer } from './app/store/reducers/feature-flags.reducer';
import { EffectsModule } from '@ngrx/effects';
import { FeatureFlagEffect } from './app/store/effects/feature-flag.effect';
import { AppComponent } from './app/app.component';

function createTranslateLoader(httpClient: HttpClient): TranslateLoader {
  return new MultiTranslateHttpLoader(httpClient, [
    { prefix: './assets/i18n/', suffix: '.json' },
    { prefix: './assets/i18n/framework/', suffix: '.json' },
  ]);
}

if (appSetup.production) {
  enableProdMode();
}

bootstrapApplication(AppComponent, {
  providers: [
    importProvidersFrom(
      BrowserModule,
      AppRoutingModule,
      HttpClientModule,
      ReactiveFormsModule,
      StoreModule.forRoot({}),
      QdAuthModule.forRoot(appSetup, authConfig),
      QdFrameworkModule.forRoot(appEnvironment),
      TranslateModule.forRoot({
        fallbackLang: 'de',
        loader: {
          provide: TranslateLoader,
          useFactory: createTranslateLoader,
          deps: [HttpClient],
        },
      }),
      StoreModule.forRoot({
        featureFlags: featureFlagsReducer,
      }),
      EffectsModule.forRoot([FeatureFlagEffect]),
    ),
    {
      provide: APP_ENVIRONMENT,
      useValue: appEnvironment,
    },
    {
      provide: BASE_PATH,
      useValue: backendServiceEndpointWithoutTrailingSlash,
    },
    provideZoneChangeDetection(),
    provideAnimations(),
  ],
}).catch((err) => console.error(err));
