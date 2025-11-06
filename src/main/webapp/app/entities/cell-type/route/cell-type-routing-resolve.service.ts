import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { of, EMPTY, Observable } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { ICellType } from '../cell-type.model';
import { CellTypeService } from '../service/cell-type.service';

export const cellTypeResolve = (route: ActivatedRouteSnapshot): Observable<null | ICellType> => {
  const id = route.params['id'];
  if (id) {
    return inject(CellTypeService)
      .find(id)
      .pipe(
        mergeMap((cellType: HttpResponse<ICellType>) => {
          if (cellType.body) {
            return of(cellType.body);
          } else {
            inject(Router).navigate(['404']);
            return EMPTY;
          }
        }),
      );
  }
  return of(null);
};

export default cellTypeResolve;
