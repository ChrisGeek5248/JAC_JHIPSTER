import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { of, EMPTY, Observable } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ICell } from '../cell.model';
import { CellService } from '../service/cell.service';

export const cellResolve = (route: ActivatedRouteSnapshot): Observable<null | ICell> => {
  const id = route.params['id'];
  if (id) {
    return inject(CellService)
      .find(id)
      .pipe(
        mergeMap((cell: HttpResponse<ICell>) => {
          if (cell.body) {
            return of(cell.body);
          } else {
            inject(Router).navigate(['404']);
            return EMPTY;
          }
        }),
      );
  }
  return of(null);
};

export default cellResolve;
