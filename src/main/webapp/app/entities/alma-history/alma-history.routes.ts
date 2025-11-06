import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import { AlmaHistoryComponent } from './list/alma-history.component';
import { AlmaHistoryDetailComponent } from './detail/alma-history-detail.component';
import { AlmaHistoryUpdateComponent } from './update/alma-history-update.component';
import AlmaHistoryResolve from './route/alma-history-routing-resolve.service';

const almaHistoryRoute: Routes = [
  {
    path: '',
    component: AlmaHistoryComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: AlmaHistoryDetailComponent,
    resolve: {
      almaHistory: AlmaHistoryResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: AlmaHistoryUpdateComponent,
    resolve: {
      almaHistory: AlmaHistoryResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: AlmaHistoryUpdateComponent,
    resolve: {
      almaHistory: AlmaHistoryResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default almaHistoryRoute;
