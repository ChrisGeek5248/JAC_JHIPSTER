import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IMaintenanceUser, NewMaintenanceUser } from '../maintenance-user.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IMaintenanceUser for edit and NewMaintenanceUserFormGroupInput for create.
 */
type MaintenanceUserFormGroupInput = IMaintenanceUser | PartialWithRequiredKeyOf<NewMaintenanceUser>;

type MaintenanceUserFormDefaults = Pick<NewMaintenanceUser, 'id'>;

type MaintenanceUserFormGroupContent = {
  id: FormControl<IMaintenanceUser['id'] | NewMaintenanceUser['id']>;
  login: FormControl<IMaintenanceUser['login']>;
  codigocelupaz: FormControl<IMaintenanceUser['codigocelupaz']>;
};

export type MaintenanceUserFormGroup = FormGroup<MaintenanceUserFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class MaintenanceUserFormService {
  createMaintenanceUserFormGroup(maintenanceUser: MaintenanceUserFormGroupInput = { id: null }): MaintenanceUserFormGroup {
    const maintenanceUserRawValue = {
      ...this.getFormDefaults(),
      ...maintenanceUser,
    };
    return new FormGroup<MaintenanceUserFormGroupContent>({
      id: new FormControl(
        { value: maintenanceUserRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      login: new FormControl(maintenanceUserRawValue.login, {
        validators: [Validators.required],
      }),
      codigocelupaz: new FormControl(maintenanceUserRawValue.codigocelupaz, {
        validators: [Validators.required],
      }),
    });
  }

  getMaintenanceUser(form: MaintenanceUserFormGroup): IMaintenanceUser | NewMaintenanceUser {
    return form.getRawValue() as IMaintenanceUser | NewMaintenanceUser;
  }

  resetForm(form: MaintenanceUserFormGroup, maintenanceUser: MaintenanceUserFormGroupInput): void {
    const maintenanceUserRawValue = { ...this.getFormDefaults(), ...maintenanceUser };
    form.reset(
      {
        ...maintenanceUserRawValue,
        id: { value: maintenanceUserRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): MaintenanceUserFormDefaults {
    return {
      id: null,
    };
  }
}
