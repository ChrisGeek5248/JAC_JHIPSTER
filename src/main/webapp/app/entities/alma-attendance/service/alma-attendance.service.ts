import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IAlmaAttendance, NewAlmaAttendance } from '../alma-attendance.model';

export type PartialUpdateAlmaAttendance = Partial<IAlmaAttendance> & Pick<IAlmaAttendance, 'id'>;

export type EntityResponseType = HttpResponse<IAlmaAttendance>;
export type EntityArrayResponseType = HttpResponse<IAlmaAttendance[]>;

@Injectable({ providedIn: 'root' })
export class AlmaAttendanceService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/alma-attendances');

  constructor(
    protected http: HttpClient,
    protected applicationConfigService: ApplicationConfigService,
  ) {}

  create(almaAttendance: NewAlmaAttendance): Observable<EntityResponseType> {
    return this.http.post<IAlmaAttendance>(this.resourceUrl, almaAttendance, { observe: 'response' });
  }

  update(almaAttendance: IAlmaAttendance): Observable<EntityResponseType> {
    return this.http.put<IAlmaAttendance>(`${this.resourceUrl}/${this.getAlmaAttendanceIdentifier(almaAttendance)}`, almaAttendance, {
      observe: 'response',
    });
  }

  partialUpdate(almaAttendance: PartialUpdateAlmaAttendance): Observable<EntityResponseType> {
    return this.http.patch<IAlmaAttendance>(`${this.resourceUrl}/${this.getAlmaAttendanceIdentifier(almaAttendance)}`, almaAttendance, {
      observe: 'response',
    });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<IAlmaAttendance>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<IAlmaAttendance[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getAlmaAttendanceIdentifier(almaAttendance: Pick<IAlmaAttendance, 'id'>): number {
    return almaAttendance.id;
  }

  compareAlmaAttendance(o1: Pick<IAlmaAttendance, 'id'> | null, o2: Pick<IAlmaAttendance, 'id'> | null): boolean {
    return o1 && o2 ? this.getAlmaAttendanceIdentifier(o1) === this.getAlmaAttendanceIdentifier(o2) : o1 === o2;
  }

  addAlmaAttendanceToCollectionIfMissing<Type extends Pick<IAlmaAttendance, 'id'>>(
    almaAttendanceCollection: Type[],
    ...almaAttendancesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const almaAttendances: Type[] = almaAttendancesToCheck.filter(isPresent);
    if (almaAttendances.length > 0) {
      const almaAttendanceCollectionIdentifiers = almaAttendanceCollection.map(
        almaAttendanceItem => this.getAlmaAttendanceIdentifier(almaAttendanceItem)!,
      );
      const almaAttendancesToAdd = almaAttendances.filter(almaAttendanceItem => {
        const almaAttendanceIdentifier = this.getAlmaAttendanceIdentifier(almaAttendanceItem);
        if (almaAttendanceCollectionIdentifiers.includes(almaAttendanceIdentifier)) {
          return false;
        }
        almaAttendanceCollectionIdentifiers.push(almaAttendanceIdentifier);
        return true;
      });
      return [...almaAttendancesToAdd, ...almaAttendanceCollection];
    }
    return almaAttendanceCollection;
  }
}
