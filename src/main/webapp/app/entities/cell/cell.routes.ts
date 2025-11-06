import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import { CellComponent } from './list/cell.component';
import { CellDetailComponent } from './detail/cell-detail.component';
import { CellUpdateComponent } from './update/cell-update.component';
import CellResolve from './route/cell-routing-resolve.service';

const cellRoute: Routes = [
  {
    path: '',
    component: CellComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: CellDetailComponent,
    resolve: {
      cell: CellResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: CellUpdateComponent,
    resolve: {
      cell: CellResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: CellUpdateComponent,
    resolve: {
      cell: CellResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default cellRoute;
