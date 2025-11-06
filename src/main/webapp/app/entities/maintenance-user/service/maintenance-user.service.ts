import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IMaintenanceUser, NewMaintenanceUser } from '../maintenance-user.model';

export type PartialUpdateMaintenanceUser = Partial<IMaintenanceUser> & Pick<IMaintenanceUser, 'id'>;

export type EntityResponseType = HttpResponse<IMaintenanceUser>;
export type EntityArrayResponseType = HttpResponse<IMaintenanceUser[]>;

@Injectable({ providedIn: 'root' })
export class MaintenanceUserService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/maintenance-users');

  constructor(
    protected http: HttpClient,
    protected applicationConfigService: ApplicationConfigService,
  ) {}

  create(maintenanceUser: NewMaintenanceUser): Observable<EntityResponseType> {
    return this.http.post<IMaintenanceUser>(this.resourceUrl, maintenanceUser, { observe: 'response' });
  }

  update(maintenanceUser: IMaintenanceUser): Observable<EntityResponseType> {
    return this.http.put<IMaintenanceUser>(`${this.resourceUrl}/${this.getMaintenanceUserIdentifier(maintenanceUser)}`, maintenanceUser, {
      observe: 'response',
    });
  }

  partialUpdate(maintenanceUser: PartialUpdateMaintenanceUser): Observable<EntityResponseType> {
    return this.http.patch<IMaintenanceUser>(`${this.resourceUrl}/${this.getMaintenanceUserIdentifier(maintenanceUser)}`, maintenanceUser, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IMaintenanceUser>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IMaintenanceUser[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getMaintenanceUserIdentifier(maintenanceUser: Pick<IMaintenanceUser, 'id'>): number {
    return maintenanceUser.id;
  }

  compareMaintenanceUser(o1: Pick<IMaintenanceUser, 'id'> | null, o2: Pick<IMaintenanceUser, 'id'> | null): boolean {
    return o1 && o2 ? this.getMaintenanceUserIdentifier(o1) === this.getMaintenanceUserIdentifier(o2) : o1 === o2;
  }

  addMaintenanceUserToCollectionIfMissing<Type extends Pick<IMaintenanceUser, 'id'>>(
    maintenanceUserCollection: Type[],
    ...maintenanceUsersToCheck: (Type | null | undefined)[]
  ): Type[] {
    const maintenanceUsers: Type[] = maintenanceUsersToCheck.filter(isPresent);
    if (maintenanceUsers.length > 0) {
      const maintenanceUserCollectionIdentifiers = maintenanceUserCollection.map(
        maintenanceUserItem => this.getMaintenanceUserIdentifier(maintenanceUserItem)!,
      );
      const maintenanceUsersToAdd = maintenanceUsers.filter(maintenanceUserItem => {
        const maintenanceUserIdentifier = this.getMaintenanceUserIdentifier(maintenanceUserItem);
        if (maintenanceUserCollectionIdentifiers.includes(maintenanceUserIdentifier)) {
          return false;
        }
        maintenanceUserCollectionIdentifiers.push(maintenanceUserIdentifier);
        return true;
      });
      return [...maintenanceUsersToAdd, ...maintenanceUserCollection];
    }
    return maintenanceUserCollection;
  }
}
