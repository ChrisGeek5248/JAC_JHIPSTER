import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { of, EMPTY, Observable } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IMaintenanceUser } from '../maintenance-user.model';
import { MaintenanceUserService } from '../service/maintenance-user.service';

export const maintenanceUserResolve = (route: ActivatedRouteSnapshot): Observable<null | IMaintenanceUser> => {
  const id = route.params['id'];
  if (id) {
    return inject(MaintenanceUserService)
      .find(id)
      .pipe(
        mergeMap((maintenanceUser: HttpResponse<IMaintenanceUser>) => {
          if (maintenanceUser.body) {
            return of(maintenanceUser.body);
          } else {
            inject(Router).navigate(['404']);
            return EMPTY;
          }
        }),
      );
  }
  return of(null);
};

export default maintenanceUserResolve;
