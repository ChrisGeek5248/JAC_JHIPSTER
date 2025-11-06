import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import { AlmaAttendanceComponent } from './list/alma-attendance.component';
import { AlmaAttendanceDetailComponent } from './detail/alma-attendance-detail.component';
import { AlmaAttendanceUpdateComponent } from './update/alma-attendance-update.component';
import AlmaAttendanceResolve from './route/alma-attendance-routing-resolve.service';

const almaAttendanceRoute: Routes = [
  {
    path: '',
    component: AlmaAttendanceComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: AlmaAttendanceDetailComponent,
    resolve: {
      almaAttendance: AlmaAttendanceResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: AlmaAttendanceUpdateComponent,
    resolve: {
      almaAttendance: AlmaAttendanceResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: AlmaAttendanceUpdateComponent,
    resolve: {
      almaAttendance: AlmaAttendanceResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default almaAttendanceRoute;
