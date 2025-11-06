import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { IAlmaHistory } from 'app/entities/alma-history/alma-history.model';
import { AlmaHistoryService } from 'app/entities/alma-history/service/alma-history.service';
import { IMeetingMaster } from 'app/entities/meeting-master/meeting-master.model';
import { MeetingMasterService } from 'app/entities/meeting-master/service/meeting-master.service';
import { IAlmaAttendance } from '../alma-attendance.model';
import { AlmaAttendanceService } from '../service/alma-attendance.service';
import { AlmaAttendanceFormService } from './alma-attendance-form.service';

import { AlmaAttendanceUpdateComponent } from './alma-attendance-update.component';

describe('AlmaAttendance Management Update Component', () => {
  let comp: AlmaAttendanceUpdateComponent;
  let fixture: ComponentFixture<AlmaAttendanceUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let almaAttendanceFormService: AlmaAttendanceFormService;
  let almaAttendanceService: AlmaAttendanceService;
  let almaHistoryService: AlmaHistoryService;
  let meetingMasterService: MeetingMasterService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([]), AlmaAttendanceUpdateComponent],
      providers: [
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(AlmaAttendanceUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(AlmaAttendanceUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    almaAttendanceFormService = TestBed.inject(AlmaAttendanceFormService);
    almaAttendanceService = TestBed.inject(AlmaAttendanceService);
    almaHistoryService = TestBed.inject(AlmaHistoryService);
    meetingMasterService = TestBed.inject(MeetingMasterService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call AlmaHistory query and add missing value', () => {
      const almaAttendance: IAlmaAttendance = { id: 456 };
      const almaHistory: IAlmaHistory = { id: 32222 };
      almaAttendance.almaHistory = almaHistory;

      const almaHistoryCollection: IAlmaHistory[] = [{ id: 16753 }];
      //findall call
      //jest.spyOn(almaHistoryService, 'query').mockReturnValue(of(new HttpResponse({ body: almaHistoryCollection })));
      jest.spyOn(almaHistoryService, 'findByUser').mockReturnValue(of(new HttpResponse({ body: almaHistoryCollection })));
      const additionalAlmaHistories = [almaHistory];
      const expectedCollection: IAlmaHistory[] = [...additionalAlmaHistories, ...almaHistoryCollection];
      jest.spyOn(almaHistoryService, 'addAlmaHistoryToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ almaAttendance });
      comp.ngOnInit();

      // expect(almaHistoryService.query).toHaveBeenCalled(); //findall call
      expect(almaHistoryService.findByUser).toHaveBeenCalled();

      expect(almaHistoryService.addAlmaHistoryToCollectionIfMissing).toHaveBeenCalledWith(
        almaHistoryCollection,
        ...additionalAlmaHistories.map(expect.objectContaining),
      );
      expect(comp.almaHistoriesSharedCollection).toEqual(expectedCollection);
    });

    it('Should call MeetingMaster query and add missing value', () => {
      const almaAttendance: IAlmaAttendance = { id: 456 };
      const meetingMaster: IMeetingMaster = { id: 14986 };
      almaAttendance.meetingMaster = meetingMaster;

      const meetingMasterCollection: IMeetingMaster[] = [{ id: 25162 }];
      jest.spyOn(meetingMasterService, 'query').mockReturnValue(of(new HttpResponse({ body: meetingMasterCollection })));
      const additionalMeetingMasters = [meetingMaster];
      const expectedCollection: IMeetingMaster[] = [...additionalMeetingMasters, ...meetingMasterCollection];
      jest.spyOn(meetingMasterService, 'addMeetingMasterToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ almaAttendance });
      comp.ngOnInit();

      expect(meetingMasterService.query).toHaveBeenCalled();
      expect(meetingMasterService.addMeetingMasterToCollectionIfMissing).toHaveBeenCalledWith(
        meetingMasterCollection,
        ...additionalMeetingMasters.map(expect.objectContaining),
      );
      expect(comp.meetingMastersSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const almaAttendance: IAlmaAttendance = { id: 456 };
      const almaHistory: IAlmaHistory = { id: 12512 };
      almaAttendance.almaHistory = almaHistory;
      const meetingMaster: IMeetingMaster = { id: 14894 };
      almaAttendance.meetingMaster = meetingMaster;

      activatedRoute.data = of({ almaAttendance });
      comp.ngOnInit();

      expect(comp.almaHistoriesSharedCollection).toContain(almaHistory);
      expect(comp.meetingMastersSharedCollection).toContain(meetingMaster);
      expect(comp.almaAttendance).toEqual(almaAttendance);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAlmaAttendance>>();
      const almaAttendance = { id: 123 };
      jest.spyOn(almaAttendanceFormService, 'getAlmaAttendance').mockReturnValue(almaAttendance);
      jest.spyOn(almaAttendanceService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ almaAttendance });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: almaAttendance }));
      saveSubject.complete();

      // THEN
      expect(almaAttendanceFormService.getAlmaAttendance).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(almaAttendanceService.update).toHaveBeenCalledWith(expect.objectContaining(almaAttendance));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAlmaAttendance>>();
      const almaAttendance = { id: 123 };
      jest.spyOn(almaAttendanceFormService, 'getAlmaAttendance').mockReturnValue({ id: null });
      jest.spyOn(almaAttendanceService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ almaAttendance: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: almaAttendance }));
      saveSubject.complete();

      // THEN
      expect(almaAttendanceFormService.getAlmaAttendance).toHaveBeenCalled();
      expect(almaAttendanceService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAlmaAttendance>>();
      const almaAttendance = { id: 123 };
      jest.spyOn(almaAttendanceService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ almaAttendance });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(almaAttendanceService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareAlmaHistory', () => {
      it('Should forward to almaHistoryService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(almaHistoryService, 'compareAlmaHistory');
        comp.compareAlmaHistory(entity, entity2);
        expect(almaHistoryService.compareAlmaHistory).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareMeetingMaster', () => {
      it('Should forward to meetingMasterService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(meetingMasterService, 'compareMeetingMaster');
        comp.compareMeetingMaster(entity, entity2);
        expect(meetingMasterService.compareMeetingMaster).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
