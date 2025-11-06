import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IAlmaHistory } from 'app/entities/alma-history/alma-history.model';
import { AlmaHistoryService } from 'app/entities/alma-history/service/alma-history.service';
import { IMeetingMaster } from 'app/entities/meeting-master/meeting-master.model';
import { MeetingMasterService } from 'app/entities/meeting-master/service/meeting-master.service';
import { AlmaAttendanceService } from '../service/alma-attendance.service';
import { IAlmaAttendance } from '../alma-attendance.model';
import { AlmaAttendanceFormService, AlmaAttendanceFormGroup } from './alma-attendance-form.service';
import { AccountService } from 'app/core/auth/account.service';

@Component({
  standalone: true,
  selector: 'jhi-alma-attendance-update',
  templateUrl: './alma-attendance-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class AlmaAttendanceUpdateComponent implements OnInit {
  isSaving = false;
  almaAttendance: IAlmaAttendance | null = null;

  almaHistoriesSharedCollection: IAlmaHistory[] = [];
  meetingMastersSharedCollection: IMeetingMaster[] = [];

  editForm: AlmaAttendanceFormGroup = this.almaAttendanceFormService.createAlmaAttendanceFormGroup();

  constructor(
    protected almaAttendanceService: AlmaAttendanceService,
    protected almaAttendanceFormService: AlmaAttendanceFormService,
    protected almaHistoryService: AlmaHistoryService,
    protected meetingMasterService: MeetingMasterService,
    protected activatedRoute: ActivatedRoute,
    protected accountService: AccountService,
  ) {}

  compareAlmaHistory = (o1: IAlmaHistory | null, o2: IAlmaHistory | null): boolean => this.almaHistoryService.compareAlmaHistory(o1, o2);

  compareMeetingMaster = (o1: IMeetingMaster | null, o2: IMeetingMaster | null): boolean =>
    this.meetingMasterService.compareMeetingMaster(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ almaAttendance }) => {
      this.almaAttendance = almaAttendance;
      if (almaAttendance) {
        this.updateForm(almaAttendance);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const almaAttendance = this.almaAttendanceFormService.getAlmaAttendance(this.editForm);
    if (almaAttendance.id !== null) {
      this.subscribeToSaveResponse(this.almaAttendanceService.update(almaAttendance));
    } else {
      this.subscribeToSaveResponse(this.almaAttendanceService.create(almaAttendance));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IAlmaAttendance>>): void {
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

  protected updateForm(almaAttendance: IAlmaAttendance): void {
    this.almaAttendance = almaAttendance;
    this.almaAttendanceFormService.resetForm(this.editForm, almaAttendance);

    this.almaHistoriesSharedCollection = this.almaHistoryService.addAlmaHistoryToCollectionIfMissing<IAlmaHistory>(
      this.almaHistoriesSharedCollection,
      almaAttendance.almaHistory,
    );
    this.meetingMastersSharedCollection = this.meetingMasterService.addMeetingMasterToCollectionIfMissing<IMeetingMaster>(
      this.meetingMastersSharedCollection,
      almaAttendance.meetingMaster,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.accountService.identity().subscribe(account => {
      const userId = account?.id;
      const role = account?.authorities?.includes('ROLE_ADMIN') ? 'admin' : 'user';
      if (userId != null && role === 'user') {
        this.almaHistoryService
          .findByUser(userId)
          .pipe(
            map((res: HttpResponse<IAlmaHistory[]>) => res.body ?? []),
            map((almaHistories: IAlmaHistory[]) =>
              this.almaHistoryService.addAlmaHistoryToCollectionIfMissing(almaHistories, this.almaAttendance?.almaHistory),
            ),
          )
          .subscribe((almaHistories: IAlmaHistory[]) => (this.almaHistoriesSharedCollection = almaHistories));
      } else if (role === 'admin') {
        this.almaHistoryService
          .query()
          .pipe(map((res: HttpResponse<IAlmaHistory[]>) => res.body ?? []))
          .pipe(
            map((almaHistories: IAlmaHistory[]) =>
              this.almaHistoryService.addAlmaHistoryToCollectionIfMissing<IAlmaHistory>(almaHistories, this.almaAttendance?.almaHistory),
            ),
          )
          .subscribe((almaHistories: IAlmaHistory[]) => (this.almaHistoriesSharedCollection = almaHistories));
      }
    });

    // protected loadRelationshipsOptions(): void {
    // this.almaHistoryService
    //   .query()
    //   .pipe(map((res: HttpResponse<IAlmaHistory[]>) => res.body ?? []))
    //   .pipe(
    //     map((almaHistories: IAlmaHistory[]) =>
    //       this.almaHistoryService.addAlmaHistoryToCollectionIfMissing<IAlmaHistory>(almaHistories, this.almaAttendance?.almaHistory),
    //     ),
    //   )
    //   .subscribe((almaHistories: IAlmaHistory[]) => (this.almaHistoriesSharedCollection = almaHistories));

    this.meetingMasterService
      .query()
      .pipe(map((res: HttpResponse<IMeetingMaster[]>) => res.body ?? []))
      .pipe(
        map((meetingMasters: IMeetingMaster[]) =>
          this.meetingMasterService.addMeetingMasterToCollectionIfMissing<IMeetingMaster>(
            meetingMasters,
            this.almaAttendance?.meetingMaster,
          ),
        ),
      )
      .subscribe((meetingMasters: IMeetingMaster[]) => (this.meetingMastersSharedCollection = meetingMasters));
  }
}
