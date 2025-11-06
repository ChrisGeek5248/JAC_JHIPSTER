import { Component, OnInit, ElementRef } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { AlertError } from 'app/shared/alert/alert-error.model';
import { EventManager, EventWithContent } from 'app/core/util/event-manager.service';
import { DataUtils, FileLoadError } from 'app/core/util/data-util.service';
import { MeetingMasterService } from '../service/meeting-master.service';
import { IMeetingMaster } from '../meeting-master.model';
import { MeetingMasterFormService, MeetingMasterFormGroup } from './meeting-master-form.service';

@Component({
  standalone: true,
  selector: 'jhi-meeting-master-update',
  templateUrl: './meeting-master-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class MeetingMasterUpdateComponent implements OnInit {
  isSaving = false;
  meetingMaster: IMeetingMaster | null = null;

  editForm: MeetingMasterFormGroup = this.meetingMasterFormService.createMeetingMasterFormGroup();

  constructor(
    protected dataUtils: DataUtils,
    protected eventManager: EventManager,
    protected meetingMasterService: MeetingMasterService,
    protected meetingMasterFormService: MeetingMasterFormService,
    protected elementRef: ElementRef,
    protected activatedRoute: ActivatedRoute,
  ) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ meetingMaster }) => {
      this.meetingMaster = meetingMaster;
      if (meetingMaster) {
        this.updateForm(meetingMaster);
      }
    });
  }

  byteSize(base64String: string): string {
    return this.dataUtils.byteSize(base64String);
  }

  openFile(base64String: string, contentType: string | null | undefined): void {
    this.dataUtils.openFile(base64String, contentType);
  }

  setFileData(event: Event, field: string, isImage: boolean): void {
    this.dataUtils.loadFileToForm(event, this.editForm, field, isImage).subscribe({
      error: (err: FileLoadError) =>
        this.eventManager.broadcast(new EventWithContent<AlertError>('jacApp.error', { ...err, key: 'error.file.' + err.key })),
    });
  }

  clearInputImage(field: string, fieldContentType: string, idInput: string): void {
    this.editForm.patchValue({
      [field]: null,
      [fieldContentType]: null,
    });
    if (idInput && this.elementRef.nativeElement.querySelector('#' + idInput)) {
      this.elementRef.nativeElement.querySelector('#' + idInput).value = null;
    }
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const meetingMaster = this.meetingMasterFormService.getMeetingMaster(this.editForm);
    if (meetingMaster.id !== null) {
      this.subscribeToSaveResponse(this.meetingMasterService.update(meetingMaster));
    } else {
      this.subscribeToSaveResponse(this.meetingMasterService.create(meetingMaster));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IMeetingMaster>>): void {
    result.pipe(finalize(() => this.onSaveFinalize())).subscribe({
      next: () => this.onSaveSuccess(),
      error: () => this.onSaveError(),
    });
  }

  protected onSaveSuccess(): void {
    this.previousState();
  }

  protected onSaveError(): void {
    // Api for inheritance.
  }

  protected onSaveFinalize(): void {
    this.isSaving = false;
  }

  protected updateForm(meetingMaster: IMeetingMaster): void {
    this.meetingMaster = meetingMaster;
    this.meetingMasterFormService.resetForm(this.editForm, meetingMaster);
  }
}
