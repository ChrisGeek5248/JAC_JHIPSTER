import { Routes } from '@angular/router';

import { UserRouteAccessService } from 'app/core/auth/user-route-access.service';
import { ASC } from 'app/config/navigation.constants';
import { MeetingMasterComponent } from './list/meeting-master.component';
import { MeetingMasterDetailComponent } from './detail/meeting-master-detail.component';
import { MeetingMasterUpdateComponent } from './update/meeting-master-update.component';
import MeetingMasterResolve from './route/meeting-master-routing-resolve.service';

const meetingMasterRoute: Routes = [
  {
    path: '',
    component: MeetingMasterComponent,
    data: {
      defaultSort: 'id,' + ASC,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/view',
    component: MeetingMasterDetailComponent,
    resolve: {
      meetingMaster: MeetingMasterResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: 'new',
    component: MeetingMasterUpdateComponent,
    resolve: {
      meetingMaster: MeetingMasterResolve,
    },
    canActivate: [UserRouteAccessService],
  },
  {
    path: ':id/edit',
    component: MeetingMasterUpdateComponent,
    resolve: {
      meetingMaster: MeetingMasterResolve,
    },
    canActivate: [UserRouteAccessService],
  },
];

export default meetingMasterRoute;
