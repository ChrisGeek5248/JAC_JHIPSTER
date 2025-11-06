import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IAlma, NewAlma } from '../alma.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IAlma for edit and NewAlmaFormGroupInput for create.
 */
type AlmaFormGroupInput = IAlma | PartialWithRequiredKeyOf<NewAlma>;

type AlmaFormDefaults = Pick<NewAlma, 'id'>;

type AlmaFormGroupContent = {
  id: FormControl<IAlma['id'] | NewAlma['id']>;
  name: FormControl<IAlma['name']>;
  email: FormControl<IAlma['email']>;
  phone: FormControl<IAlma['phone']>;
  department: FormControl<IAlma['department']>;
  municipality: FormControl<IAlma['municipality']>;
  colony: FormControl<IAlma['colony']>;
  description: FormControl<IAlma['description']>;
  foto: FormControl<IAlma['foto']>;
  fotoContentType: FormControl<IAlma['fotoContentType']>;
  blobformat: FormControl<IAlma['blobformat']>;
  datebirth: FormControl<IAlma['datebirth']>;
  social: FormControl<IAlma['social']>;
  document: FormControl<IAlma['document']>;
  ocupation: FormControl<IAlma['ocupation']>;
  memberSince: FormControl<IAlma['memberSince']>;
};

export type AlmaFormGroup = FormGroup<AlmaFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class AlmaFormService {
  createAlmaFormGroup(alma: AlmaFormGroupInput = { id: null }): AlmaFormGroup {
    const almaRawValue = {
      ...this.getFormDefaults(),
      ...alma,
    };
    return new FormGroup<AlmaFormGroupContent>({
      id: new FormControl(
        { value: almaRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      name: new FormControl(almaRawValue.name, {
        validators: [Validators.required],
      }),
      email: new FormControl(almaRawValue.email),
      phone: new FormControl(almaRawValue.phone),
      department: new FormControl(almaRawValue.department),
      municipality: new FormControl(almaRawValue.municipality),
      colony: new FormControl(almaRawValue.colony),
      description: new FormControl(almaRawValue.description),
      foto: new FormControl(almaRawValue.foto),
      fotoContentType: new FormControl(almaRawValue.fotoContentType),
      blobformat: new FormControl(almaRawValue.blobformat),
      datebirth: new FormControl(almaRawValue.datebirth),
      social: new FormControl(almaRawValue.social),
      document: new FormControl(almaRawValue.document),
      ocupation: new FormControl(almaRawValue.ocupation),
      memberSince: new FormControl(almaRawValue.memberSince),
    });
  }

  getAlma(form: AlmaFormGroup): IAlma | NewAlma {
    return form.getRawValue() as IAlma | NewAlma;
  }

  resetForm(form: AlmaFormGroup, alma: AlmaFormGroupInput): void {
    const almaRawValue = { ...this.getFormDefaults(), ...alma };
    form.reset(
      {
        ...almaRawValue,
        id: { value: almaRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): AlmaFormDefaults {
    return {
      id: null,
    };
  }
}
