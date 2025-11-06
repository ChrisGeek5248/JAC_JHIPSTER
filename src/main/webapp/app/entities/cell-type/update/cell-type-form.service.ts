import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { ICellType, NewCellType } from '../cell-type.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts ICellType for edit and NewCellTypeFormGroupInput for create.
 */
type CellTypeFormGroupInput = ICellType | PartialWithRequiredKeyOf<NewCellType>;

type CellTypeFormDefaults = Pick<NewCellType, 'id'>;

type CellTypeFormGroupContent = {
  id: FormControl<ICellType['id'] | NewCellType['id']>;
  name: FormControl<ICellType['name']>;
};

export type CellTypeFormGroup = FormGroup<CellTypeFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class CellTypeFormService {
  createCellTypeFormGroup(cellType: CellTypeFormGroupInput = { id: null }): CellTypeFormGroup {
    const cellTypeRawValue = {
      ...this.getFormDefaults(),
      ...cellType,
    };
    return new FormGroup<CellTypeFormGroupContent>({
      id: new FormControl(
        { value: cellTypeRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      name: new FormControl(cellTypeRawValue.name, {
        validators: [Validators.required],
      }),
    });
  }

  getCellType(form: CellTypeFormGroup): ICellType | NewCellType {
    return form.getRawValue() as ICellType | NewCellType;
  }

  resetForm(form: CellTypeFormGroup, cellType: CellTypeFormGroupInput): void {
    const cellTypeRawValue = { ...this.getFormDefaults(), ...cellType };
    form.reset(
      {
        ...cellTypeRawValue,
        id: { value: cellTypeRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): CellTypeFormDefaults {
    return {
      id: null,
    };
  }
}
