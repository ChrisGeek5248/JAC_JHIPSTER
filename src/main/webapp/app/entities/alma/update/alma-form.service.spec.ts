import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../alma.test-samples';

import { AlmaFormService } from './alma-form.service';

describe('Alma Form Service', () => {
  let service: AlmaFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(AlmaFormService);
  });

  describe('Service methods', () => {
    describe('createAlmaFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createAlmaFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            department: expect.any(Object),
            municipality: expect.any(Object),
            colony: expect.any(Object),
            description: expect.any(Object),
            foto: expect.any(Object),
            blobformat: expect.any(Object),
            datebirth: expect.any(Object),
            social: expect.any(Object),
            document: expect.any(Object),
            ocupation: expect.any(Object),
            memberSince: expect.any(Object),
          }),
        );
      });

      it('passing IAlma should create a new form with FormGroup', () => {
        const formGroup = service.createAlmaFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            name: expect.any(Object),
            email: expect.any(Object),
            phone: expect.any(Object),
            department: expect.any(Object),
            municipality: expect.any(Object),
            colony: expect.any(Object),
            description: expect.any(Object),
            foto: expect.any(Object),
            blobformat: expect.any(Object),
            datebirth: expect.any(Object),
            social: expect.any(Object),
            document: expect.any(Object),
            ocupation: expect.any(Object),
            memberSince: expect.any(Object),
          }),
        );
      });
    });

    describe('getAlma', () => {
      it('should return NewAlma for default Alma initial value', () => {
        const formGroup = service.createAlmaFormGroup(sampleWithNewData);

        const alma = service.getAlma(formGroup) as any;

        expect(alma).toMatchObject(sampleWithNewData);
      });

      it('should return NewAlma for empty Alma initial value', () => {
        const formGroup = service.createAlmaFormGroup();

        const alma = service.getAlma(formGroup) as any;

        expect(alma).toMatchObject({});
      });

      it('should return IAlma', () => {
        const formGroup = service.createAlmaFormGroup(sampleWithRequiredData);

        const alma = service.getAlma(formGroup) as any;

        expect(alma).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IAlma should not enable id FormControl', () => {
        const formGroup = service.createAlmaFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewAlma should disable id FormControl', () => {
        const formGroup = service.createAlmaFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
