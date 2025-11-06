import { inject } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRouteSnapshot, Router } from '@angular/router';
import { of, EMPTY, Observable } from 'rxjs';
import { mergeMap } from 'rxjs/operators';

import { IUserPermission } from '../user-permission.model';
import { UserPermissionService } from '../service/user-permission.service';

export const userPermissionResolve = (route: ActivatedRouteSnapshot): Observable<null | IUserPermission> => {
  const id = route.params['id'];
  if (id) {
    return inject(UserPermissionService)
      .find(id)
      .pipe(
        mergeMap((userPermission: HttpResponse<IUserPermission>) => {
          if (userPermission.body) {
            return of(userPermission.body);
          } else {
            inject(Router).navigate(['404']);
            return EMPTY;
          }
        }),
      );
  }
  return of(null);
};

export default userPermissionResolve;
