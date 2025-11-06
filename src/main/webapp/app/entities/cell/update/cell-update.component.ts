import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ICellType } from 'app/entities/cell-type/cell-type.model';
import { CellTypeService } from 'app/entities/cell-type/service/cell-type.service';
import { ICell } from '../cell.model';
import { CellService } from '../service/cell.service';
import { CellFormService, CellFormGroup } from './cell-form.service';

@Component({
  standalone: true,
  selector: 'jhi-cell-update',
  templateUrl: './cell-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class CellUpdateComponent implements OnInit {
  isSaving = false;
  cell: ICell | null = null;

  cellTypesSharedCollection: ICellType[] = [];

  editForm: CellFormGroup = this.cellFormService.createCellFormGroup();

  constructor(
    protected cellService: CellService,
    protected cellFormService: CellFormService,
    protected cellTypeService: CellTypeService,
    protected activatedRoute: ActivatedRoute,
  ) {}

  compareCellType = (o1: ICellType | null, o2: ICellType | null): boolean => this.cellTypeService.compareCellType(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ cell }) => {
      this.cell = cell;
      if (cell) {
        this.updateForm(cell);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const cell = this.cellFormService.getCell(this.editForm);
    if (cell.id !== null) {
      this.subscribeToSaveResponse(this.cellService.update(cell));
    } else {
      this.subscribeToSaveResponse(this.cellService.create(cell));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ICell>>): void {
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

  protected updateForm(cell: ICell): void {
    this.cell = cell;
    this.cellFormService.resetForm(this.editForm, cell);

    this.cellTypesSharedCollection = this.cellTypeService.addCellTypeToCollectionIfMissing<ICellType>(
      this.cellTypesSharedCollection,
      cell.cellType,
    );
  }

  protected loadRelationshipsOptions(): void {
    this.cellTypeService
      .query()
      .pipe(map((res: HttpResponse<ICellType[]>) => res.body ?? []))
      .pipe(
        map((cellTypes: ICellType[]) => this.cellTypeService.addCellTypeToCollectionIfMissing<ICellType>(cellTypes, this.cell?.cellType)),
      )
      .subscribe((cellTypes: ICellType[]) => (this.cellTypesSharedCollection = cellTypes));
  }
}
