import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { map } from 'rxjs/operators';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IAlmaHistory, NewAlmaHistory } from '../alma-history.model';

export type PartialUpdateAlmaHistory = Partial<IAlmaHistory> & Pick<IAlmaHistory, 'id'>;

type RestOf<T extends IAlmaHistory | NewAlmaHistory> = Omit<T, 'fecha' | 'fechafin'> & {
  fecha?: string | null;
  fechafin?: string | null;
};

export type RestAlmaHistory = RestOf<IAlmaHistory>;

export type NewRestAlmaHistory = RestOf<NewAlmaHistory>;

export type PartialUpdateRestAlmaHistory = RestOf<PartialUpdateAlmaHistory>;

export type EntityResponseType = HttpResponse<IAlmaHistory>;
export type EntityArrayResponseType = HttpResponse<IAlmaHistory[]>;

@Injectable({ providedIn: 'root' })
export class AlmaHistoryService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/alma-histories');

  constructor(
    protected http: HttpClient,
    protected applicationConfigService: ApplicationConfigService,
  ) {}

  create(almaHistory: NewAlmaHistory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(almaHistory);
    return this.http
      .post<RestAlmaHistory>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(almaHistory: IAlmaHistory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(almaHistory);
    return this.http
      .put<RestAlmaHistory>(`${this.resourceUrl}/${this.getAlmaHistoryIdentifier(almaHistory)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(almaHistory: PartialUpdateAlmaHistory): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(almaHistory);
    return this.http
      .patch<RestAlmaHistory>(`${this.resourceUrl}/${this.getAlmaHistoryIdentifier(almaHistory)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestAlmaHistory>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req); //findall
    return this.http
      .get<RestAlmaHistory[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  findByUser(userId: number, req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestAlmaHistory[]>(`${this.resourceUrl}/byuser/${userId}`, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getAlmaHistoryIdentifier(almaHistory: Pick<IAlmaHistory, 'id'>): number {
    return almaHistory.id;
  }

  compareAlmaHistory(o1: Pick<IAlmaHistory, 'id'> | null, o2: Pick<IAlmaHistory, 'id'> | null): boolean {
    return o1 && o2 ? this.getAlmaHistoryIdentifier(o1) === this.getAlmaHistoryIdentifier(o2) : o1 === o2;
  }

  addAlmaHistoryToCollectionIfMissing<Type extends Pick<IAlmaHistory, 'id'>>(
    almaHistoryCollection: Type[],
    ...almaHistoriesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const almaHistories: Type[] = almaHistoriesToCheck.filter(isPresent);
    if (almaHistories.length > 0) {
      const almaHistoryCollectionIdentifiers = almaHistoryCollection.map(
        almaHistoryItem => this.getAlmaHistoryIdentifier(almaHistoryItem)!,
      );
      const almaHistoriesToAdd = almaHistories.filter(almaHistoryItem => {
        const almaHistoryIdentifier = this.getAlmaHistoryIdentifier(almaHistoryItem);
        if (almaHistoryCollectionIdentifiers.includes(almaHistoryIdentifier)) {
          return false;
        }
        almaHistoryCollectionIdentifiers.push(almaHistoryIdentifier);
        return true;
      });
      return [...almaHistoriesToAdd, ...almaHistoryCollection];
    }
    return almaHistoryCollection;
  }

  protected convertDateFromClient<T extends IAlmaHistory | NewAlmaHistory | PartialUpdateAlmaHistory>(almaHistory: T): RestOf<T> {
    return {
      ...almaHistory,
      fecha: almaHistory.fecha?.format(DATE_FORMAT) ?? null,
      fechafin: almaHistory.fechafin?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restAlmaHistory: RestAlmaHistory): IAlmaHistory {
    return {
      ...restAlmaHistory,
      fecha: restAlmaHistory.fecha ? dayjs(restAlmaHistory.fecha) : undefined,
      fechafin: restAlmaHistory.fechafin ? dayjs(restAlmaHistory.fechafin) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestAlmaHistory>): HttpResponse<IAlmaHistory> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestAlmaHistory[]>): HttpResponse<IAlmaHistory[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
