import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { MeetingMasterService } from '../service/meeting-master.service';
import { IMeetingMaster } from '../meeting-master.model';
import { MeetingMasterFormService } from './meeting-master-form.service';

import { MeetingMasterUpdateComponent } from './meeting-master-update.component';

describe('MeetingMaster Management Update Component', () => {
  let comp: MeetingMasterUpdateComponent;
  let fixture: ComponentFixture<MeetingMasterUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let meetingMasterFormService: MeetingMasterFormService;
  let meetingMasterService: MeetingMasterService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([]), MeetingMasterUpdateComponent],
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
      .overrideTemplate(MeetingMasterUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(MeetingMasterUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    meetingMasterFormService = TestBed.inject(MeetingMasterFormService);
    meetingMasterService = TestBed.inject(MeetingMasterService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should update editForm', () => {
      const meetingMaster: IMeetingMaster = { id: 456 };

      activatedRoute.data = of({ meetingMaster });
      comp.ngOnInit();

      expect(comp.meetingMaster).toEqual(meetingMaster);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IMeetingMaster>>();
      const meetingMaster = { id: 123 };
      jest.spyOn(meetingMasterFormService, 'getMeetingMaster').mockReturnValue(meetingMaster);
      jest.spyOn(meetingMasterService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ meetingMaster });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: meetingMaster }));
      saveSubject.complete();

      // THEN
      expect(meetingMasterFormService.getMeetingMaster).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(meetingMasterService.update).toHaveBeenCalledWith(expect.objectContaining(meetingMaster));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IMeetingMaster>>();
      const meetingMaster = { id: 123 };
      jest.spyOn(meetingMasterFormService, 'getMeetingMaster').mockReturnValue({ id: null });
      jest.spyOn(meetingMasterService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ meetingMaster: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: meetingMaster }));
      saveSubject.complete();

      // THEN
      expect(meetingMasterFormService.getMeetingMaster).toHaveBeenCalled();
      expect(meetingMasterService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IMeetingMaster>>();
      const meetingMaster = { id: 123 };
      jest.spyOn(meetingMasterService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ meetingMaster });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(meetingMasterService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
