import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import { CellTypeComponent } from './list/cell-type.component';
import { CellTypeDetailComponent } from './detail/cell-type-detail.component';
import { CellTypeUpdateComponent } from './update/cell-type-update.component';
import CellTypeResolve from './route/cell-type-routing-resolve.service';

const cellTypeRoute: Routes = [
  {
    path: '',
    component: CellTypeComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: CellTypeDetailComponent,
    resolve: {
      cellType: CellTypeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: CellTypeUpdateComponent,
    resolve: {
      cellType: CellTypeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: CellTypeUpdateComponent,
    resolve: {
      cellType: CellTypeResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default cellTypeRoute;
