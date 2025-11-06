import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import { AlmaComponent } from './list/alma.component';
import { AlmaDetailComponent } from './detail/alma-detail.component';
import { AlmaUpdateComponent } from './update/alma-update.component';
import AlmaResolve from './route/alma-routing-resolve.service';

const almaRoute: Routes = [
  {
    path: '',
    component: AlmaComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: AlmaDetailComponent,
    resolve: {
      alma: AlmaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: AlmaUpdateComponent,
    resolve: {
      alma: AlmaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: AlmaUpdateComponent,
    resolve: {
      alma: AlmaResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default almaRoute;
