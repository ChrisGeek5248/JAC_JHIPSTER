import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../alma-history.test-samples';

import { AlmaHistoryFormService } from './alma-history-form.service';

describe('AlmaHistory Form Service', () => {
  let service: AlmaHistoryFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AlmaHistoryFormService);
  });

  describe('Service methods', () => {
    describe('createAlmaHistoryFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAlmaHistoryFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            fecha: expect.any(Object),
            fechafin: expect.any(Object),
            sector: expect.any(Object),
            codigocelupaz: expect.any(Object),
            alma: expect.any(Object),
            cell: expect.any(Object),
            privilege: expect.any(Object),
          }),
        );
      });

      it('passing IAlmaHistory should create a new form with FormGroup', () => {
        const formGroup = service.createAlmaHistoryFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            fecha: expect.any(Object),
            fechafin: expect.any(Object),
            sector: expect.any(Object),
            codigocelupaz: expect.any(Object),
            alma: expect.any(Object),
            cell: expect.any(Object),
            privilege: expect.any(Object),
          }),
        );
      });
    });

    describe('getAlmaHistory', () => {
      it('should return NewAlmaHistory for default AlmaHistory initial value', () => {
        const formGroup = service.createAlmaHistoryFormGroup(sampleWithNewData);

        const almaHistory = service.getAlmaHistory(formGroup) as any;

        expect(almaHistory).toMatchObject(sampleWithNewData);
      });

      it('should return NewAlmaHistory for empty AlmaHistory initial value', () => {
        const formGroup = service.createAlmaHistoryFormGroup();

        const almaHistory = service.getAlmaHistory(formGroup) as any;

        expect(almaHistory).toMatchObject({});
      });

      it('should return IAlmaHistory', () => {
        const formGroup = service.createAlmaHistoryFormGroup(sampleWithRequiredData);

        const almaHistory = service.getAlmaHistory(formGroup) as any;

        expect(almaHistory).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAlmaHistory should not enable id FormControl', () => {
        const formGroup = service.createAlmaHistoryFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAlmaHistory should disable id FormControl', () => {
        const formGroup = service.createAlmaHistoryFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
