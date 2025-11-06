import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IAlma } from 'app/entities/alma/alma.model';
import { AlmaService } from 'app/entities/alma/service/alma.service';
import { ICell } from 'app/entities/cell/cell.model';
import { CellService } from 'app/entities/cell/service/cell.service';
import { IPrivilege } from 'app/entities/privilege/privilege.model';
import { PrivilegeService } from 'app/entities/privilege/service/privilege.service';
import { AlmaHistoryService } from '../service/alma-history.service';
import { IAlmaHistory } from '../alma-history.model';
import { AlmaHistoryFormService, AlmaHistoryFormGroup } from './alma-history-form.service';

@Component({
  standalone: true,
  selector: 'jhi-alma-history-update',
  templateUrl: './alma-history-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class AlmaHistoryUpdateComponent implements OnInit {
  isSaving = false;
  almaHistory: IAlmaHistory | null = null;

  almasSharedCollection: IAlma[] = [];
  cellsSharedCollection: ICell[] = [];
  privilegesSharedCollection: IPrivilege[] = [];

  editForm: AlmaHistoryFormGroup = this.almaHistoryFormService.createAlmaHistoryFormGroup();

  constructor(
    protected almaHistoryService: AlmaHistoryService,
    protected almaHistoryFormService: AlmaHistoryFormService,
    protected almaService: AlmaService,
    protected cellService: CellService,
    protected privilegeService: PrivilegeService,
    protected activatedRoute: ActivatedRoute,
  ) {}

  compareAlma = (o1: IAlma | null, o2: IAlma | null): boolean => this.almaService.compareAlma(o1, o2);

  compareCell = (o1: ICell | null, o2: ICell | null): boolean => this.cellService.compareCell(o1, o2);

  comparePrivilege = (o1: IPrivilege | null, o2: IPrivilege | null): boolean => this.privilegeService.comparePrivilege(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ almaHistory }) => {
      this.almaHistory = almaHistory;
      if (almaHistory) {
        this.updateForm(almaHistory);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const almaHistory = this.almaHistoryFormService.getAlmaHistory(this.editForm);
    if (almaHistory.id !== null) {
      this.subscribeToSaveResponse(this.almaHistoryService.update(almaHistory));
    } else {
      this.subscribeToSaveResponse(this.almaHistoryService.create(almaHistory));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IAlmaHistory>>): void {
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

  protected updateForm(almaHistory: IAlmaHistory): void {
    this.almaHistory = almaHistory;
    this.almaHistoryFormService.resetForm(this.editForm, almaHistory);

    this.almasSharedCollection = this.almaService.addAlmaToCollectionIfMissing<IAlma>(this.almasSharedCollection, almaHistory.alma);
    this.cellsSharedCollection = this.cellService.addCellToCollectionIfMissing<ICell>(this.cellsSharedCollection, almaHistory.cell);
    this.privilegesSharedCollection = this.privilegeService.addPrivilegeToCollectionIfMissing<IPrivilege>(
      this.privilegesSharedCollection,
      almaHistory.privilege,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.almaService
      .query()
      .pipe(map((res: HttpResponse<IAlma[]>) => res.body ?? []))
      .pipe(map((almas: IAlma[]) => this.almaService.addAlmaToCollectionIfMissing<IAlma>(almas, this.almaHistory?.alma)))
      .subscribe((almas: IAlma[]) => (this.almasSharedCollection = almas));

    this.cellService
      .query()
      .pipe(map((res: HttpResponse<ICell[]>) => res.body ?? []))
      .pipe(map((cells: ICell[]) => this.cellService.addCellToCollectionIfMissing<ICell>(cells, this.almaHistory?.cell)))
      .subscribe((cells: ICell[]) => (this.cellsSharedCollection = cells));

    this.privilegeService
      .query()
      .pipe(map((res: HttpResponse<IPrivilege[]>) => res.body ?? []))
      .pipe(
        map((privileges: IPrivilege[]) =>
          this.privilegeService.addPrivilegeToCollectionIfMissing<IPrivilege>(privileges, this.almaHistory?.privilege),
        ),
      )
      .subscribe((privileges: IPrivilege[]) => (this.privilegesSharedCollection = privileges));
  }
}
