import { ComponentFixture, TestBed } from '@angular/core/testing';

import { LayoutComponent } from './layout.component';
import { NO_ERRORS_SCHEMA } from '@angular/core';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { TranslateModule } from '@ngx-translate/core';
import { provideMockStore } from '@ngrx/store/testing';
import { Store } from '@ngrx/store';
import { loadFeatureFlags } from '../../store/actions/feature-flag.action';
import { StoreModule } from '@ngrx/store';

describe('LayoutComponent', (): void => {
  let component: LayoutComponent;
  let fixture: ComponentFixture<LayoutComponent>;
  let fakeStore: Store;

  beforeEach((): void => {
    TestBed.configureTestingModule({
      imports: [LayoutComponent, StoreModule.forRoot({}), HttpClientTestingModule, TranslateModule.forRoot()],
      providers: [provideMockStore({})],
      schemas: [NO_ERRORS_SCHEMA],
    });
    fixture = TestBed.createComponent(LayoutComponent);
    fakeStore = TestBed.inject(Store);
    component = fixture.componentInstance;
  });

  it('should create', (): void => {
    expect(component).toBeTruthy();
  });

  it('should load feature flags', (): void => {
    const dispatchSpy = jest.spyOn(fakeStore, 'dispatch');
    fixture.detectChanges();

    expect(dispatchSpy).toHaveBeenCalledWith(loadFeatureFlags());
  });
});
