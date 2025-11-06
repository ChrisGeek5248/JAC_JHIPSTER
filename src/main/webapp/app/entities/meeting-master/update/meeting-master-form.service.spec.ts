import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../meeting-master.test-samples';

import { MeetingMasterFormService } from './meeting-master-form.service';

describe('MeetingMaster Form Service', () => {
  let service: MeetingMasterFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MeetingMasterFormService);
  });

  describe('Service methods', () => {
    describe('createMeetingMasterFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createMeetingMasterFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            datemeeting: expect.any(Object),
            ofrenda: expect.any(Object),
            visitacor: expect.any(Object),
            visitatu: expect.any(Object),
            realizada: expect.any(Object),
            note: expect.any(Object),
            doneby: expect.any(Object),
            foto: expect.any(Object),
            evento: expect.any(Object),
            tema: expect.any(Object),
          }),
        );
      });

      it('passing IMeetingMaster should create a new form with FormGroup', () => {
        const formGroup = service.createMeetingMasterFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            datemeeting: expect.any(Object),
            ofrenda: expect.any(Object),
            visitacor: expect.any(Object),
            visitatu: expect.any(Object),
            realizada: expect.any(Object),
            note: expect.any(Object),
            doneby: expect.any(Object),
            foto: expect.any(Object),
            evento: expect.any(Object),
            tema: expect.any(Object),
          }),
        );
      });
    });

    describe('getMeetingMaster', () => {
      it('should return NewMeetingMaster for default MeetingMaster initial value', () => {
        const formGroup = service.createMeetingMasterFormGroup(sampleWithNewData);

        const meetingMaster = service.getMeetingMaster(formGroup) as any;

        expect(meetingMaster).toMatchObject(sampleWithNewData);
      });

      it('should return NewMeetingMaster for empty MeetingMaster initial value', () => {
        const formGroup = service.createMeetingMasterFormGroup();

        const meetingMaster = service.getMeetingMaster(formGroup) as any;

        expect(meetingMaster).toMatchObject({});
      });

      it('should return IMeetingMaster', () => {
        const formGroup = service.createMeetingMasterFormGroup(sampleWithRequiredData);

        const meetingMaster = service.getMeetingMaster(formGroup) as any;

        expect(meetingMaster).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IMeetingMaster should not enable id FormControl', () => {
        const formGroup = service.createMeetingMasterFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewMeetingMaster should disable id FormControl', () => {
        const formGroup = service.createMeetingMasterFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
