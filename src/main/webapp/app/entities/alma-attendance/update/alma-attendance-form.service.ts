import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IAlmaAttendance, NewAlmaAttendance } from '../alma-attendance.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAlmaAttendance for edit and NewAlmaAttendanceFormGroupInput for create.
 */
type AlmaAttendanceFormGroupInput = IAlmaAttendance | PartialWithRequiredKeyOf<NewAlmaAttendance>;

type AlmaAttendanceFormDefaults = Pick<NewAlmaAttendance, 'id' | 'asistio'>;

type AlmaAttendanceFormGroupContent = {
  id: FormControl<IAlmaAttendance['id'] | NewAlmaAttendance['id']>;
  permiso: FormControl<IAlmaAttendance['permiso']>;
  asistio: FormControl<IAlmaAttendance['asistio']>;
  privilegio: FormControl<IAlmaAttendance['privilegio']>;
  almaHistory: FormControl<IAlmaAttendance['almaHistory']>;
  meetingMaster: FormControl<IAlmaAttendance['meetingMaster']>;
};

export type AlmaAttendanceFormGroup = FormGroup<AlmaAttendanceFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AlmaAttendanceFormService {
  createAlmaAttendanceFormGroup(almaAttendance: AlmaAttendanceFormGroupInput = { id: null }): AlmaAttendanceFormGroup {
    const almaAttendanceRawValue = {
      ...this.getFormDefaults(),
      ...almaAttendance,
    };
    return new FormGroup<AlmaAttendanceFormGroupContent>({
      id: new FormControl(
        { value: almaAttendanceRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      permiso: new FormControl(almaAttendanceRawValue.permiso),
      asistio: new FormControl(almaAttendanceRawValue.asistio),
      privilegio: new FormControl(almaAttendanceRawValue.privilegio),
      almaHistory: new FormControl(almaAttendanceRawValue.almaHistory),
      meetingMaster: new FormControl(almaAttendanceRawValue.meetingMaster),
    });
  }

  getAlmaAttendance(form: AlmaAttendanceFormGroup): IAlmaAttendance | NewAlmaAttendance {
    return form.getRawValue() as IAlmaAttendance | NewAlmaAttendance;
  }

  resetForm(form: AlmaAttendanceFormGroup, almaAttendance: AlmaAttendanceFormGroupInput): void {
    const almaAttendanceRawValue = { ...this.getFormDefaults(), ...almaAttendance };
    form.reset(
      {
        ...almaAttendanceRawValue,
        id: { value: almaAttendanceRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): AlmaAttendanceFormDefaults {
    return {
      id: null,
      asistio: false,
    };
  }
}
