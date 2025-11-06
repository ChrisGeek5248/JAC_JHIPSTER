import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import { UserPermissionComponent } from './list/user-permission.component';
import { UserPermissionDetailComponent } from './detail/user-permission-detail.component';
import { UserPermissionUpdateComponent } from './update/user-permission-update.component';
import UserPermissionResolve from './route/user-permission-routing-resolve.service';

const userPermissionRoute: Routes = [
  {
    path: '',
    component: UserPermissionComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: UserPermissionDetailComponent,
    resolve: {
      userPermission: UserPermissionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: UserPermissionUpdateComponent,
    resolve: {
      userPermission: UserPermissionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: UserPermissionUpdateComponent,
    resolve: {
      userPermission: UserPermissionResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default userPermissionRoute;
