import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import { MaintenanceUserComponent } from './list/maintenance-user.component';
import { MaintenanceUserDetailComponent } from './detail/maintenance-user-detail.component';
import { MaintenanceUserUpdateComponent } from './update/maintenance-user-update.component';
import MaintenanceUserResolve from './route/maintenance-user-routing-resolve.service';

const maintenanceUserRoute: Routes = [
  {
    path: '',
    component: MaintenanceUserComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: MaintenanceUserDetailComponent,
    resolve: {
      maintenanceUser: MaintenanceUserResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: MaintenanceUserUpdateComponent,
    resolve: {
      maintenanceUser: MaintenanceUserResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: MaintenanceUserUpdateComponent,
    resolve: {
      maintenanceUser: MaintenanceUserResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default maintenanceUserRoute;
