import { Injectable } from '@angular/core';
import { HttpClient, HttpResponse } from '@angular/common/http';
import { Observable } from 'rxjs';

import { map } from 'rxjs/operators';

import dayjs from 'dayjs/esm';

import { isPresent } from 'app/core/util/operators';
import { DATE_FORMAT } from 'app/config/input.constants';
import { ApplicationConfigService } from 'app/core/config/application-config.service';
import { createRequestOption } from 'app/core/request/request-util';
import { IMeetingMaster, NewMeetingMaster } from '../meeting-master.model';

export type PartialUpdateMeetingMaster = Partial<IMeetingMaster> & Pick<IMeetingMaster, 'id'>;

type RestOf<T extends IMeetingMaster | NewMeetingMaster> = Omit<T, 'datemeeting'> & {
  datemeeting?: string | null;
};

export type RestMeetingMaster = RestOf<IMeetingMaster>;

export type NewRestMeetingMaster = RestOf<NewMeetingMaster>;

export type PartialUpdateRestMeetingMaster = RestOf<PartialUpdateMeetingMaster>;

export type EntityResponseType = HttpResponse<IMeetingMaster>;
export type EntityArrayResponseType = HttpResponse<IMeetingMaster[]>;

@Injectable({ providedIn: 'root' })
export class MeetingMasterService {
  protected resourceUrl = this.applicationConfigService.getEndpointFor('api/meeting-masters');

  constructor(
    protected http: HttpClient,
    protected applicationConfigService: ApplicationConfigService,
  ) {}

  create(meetingMaster: NewMeetingMaster): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(meetingMaster);
    return this.http
      .post<RestMeetingMaster>(this.resourceUrl, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  update(meetingMaster: IMeetingMaster): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(meetingMaster);
    return this.http
      .put<RestMeetingMaster>(`${this.resourceUrl}/${this.getMeetingMasterIdentifier(meetingMaster)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  partialUpdate(meetingMaster: PartialUpdateMeetingMaster): Observable<EntityResponseType> {
    const copy = this.convertDateFromClient(meetingMaster);
    return this.http
      .patch<RestMeetingMaster>(`${this.resourceUrl}/${this.getMeetingMasterIdentifier(meetingMaster)}`, copy, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  find(id: number): Observable<EntityResponseType> {
    return this.http
      .get<RestMeetingMaster>(`${this.resourceUrl}/${id}`, { observe: 'response' })
      .pipe(map(res => this.convertResponseFromServer(res)));
  }

  query(req?: any): Observable<EntityArrayResponseType> {
    const options = createRequestOption(req);
    return this.http
      .get<RestMeetingMaster[]>(this.resourceUrl, { params: options, observe: 'response' })
      .pipe(map(res => this.convertResponseArrayFromServer(res)));
  }

  delete(id: number): Observable<HttpResponse<{}>> {
    return this.http.delete(`${this.resourceUrl}/${id}`, { observe: 'response' });
  }

  getMeetingMasterIdentifier(meetingMaster: Pick<IMeetingMaster, 'id'>): number {
    return meetingMaster.id;
  }

  compareMeetingMaster(o1: Pick<IMeetingMaster, 'id'> | null, o2: Pick<IMeetingMaster, 'id'> | null): boolean {
    return o1 && o2 ? this.getMeetingMasterIdentifier(o1) === this.getMeetingMasterIdentifier(o2) : o1 === o2;
  }

  addMeetingMasterToCollectionIfMissing<Type extends Pick<IMeetingMaster, 'id'>>(
    meetingMasterCollection: Type[],
    ...meetingMastersToCheck: (Type | null | undefined)[]
  ): Type[] {
    const meetingMasters: Type[] = meetingMastersToCheck.filter(isPresent);
    if (meetingMasters.length > 0) {
      const meetingMasterCollectionIdentifiers = meetingMasterCollection.map(
        meetingMasterItem => this.getMeetingMasterIdentifier(meetingMasterItem)!,
      );
      const meetingMastersToAdd = meetingMasters.filter(meetingMasterItem => {
        const meetingMasterIdentifier = this.getMeetingMasterIdentifier(meetingMasterItem);
        if (meetingMasterCollectionIdentifiers.includes(meetingMasterIdentifier)) {
          return false;
        }
        meetingMasterCollectionIdentifiers.push(meetingMasterIdentifier);
        return true;
      });
      return [...meetingMastersToAdd, ...meetingMasterCollection];
    }
    return meetingMasterCollection;
  }

  protected convertDateFromClient<T extends IMeetingMaster | NewMeetingMaster | PartialUpdateMeetingMaster>(meetingMaster: T): RestOf<T> {
    return {
      ...meetingMaster,
      datemeeting: meetingMaster.datemeeting?.format(DATE_FORMAT) ?? null,
    };
  }

  protected convertDateFromServer(restMeetingMaster: RestMeetingMaster): IMeetingMaster {
    return {
      ...restMeetingMaster,
      datemeeting: restMeetingMaster.datemeeting ? dayjs(restMeetingMaster.datemeeting) : undefined,
    };
  }

  protected convertResponseFromServer(res: HttpResponse<RestMeetingMaster>): HttpResponse<IMeetingMaster> {
    return res.clone({
      body: res.body ? this.convertDateFromServer(res.body) : null,
    });
  }

  protected convertResponseArrayFromServer(res: HttpResponse<RestMeetingMaster[]>): HttpResponse<IMeetingMaster[]> {
    return res.clone({
      body: res.body ? res.body.map(item => this.convertDateFromServer(item)) : null,
    });
  }
}
