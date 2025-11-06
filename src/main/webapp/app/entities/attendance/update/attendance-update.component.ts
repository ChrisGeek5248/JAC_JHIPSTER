import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IMember } from 'app/entities/member/member.model';
import { MemberService } from 'app/entities/member/service/member.service';
import { IMeetingMaster } from 'app/entities/meeting-master/meeting-master.model';
import { MeetingMasterService } from 'app/entities/meeting-master/service/meeting-master.service';
import { AttendanceService } from '../service/attendance.service';
import { IAttendance } from '../attendance.model';
import { AttendanceFormService, AttendanceFormGroup } from './attendance-form.service';

@Component({
  standalone: true,
  selector: 'jhi-attendance-update',
  templateUrl: './attendance-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class AttendanceUpdateComponent implements OnInit {
  isSaving = false;
  attendance: IAttendance | null = null;

  membersSharedCollection: IMember[] = [];
  meetingMastersSharedCollection: IMeetingMaster[] = [];

  editForm: AttendanceFormGroup = this.attendanceFormService.createAttendanceFormGroup();

  constructor(
    protected attendanceService: AttendanceService,
    protected attendanceFormService: AttendanceFormService,
    protected memberService: MemberService,
    protected meetingMasterService: MeetingMasterService,
    protected activatedRoute: ActivatedRoute,
  ) {}

  compareMember = (o1: IMember | null, o2: IMember | null): boolean => this.memberService.compareMember(o1, o2);

  compareMeetingMaster = (o1: IMeetingMaster | null, o2: IMeetingMaster | null): boolean =>
    this.meetingMasterService.compareMeetingMaster(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ attendance }) => {
      this.attendance = attendance;
      if (attendance) {
        this.updateForm(attendance);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const attendance = this.attendanceFormService.getAttendance(this.editForm);
    if (attendance.id !== null) {
      this.subscribeToSaveResponse(this.attendanceService.update(attendance));
    } else {
      this.subscribeToSaveResponse(this.attendanceService.create(attendance));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IAttendance>>): void {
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

  protected updateForm(attendance: IAttendance): void {
    this.attendance = attendance;
    this.attendanceFormService.resetForm(this.editForm, attendance);

    this.membersSharedCollection = this.memberService.addMemberToCollectionIfMissing<IMember>(
      this.membersSharedCollection,
      attendance.member,
    );
    this.meetingMastersSharedCollection = this.meetingMasterService.addMeetingMasterToCollectionIfMissing<IMeetingMaster>(
      this.meetingMastersSharedCollection,
      attendance.meetingMaster,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.memberService
      .query()
      .pipe(map((res: HttpResponse<IMember[]>) => res.body ?? []))
      .pipe(map((members: IMember[]) => this.memberService.addMemberToCollectionIfMissing<IMember>(members, this.attendance?.member)))
      .subscribe((members: IMember[]) => (this.membersSharedCollection = members));

    this.meetingMasterService
      .query()
      .pipe(map((res: HttpResponse<IMeetingMaster[]>) => res.body ?? []))
      .pipe(
        map((meetingMasters: IMeetingMaster[]) =>
          this.meetingMasterService.addMeetingMasterToCollectionIfMissing<IMeetingMaster>(meetingMasters, this.attendance?.meetingMaster),
        ),
      )
      .subscribe((meetingMasters: IMeetingMaster[]) => (this.meetingMastersSharedCollection = meetingMasters));
  }
}
