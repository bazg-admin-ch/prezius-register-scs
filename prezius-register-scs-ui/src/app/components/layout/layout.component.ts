import { Component, OnInit, inject } from '@angular/core';
import { Store } from '@ngrx/store';
import { AppState } from '../../store/reducers/app.reducer';
import { loadFeatureFlags } from '../../store/actions/feature-flag.action';
import { RouterOutlet } from '@angular/router';

@Component({
  selector: 'app-layout',
  templateUrl: './layout.component.html',
  styleUrls: ['./layout.component.scss'],
  imports: [RouterOutlet],
})
export class LayoutComponent implements OnInit {
  private readonly store = inject<Store<AppState>>(Store);

  ngOnInit(): void {
    this.store.dispatch(loadFeatureFlags());
  }
}
