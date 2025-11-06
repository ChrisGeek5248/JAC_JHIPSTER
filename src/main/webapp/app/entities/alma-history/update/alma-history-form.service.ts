import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IAlmaHistory, NewAlmaHistory } from '../alma-history.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAlmaHistory for edit and NewAlmaHistoryFormGroupInput for create.
 */
type AlmaHistoryFormGroupInput = IAlmaHistory | PartialWithRequiredKeyOf<NewAlmaHistory>;

type AlmaHistoryFormDefaults = Pick<NewAlmaHistory, 'id'>;

type AlmaHistoryFormGroupContent = {
  id: FormControl<IAlmaHistory['id'] | NewAlmaHistory['id']>;
  fecha: FormControl<IAlmaHistory['fecha']>;
  fechafin: FormControl<IAlmaHistory['fechafin']>;
  sector: FormControl<IAlmaHistory['sector']>;
  codigocelupaz: FormControl<IAlmaHistory['codigocelupaz']>;
  alma: FormControl<IAlmaHistory['alma']>;
  cell: FormControl<IAlmaHistory['cell']>;
  privilege: FormControl<IAlmaHistory['privilege']>;
};

export type AlmaHistoryFormGroup = FormGroup<AlmaHistoryFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AlmaHistoryFormService {
  createAlmaHistoryFormGroup(almaHistory: AlmaHistoryFormGroupInput = { id: null }): AlmaHistoryFormGroup {
    const almaHistoryRawValue = {
      ...this.getFormDefaults(),
      ...almaHistory,
    };
    return new FormGroup<AlmaHistoryFormGroupContent>({
      id: new FormControl(
        { value: almaHistoryRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      fecha: new FormControl(almaHistoryRawValue.fecha, {
        validators: [Validators.required],
      }),
      fechafin: new FormControl(almaHistoryRawValue.fechafin, {
        validators: [Validators.required],
      }),
      sector: new FormControl(almaHistoryRawValue.sector),
      codigocelupaz: new FormControl(almaHistoryRawValue.codigocelupaz),
      alma: new FormControl(almaHistoryRawValue.alma),
      cell: new FormControl(almaHistoryRawValue.cell),
      privilege: new FormControl(almaHistoryRawValue.privilege),
    });
  }

  getAlmaHistory(form: AlmaHistoryFormGroup): IAlmaHistory | NewAlmaHistory {
    return form.getRawValue() as IAlmaHistory | NewAlmaHistory;
  }

  resetForm(form: AlmaHistoryFormGroup, almaHistory: AlmaHistoryFormGroupInput): void {
    const almaHistoryRawValue = { ...this.getFormDefaults(), ...almaHistory };
    form.reset(
      {
        ...almaHistoryRawValue,
        id: { value: almaHistoryRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): AlmaHistoryFormDefaults {
    return {
      id: null,
    };
  }
}
