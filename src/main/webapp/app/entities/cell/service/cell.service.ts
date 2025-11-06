import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { map } from 'rxjs/operators';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ICell, NewCell } from '../cell.model';

export type PartialUpdateCell = Partial<ICell> & Pick<ICell, 'id'>;

type RestOf<T extends ICell | NewCell> = Omit<T, 'startDate'> & {
  startDate?: string | null;
};

export type RestCell = RestOf<ICell>;

export type NewRestCell = RestOf<NewCell>;

export type PartialUpdateRestCell = RestOf<PartialUpdateCell>;

export type EntityResponseType = HttpResponse<ICell>;
export type EntityArrayResponseType = HttpResponse<ICell[]>;

@Injectable({ providedIn: 'root' })
export class CellService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/cells');

  constructor(
    protected http: HttpClient,
    protected applicationConfigService: ApplicationConfigService,
  ) {}

  create(cell: NewCell): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(cell);
    return this.http.post<RestCell>(this.resourceUrl, copy, { observe: 'response' }).pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(cell: ICell): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(cell);
    return this.http
      .put<RestCell>(`${this.resourceUrl}/${this.getCellIdentifier(cell)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(cell: PartialUpdateCell): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(cell);
    return this.http
      .patch<RestCell>(`${this.resourceUrl}/${this.getCellIdentifier(cell)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestCell>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestCell[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getCellIdentifier(cell: Pick<ICell, 'id'>): number {
    return cell.id;
  }

  compareCell(o1: Pick<ICell, 'id'> | null, o2: Pick<ICell, 'id'> | null): boolean {
    return o1 && o2 ? this.getCellIdentifier(o1) === this.getCellIdentifier(o2) : o1 === o2;
  }

  addCellToCollectionIfMissing<Type extends Pick<ICell, 'id'>>(
    cellCollection: Type[],
    ...cellsToCheck: (Type | null | undefined)[]
  ): Type[] {
    const cells: Type[] = cellsToCheck.filter(isPresent);
    if (cells.length > 0) {
      const cellCollectionIdentifiers = cellCollection.map(cellItem => this.getCellIdentifier(cellItem)!);
      const cellsToAdd = cells.filter(cellItem => {
        const cellIdentifier = this.getCellIdentifier(cellItem);
        if (cellCollectionIdentifiers.includes(cellIdentifier)) {
          return false;
        }
        cellCollectionIdentifiers.push(cellIdentifier);
        return true;
      });
      return [...cellsToAdd, ...cellCollection];
    }
    return cellCollection;
  }

  protected convertDateFromClient<T extends ICell | NewCell | PartialUpdateCell>(cell: T): RestOf<T> {
    return {
      ...cell,
      startDate: cell.startDate?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restCell: RestCell): ICell {
    return {
      ...restCell,
      startDate: restCell.startDate ? dayjs(restCell.startDate) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestCell>): HttpResponse<ICell> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestCell[]>): HttpResponse<ICell[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
