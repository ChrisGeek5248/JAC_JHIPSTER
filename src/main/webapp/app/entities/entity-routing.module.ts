import { NgModule } from '@angular/core';
import { RouterModule } from '@angular/router';

@NgModule({
  imports: [
    RouterModule.forChild([
      {
        path: 'alma',
        data: { pageTitle: 'jacApp.alma.home.title' },
        loadChildren: () => import('./alma/alma.routes'),
      },
      {
        path: 'cell-type',
        data: { pageTitle: 'jacApp.cellType.home.title' },
        loadChildren: () => import('./cell-type/cell-type.routes'),
      },
      {
        path: 'cell',
        data: { pageTitle: 'jacApp.cell.home.title' },
        loadChildren: () => import('./cell/cell.routes'),
      },
      {
        path: 'member',
        data: { pageTitle: 'jacApp.member.home.title' },
        loadChildren: () => import('./member/member.routes'),
      },
      {
        path: 'privilege',
        data: { pageTitle: 'jacApp.privilege.home.title' },
        loadChildren: () => import('./privilege/privilege.routes'),
      },
      {
        path: 'alma-history',
        data: { pageTitle: 'jacApp.almaHistory.home.title' },
        loadChildren: () => import('./alma-history/alma-history.routes'),
      },
      {
        path: 'alma-attendance',
        data: { pageTitle: 'jacApp.almaAttendance.home.title' },
        loadChildren: () => import('./alma-attendance/alma-attendance.routes'),
      },
      {
        path: 'attendance',
        data: { pageTitle: 'jacApp.attendance.home.title' },
        loadChildren: () => import('./attendance/attendance.routes'),
      },
      {
        path: 'meeting-master',
        data: { pageTitle: 'jacApp.meetingMaster.home.title' },
        loadChildren: () => import('./meeting-master/meeting-master.routes'),
      },
      {
        path: 'user-permission',
        data: { pageTitle: 'jacApp.userPermission.home.title' },
        loadChildren: () => import('./user-permission/user-permission.routes'),
      },
      {
        path: 'maintenance-user',
        data: { pageTitle: 'jacApp.maintenanceUser.home.title' },
        loadChildren: () => import('./maintenance-user/maintenance-user.routes'),
      },
      /* jhipster-needle-add-entity-route - JHipster will add entity modules routes here */
    ]),
  ],
})
export class EntityRoutingModule {}
