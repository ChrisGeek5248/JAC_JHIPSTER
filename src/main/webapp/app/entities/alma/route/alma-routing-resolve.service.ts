import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { of, EMPTY, Observable } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IAlma } from '../alma.model';
import { AlmaService } from '../service/alma.service';

export const almaResolve = (route: ActivatedRouteSnapshot): Observable<null | IAlma> => {
  const id = route.params['id'];
  if (id) {
    return inject(AlmaService)
      .find(id)
      .pipe(
        mergeMap((alma: HttpResponse<IAlma>) => {
          if (alma.body) {
            return of(alma.body);
          } else {
            inject(Router).navigate(['404']);
            return EMPTY;
          }
        }),
      );
  }
  return of(null);
};

export default almaResolve;
