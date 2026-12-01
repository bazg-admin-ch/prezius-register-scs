import { ComponentFixture, TestBed } from '@angular/core/testing';
import { NO_ERRORS_SCHEMA, signal } from '@angular/core';
import { By } from '@angular/platform-browser';
import { BpRegistrationsTableComponent } from './bp-registrations-table.component';
import { RegistrationsStore } from '../../registrations-store';
import { QdMockTableModule, QdSpinnerModule, QdTableConfig } from '@quadrel-enterprise-ui/framework';
import { provideHttpClient } from '@angular/common/http';
import { provideHttpClientTesting } from '@angular/common/http/testing';
import { provideMockStore } from '@ngrx/store/testing';
import { StoreModule } from '@ngrx/store';
import { TranslateModule } from '@ngx-translate/core';
import { QdAuthenticationService, QdAuthorizationService } from '@quadrel-enterprise-ui/auth';
import { of } from 'rxjs';

describe('BpRegistrationsTableComponent', () => {
  let component: BpRegistrationsTableComponent;
  let fixture: ComponentFixture<BpRegistrationsTableComponent>;
  let mockRegistrationsStore: {
    loading: ReturnType<typeof signal>;
    bpRegistrationsConfig: ReturnType<typeof signal>;
    bpRegistrationsFilters: ReturnType<typeof signal>;
  };

  beforeEach(() => {
    mockRegistrationsStore = {
      loading: signal(false),
      bpRegistrationsConfig: signal({
        columns: [],
        uid: 'test-bp-table',
      } as QdTableConfig<any>),
      bpRegistrationsFilters: signal([]),
    };

    TestBed.configureTestingModule({
      imports: [BpRegistrationsTableComponent, StoreModule.forRoot({}), TranslateModule.forRoot()],
      providers: [
        provideHttpClient(),
        provideHttpClientTesting(),
        provideMockStore({}),
        { provide: RegistrationsStore, useValue: mockRegistrationsStore },
        { provide: QdAuthenticationService, useValue: { getClaims: () => of({}), isAuthenticatedInOidcLib$: of(false), isAuthenticatedInHeaderWidget$: of(false) } },
        { provide: QdAuthorizationService, useValue: { hasRole: () => of(false), getPartnersMatchingRole: () => of([]) } },
      ],
      schemas: [NO_ERRORS_SCHEMA],
    });

    TestBed.overrideComponent(BpRegistrationsTableComponent, {
      set: {
        imports: [QdMockTableModule, QdSpinnerModule],
      },
    });

    fixture = TestBed.createComponent(BpRegistrationsTableComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should display a spinner when loading is true', () => {
    mockRegistrationsStore.loading.set(true);
    fixture.detectChanges();

    const spinner = fixture.debugElement.query(By.css('[data-test-id="e2e-registration-tab-filter-data-loading-spinner"]'));
    const table = fixture.debugElement.query(By.css('[data-test-id="e2e-bp-registrations-table"]'));

    expect(spinner).toBeTruthy();
    expect(table).toBeNull();
  });

  it('should display the table when loading is false', () => {
    mockRegistrationsStore.loading.set(false);
    fixture.detectChanges();

    const spinner = fixture.debugElement.query(By.css('[data-test-id="e2e-registration-tab-filter-data-loading-spinner"]'));
    const table = fixture.debugElement.query(By.css('[data-test-id="e2e-bp-registrations-table"]'));

    expect(spinner).toBeNull();
    expect(table).toBeTruthy();
  });
});
