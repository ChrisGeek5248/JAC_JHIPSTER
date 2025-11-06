import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { isPresent } from 'app/core/util/operators';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { ICellType, NewCellType } from '../cell-type.model';

export type PartialUpdateCellType = Partial<ICellType> & Pick<ICellType, 'id'>;

export type EntityResponseType = HttpResponse<ICellType>;
export type EntityArrayResponseType = HttpResponse<ICellType[]>;

@Injectable({ providedIn: 'root' })
export class CellTypeService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/cell-types');

  constructor(
    protected http: HttpClient,
    protected applicationConfigService: ApplicationConfigService,
  ) {}

  create(cellType: NewCellType): Observable<EntityResponseType> {
    return this.http.post<ICellType>(this.resourceUrl, cellType, { observe: 'response' });
  }

  update(cellType: ICellType): Observable<EntityResponseType> {
    return this.http.put<ICellType>(`${this.resourceUrl}/${this.getCellTypeIdentifier(cellType)}`, cellType, { observe: 'response' });
  }

  partialUpdate(cellType: PartialUpdateCellType): Observable<EntityResponseType> {
    return this.http.patch<ICellType>(`${this.resourceUrl}/${this.getCellTypeIdentifier(cellType)}`, cellType, { observe: 'response' });
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http.get<ICellType>(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http.get<ICellType[]>(this.resourceUrl, { params: options, observe: 'response' });
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getCellTypeIdentifier(cellType: Pick<ICellType, 'id'>): number {
    return cellType.id;
  }

  compareCellType(o1: Pick<ICellType, 'id'> | null, o2: Pick<ICellType, 'id'> | null): boolean {
    return o1 && o2 ? this.getCellTypeIdentifier(o1) === this.getCellTypeIdentifier(o2) : o1 === o2;
  }

  addCellTypeToCollectionIfMissing<Type extends Pick<ICellType, 'id'>>(
    cellTypeCollection: Type[],
    ...cellTypesToCheck: (Type | null | undefined)[]
  ): Type[] {
    const cellTypes: Type[] = cellTypesToCheck.filter(isPresent);
    if (cellTypes.length > 0) {
      const cellTypeCollectionIdentifiers = cellTypeCollection.map(cellTypeItem => this.getCellTypeIdentifier(cellTypeItem)!);
      const cellTypesToAdd = cellTypes.filter(cellTypeItem => {
        const cellTypeIdentifier = this.getCellTypeIdentifier(cellTypeItem);
        if (cellTypeCollectionIdentifiers.includes(cellTypeIdentifier)) {
          return false;
        }
        cellTypeCollectionIdentifiers.push(cellTypeIdentifier);
        return true;
      });
      return [...cellTypesToAdd, ...cellTypeCollection];
    }
    return cellTypeCollection;
  }
}
