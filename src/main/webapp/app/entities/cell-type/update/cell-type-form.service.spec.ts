import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../cell-type.test-samples';

import { CellTypeFormService } from './cell-type-form.service';

describe('CellType Form Service', () => {
  let service: CellTypeFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(CellTypeFormService);
  });

  describe('Service methods', () => {
    describe('createCellTypeFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createCellTypeFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });

      it('passing ICellType should create a new form with FormGroup', () => {
        const formGroup = service.createCellTypeFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
          }),
        );
      });
    });

    describe('getCellType', () => {
      it('should return NewCellType for default CellType initial value', () => {
        const formGroup = service.createCellTypeFormGroup(sampleWithNewData);

        const cellType = service.getCellType(formGroup) as any;

        expect(cellType).toMatchObject(sampleWithNewData);
      });

      it('should return NewCellType for empty CellType initial value', () => {
        const formGroup = service.createCellTypeFormGroup();

        const cellType = service.getCellType(formGroup) as any;

        expect(cellType).toMatchObject({});
      });

      it('should return ICellType', () => {
        const formGroup = service.createCellTypeFormGroup(sampleWithRequiredData);

        const cellType = service.getCellType(formGroup) as any;

        expect(cellType).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing ICellType should not enable id FormControl', () => {
        const formGroup = service.createCellTypeFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewCellType should disable id FormControl', () => {
        const formGroup = service.createCellTypeFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
