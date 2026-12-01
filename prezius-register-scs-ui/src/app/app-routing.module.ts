import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { ForbiddenPageComponent } from './components/forbidden-page/forbidden-page.component';
import { LayoutComponent } from './components/layout/layout.component';
import { RegistrationsComponent } from './components/registrations/registrations.component';
import { MarkRegistrationComponent } from './components/mark-registration/mark-registration.component';
import { LicenceRegistrationComponent } from './components/licence-registration/licence-registration.component';
import { qdBackToOverview } from '@quadrel-enterprise-ui/framework';

const routes: Routes = [
  {
    path: 'Forbidden',
    component: ForbiddenPageComponent,
  },
  {
    path: '',
    pathMatch: 'full',
    redirectTo: 'registrations',
  },
  {
    path: '',
    component: LayoutComponent,
    children: [
      {
        path: 'registrations',
        component: RegistrationsComponent,
        data: {
          isHome: true,
          pageLevel: 'home',
        },
      },
      {
        path: 'views/mark-registrations/:registrationId',
        component: MarkRegistrationComponent,
        data: {
          previousHref: qdBackToOverview('/registrations'),
          pageLevel: 'detail',
        },
      },
      {
        path: 'views/licence-registrations/:registrationId',
        component: LicenceRegistrationComponent,
        data: {
          previousHref: qdBackToOverview('/registrations'),
          pageLevel: 'detail',
        },
      },
    ],
  },
  {
    path: '**',
    redirectTo: 'registrations',
  },
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule],
})
export class AppRoutingModule {}
