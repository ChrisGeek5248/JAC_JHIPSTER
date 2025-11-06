import { Injectable } from '@angular/core';
import { FormGroup, FormControl, Validators } from '@angular/forms';

import { IMeetingMaster, NewMeetingMaster } from '../meeting-master.model';

/**
 * A partial Type with required key is used as form input.
 */
type PartialWithRequiredKeyOf<T extends { id: unknown }> = Partial<Omit<T, 'id'>> & { id: T['id'] };

/**
 * Type for createFormGroup and resetForm argument.
 * It accepts IMeetingMaster for edit and NewMeetingMasterFormGroupInput for create.
 */
type MeetingMasterFormGroupInput = IMeetingMaster | PartialWithRequiredKeyOf<NewMeetingMaster>;

type MeetingMasterFormDefaults = Pick<NewMeetingMaster, 'id' | 'visitacor' | 'visitatu' | 'realizada' | 'evento'>;

type MeetingMasterFormGroupContent = {
  id: FormControl<IMeetingMaster['id'] | NewMeetingMaster['id']>;
  datemeeting: FormControl<IMeetingMaster['datemeeting']>;
  ofrenda: FormControl<IMeetingMaster['ofrenda']>;
  visitacor: FormControl<IMeetingMaster['visitacor']>;
  visitatu: FormControl<IMeetingMaster['visitatu']>;
  realizada: FormControl<IMeetingMaster['realizada']>;
  note: FormControl<IMeetingMaster['note']>;
  doneby: FormControl<IMeetingMaster['doneby']>;
  foto: FormControl<IMeetingMaster['foto']>;
  fotoContentType: FormControl<IMeetingMaster['fotoContentType']>;
  evento: FormControl<IMeetingMaster['evento']>;
  tema: FormControl<IMeetingMaster['tema']>;
};

export type MeetingMasterFormGroup = FormGroup<MeetingMasterFormGroupContent>;

@Injectable({ providedIn: 'root' })
export class MeetingMasterFormService {
  createMeetingMasterFormGroup(meetingMaster: MeetingMasterFormGroupInput = { id: null }): MeetingMasterFormGroup {
    const meetingMasterRawValue = {
      ...this.getFormDefaults(),
      ...meetingMaster,
    };
    return new FormGroup<MeetingMasterFormGroupContent>({
      id: new FormControl(
        { value: meetingMasterRawValue.id, disabled: true },
        {
          nonNullable: true,
          validators: [Validators.required],
        },
      ),
      datemeeting: new FormControl(meetingMasterRawValue.datemeeting, {
        validators: [Validators.required],
      }),
      ofrenda: new FormControl(meetingMasterRawValue.ofrenda),
      visitacor: new FormControl(meetingMasterRawValue.visitacor),
      visitatu: new FormControl(meetingMasterRawValue.visitatu),
      realizada: new FormControl(meetingMasterRawValue.realizada),
      note: new FormControl(meetingMasterRawValue.note),
      doneby: new FormControl(meetingMasterRawValue.doneby),
      foto: new FormControl(meetingMasterRawValue.foto),
      fotoContentType: new FormControl(meetingMasterRawValue.fotoContentType),
      evento: new FormControl(meetingMasterRawValue.evento),
      tema: new FormControl(meetingMasterRawValue.tema),
    });
  }

  getMeetingMaster(form: MeetingMasterFormGroup): IMeetingMaster | NewMeetingMaster {
    return form.getRawValue() as IMeetingMaster | NewMeetingMaster;
  }

  resetForm(form: MeetingMasterFormGroup, meetingMaster: MeetingMasterFormGroupInput): void {
    const meetingMasterRawValue = { ...this.getFormDefaults(), ...meetingMaster };
    form.reset(
      {
        ...meetingMasterRawValue,
        id: { value: meetingMasterRawValue.id, disabled: true },
      } as any /* cast to workaround https://github.com/angular/angular/issues/46458 */,
    );
  }

  private getFormDefaults(): MeetingMasterFormDefaults {
    return {
      id: null,
      visitacor: false,
      visitatu: false,
      realizada: false,
      evento: false,
    };
  }
}
