import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { of, EMPTY, Observable } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IMeetingMaster } from '../meeting-master.model';
import { MeetingMasterService } from '../service/meeting-master.service';

export const meetingMasterResolve = (route: ActivatedRouteSnapshot): Observable<null | IMeetingMaster> => {
  const id = route.params['id'];
  if (id) {
    return inject(MeetingMasterService)
      .find(id)
      .pipe(
        mergeMap((meetingMaster: HttpResponse<IMeetingMaster>) => {
          if (meetingMaster.body) {
            return of(meetingMaster.body);
          } else {
            inject(Router).navigate(['404']);
            return EMPTY;
          }
        }),
      );
  }
  return of(null);
};

export default meetingMasterResolve;
