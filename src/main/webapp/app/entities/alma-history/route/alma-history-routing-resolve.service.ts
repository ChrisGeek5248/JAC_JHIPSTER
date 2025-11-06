import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { of, EMPTY, Observable } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IAlmaHistory } from '../alma-history.model';
import { AlmaHistoryService } from '../service/alma-history.service';

export const almaHistoryResolve = (route: ActivatedRouteSnapshot): Observable<null | IAlmaHistory> => {
  const id = route.params['id'];
  if (id) {
    return inject(AlmaHistoryService)
      .find(id)
      .pipe(
        mergeMap((almaHistory: HttpResponse<IAlmaHistory>) => {
          if (almaHistory.body) {
            return of(almaHistory.body);
          } else {
            inject(Router).navigate(['404']);
            return EMPTY;
          }
        }),
      );
  }
  return of(null);
};

export default almaHistoryResolve;
