import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NO_ERRORS_SCHEMA, Signal, signal, WritableSignal } from '@angular/core';
import { By } from '@angular/platform-browser';
import { RegistrationsTableComponent } from './registrations-table.component';
import { RegistrationsStore } from '../../registrations-store';
import { QdFilterConfigData, QdMockTableModule, QdSpinnerModule, QdTableConfig } from '@quadrel-enterprise-ui/framework';
import { RegistrationsTableColumnDefinition } from '../../registrations.component';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideHttpClient } from '@angular/common/http';
import { provideMockStore } from '@ngrx/store/testing';
import { StoreModule } from '@ngrx/store';
import { TranslateModule } from '@ngx-translate/core';

describe('RegistrationsTableComponent', () => {
  let component: RegistrationsTableComponent;
  let fixture: ComponentFixture<RegistrationsTableComponent>;
  let mockRegistrationsStore: {
    loading: WritableSignal<boolean>;
    registrationsConfig: Signal<QdTableConfig<RegistrationsTableColumnDefinition>>;
    registrationsFilters: Signal<QdFilterConfigData>;
  };

  beforeEach((): void => {
    mockRegistrationsStore = {
      loading: signal(false),
      registrationsConfig: signal({
        columns: [],
        uid: 'test-table',
      } as QdTableConfig<RegistrationsTableColumnDefinition>),
      registrationsFilters: signal({} as QdFilterConfigData),
    };

    TestBed.configureTestingModule({
      imports: [RegistrationsTableComponent, StoreModule.forRoot({}), TranslateModule.forRoot()],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideMockStore({}), { provide: RegistrationsStore, useValue: mockRegistrationsStore }],
      schemas: [NO_ERRORS_SCHEMA],
    });

    TestBed.overrideComponent(RegistrationsTableComponent, {
      set: {
        imports: [QdMockTableModule, QdSpinnerModule],
      },
    });

    fixture = TestBed.createComponent(RegistrationsTableComponent);
    component = fixture.componentInstance;

    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display a spinner when loading is true', () => {
    mockRegistrationsStore.loading.set(true);
    fixture.detectChanges();

    const spinner = fixture.debugElement.query(By.css('[data-test-id="e2e-registration-tab-filter-data-loading-spinner"]'));
    const table = fixture.debugElement.query(By.css('[data-test-id="e2e-registrations-table"]'));

    expect(spinner).toBeTruthy();
    expect(table).toBeNull();
  });

  it('should display the table when loading is false', () => {
    mockRegistrationsStore.loading.set(false);
    fixture.detectChanges();

    const spinner = fixture.debugElement.query(By.css('[data-test-id="e2e-registration-tab-filter-data-loading-spinner"]'));
    const table = fixture.debugElement.query(By.css('[data-test-id="e2e-registrations-table"]'));

    expect(spinner).toBeNull();
    expect(table).toBeTruthy();
  });
});
