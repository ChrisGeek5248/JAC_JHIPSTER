import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { ICellType } from '../cell-type.model';
import { CellTypeService } from '../service/cell-type.service';
import { CellTypeFormService, CellTypeFormGroup } from './cell-type-form.service';

@Component({
  standalone: true,
  selector: 'jhi-cell-type-update',
  templateUrl: './cell-type-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class CellTypeUpdateComponent implements OnInit {
  isSaving = false;
  cellType: ICellType | null = null;

  editForm: CellTypeFormGroup = this.cellTypeFormService.createCellTypeFormGroup();

  constructor(
    protected cellTypeService: CellTypeService,
    protected cellTypeFormService: CellTypeFormService,
    protected activatedRoute: ActivatedRoute,
  ) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ cellType }) => {
      this.cellType = cellType;
      if (cellType) {
        this.updateForm(cellType);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const cellType = this.cellTypeFormService.getCellType(this.editForm);
    if (cellType.id !== null) {
      this.subscribeToSaveResponse(this.cellTypeService.update(cellType));
    } else {
      this.subscribeToSaveResponse(this.cellTypeService.create(cellType));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<ICellType>>): void {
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

  protected updateForm(cellType: ICellType): void {
    this.cellType = cellType;
    this.cellTypeFormService.resetForm(this.editForm, cellType);
  }
}
