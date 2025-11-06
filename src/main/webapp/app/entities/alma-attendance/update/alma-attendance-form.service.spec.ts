import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../alma-attendance.test-samples';

import { AlmaAttendanceFormService } from './alma-attendance-form.service';

describe('AlmaAttendance Form Service', () => {
  let service: AlmaAttendanceFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AlmaAttendanceFormService);
  });

  describe('Service methods', () => {
    describe('createAlmaAttendanceFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAlmaAttendanceFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            permiso: expect.any(Object),
            asistio: expect.any(Object),
            privilegio: expect.any(Object),
            almaHistory: expect.any(Object),
            meetingMaster: expect.any(Object),
          }),
        );
      });

      it('passing IAlmaAttendance should create a new form with FormGroup', () => {
        const formGroup = service.createAlmaAttendanceFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            permiso: expect.any(Object),
            asistio: expect.any(Object),
            privilegio: expect.any(Object),
            almaHistory: expect.any(Object),
            meetingMaster: expect.any(Object),
          }),
        );
      });
    });

    describe('getAlmaAttendance', () => {
      it('should return NewAlmaAttendance for default AlmaAttendance initial value', () => {
        const formGroup = service.createAlmaAttendanceFormGroup(sampleWithNewData);

        const almaAttendance = service.getAlmaAttendance(formGroup) as any;

        expect(almaAttendance).toMatchObject(sampleWithNewData);
      });

      it('should return NewAlmaAttendance for empty AlmaAttendance initial value', () => {
        const formGroup = service.createAlmaAttendanceFormGroup();

        const almaAttendance = service.getAlmaAttendance(formGroup) as any;

        expect(almaAttendance).toMatchObject({});
      });

      it('should return IAlmaAttendance', () => {
        const formGroup = service.createAlmaAttendanceFormGroup(sampleWithRequiredData);

        const almaAttendance = service.getAlmaAttendance(formGroup) as any;

        expect(almaAttendance).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAlmaAttendance should not enable id FormControl', () => {
        const formGroup = service.createAlmaAttendanceFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAlmaAttendance should disable id FormControl', () => {
        const formGroup = service.createAlmaAttendanceFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
