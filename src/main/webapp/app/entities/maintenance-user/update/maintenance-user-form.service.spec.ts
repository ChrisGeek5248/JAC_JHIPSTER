import { TestBed } from '@angular/core/testing';

import { sampleWithRequiredData, sampleWithNewData } from '../maintenance-user.test-samples';

import { MaintenanceUserFormService } from './maintenance-user-form.service';

describe('MaintenanceUser Form Service', () => {
  let service: MaintenanceUserFormService;

  beforeEach(() => {
    TestBed.configureTestingModule({});
    service = TestBed.inject(MaintenanceUserFormService);
  });

  describe('Service methods', () => {
    describe('createMaintenanceUserFormGroup', () => {
      it('should create a new form with FormControl', () => {
        const formGroup = service.createMaintenanceUserFormGroup();

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            login: expect.any(Object),
            codigocelupaz: expect.any(Object),
          }),
        );
      });

      it('passing IMaintenanceUser should create a new form with FormGroup', () => {
        const formGroup = service.createMaintenanceUserFormGroup(sampleWithRequiredData);

        expect(formGroup.controls).toEqual(
          expect.objectContaining({
            id: expect.any(Object),
            login: expect.any(Object),
            codigocelupaz: expect.any(Object),
          }),
        );
      });
    });

    describe('getMaintenanceUser', () => {
      it('should return NewMaintenanceUser for default MaintenanceUser initial value', () => {
        const formGroup = service.createMaintenanceUserFormGroup(sampleWithNewData);

        const maintenanceUser = service.getMaintenanceUser(formGroup) as any;

        expect(maintenanceUser).toMatchObject(sampleWithNewData);
      });

      it('should return NewMaintenanceUser for empty MaintenanceUser initial value', () => {
        const formGroup = service.createMaintenanceUserFormGroup();

        const maintenanceUser = service.getMaintenanceUser(formGroup) as any;

        expect(maintenanceUser).toMatchObject({});
      });

      it('should return IMaintenanceUser', () => {
        const formGroup = service.createMaintenanceUserFormGroup(sampleWithRequiredData);

        const maintenanceUser = service.getMaintenanceUser(formGroup) as any;

        expect(maintenanceUser).toMatchObject(sampleWithRequiredData);
      });
    });

    describe('resetForm', () => {
      it('passing IMaintenanceUser should not enable id FormControl', () => {
        const formGroup = service.createMaintenanceUserFormGroup();
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, sampleWithRequiredData);

        expect(formGroup.controls.id.disabled).toBe(true);
      });

      it('passing NewMaintenanceUser should disable id FormControl', () => {
        const formGroup = service.createMaintenanceUserFormGroup(sampleWithRequiredData);
        expect(formGroup.controls.id.disabled).toBe(true);

        service.resetForm(formGroup, { id: null });

        expect(formGroup.controls.id.disabled).toBe(true);
      });
    });
  });
});
