import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { map } from 'rxjs/operators';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IAlma, NewAlma } from '../alma.model';

export type PartialUpdateAlma = Partial<IAlma> & Pick<IAlma, 'id'>;

type RestOf<T extends IAlma | NewAlma> = Omit<T, 'datebirth' | 'memberSince'> & {
  datebirth?: string | null;
  memberSince?: string | null;
};

export type RestAlma = RestOf<IAlma>;

export type NewRestAlma = RestOf<NewAlma>;

export type PartialUpdateRestAlma = RestOf<PartialUpdateAlma>;

export type EntityResponseType = HttpResponse<IAlma>;
export type EntityArrayResponseType = HttpResponse<IAlma[]>;

@Injectable({ providedIn: 'root' })
export class AlmaService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/almas');

  constructor(
    protected http: HttpClient,
    protected applicationConfigService: ApplicationConfigService,
  ) {}

  create(alma: NewAlma): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(alma);
    return this.http.post<RestAlma>(this.resourceUrl, copy, { observe: 'response' }).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(alma: IAlma): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(alma);
    return this.http
      .put<RestAlma>(`${this.resourceUrl}/${this.getAlmaIdentifier(alma)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(alma: PartialUpdateAlma): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(alma);
    return this.http
      .patch<RestAlma>(`${this.resourceUrl}/${this.getAlmaIdentifier(alma)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestAlma>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestAlma[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getAlmaIdentifier(alma: Pick<IAlma, 'id'>): number {
    return alma.id;
  }

  compareAlma(o1: Pick<IAlma, 'id'> | null, o2: Pick<IAlma, 'id'> | null): boolean {
    return o1 && o2 ? this.getAlmaIdentifier(o1) === this.getAlmaIdentifier(o2) : o1 === o2;
  }

  addAlmaToCollectionIfMissing<Type extends Pick<IAlma, 'id'>>(
    almaCollection: Type[],
    ...almasToCheck: (Type | null | undefined)[]
  ): Type[] {
    const almas: Type[] = almasToCheck.filter(isPresent);
    if (almas.length > 0) {
      const almaCollectionIdentifiers = almaCollection.map(almaItem => this.getAlmaIdentifier(almaItem)!);
      const almasToAdd = almas.filter(almaItem => {
        const almaIdentifier = this.getAlmaIdentifier(almaItem);
        if (almaCollectionIdentifiers.includes(almaIdentifier)) {
          return false;
        }
        almaCollectionIdentifiers.push(almaIdentifier);
        return true;
      });
      return [...almasToAdd, ...almaCollection];
    }
    return almaCollection;
  }

  protected convertDateFromClient<T extends IAlma | NewAlma | PartialUpdateAlma>(alma: T): RestOf<T> {
    return {
      ...alma,
      datebirth: alma.datebirth?.format(DATE_FORMAT) ?? null,
      memberSince: alma.memberSince?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restAlma: RestAlma): IAlma {
    return {
      ...restAlma,
      datebirth: restAlma.datebirth ? dayjs(restAlma.datebirth) : undefined,
      memberSince: restAlma.memberSince ? dayjs(restAlma.memberSince) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestAlma>): HttpResponse<IAlma> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestAlma[]>): HttpResponse<IAlma[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
