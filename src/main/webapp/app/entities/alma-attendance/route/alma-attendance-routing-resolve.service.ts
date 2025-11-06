import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { of, EMPTY, Observable } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IAlmaAttendance } from '../alma-attendance.model';
import { AlmaAttendanceService } from '../service/alma-attendance.service';

export const almaAttendanceResolve = (route: ActivatedRouteSnapshot): Observable<null | IAlmaAttendance> => {
  const id = route.params['id'];
  if (id) {
    return inject(AlmaAttendanceService)
      .find(id)
      .pipe(
        mergeMap((almaAttendance: HttpResponse<IAlmaAttendance>) => {
          if (almaAttendance.body) {
            return of(almaAttendance.body);
          } else {
            inject(Router).navigate(['404']);
            return EMPTY;
          }
        }),
      );
  }
  return of(null);
};

export default almaAttendanceResolve;
