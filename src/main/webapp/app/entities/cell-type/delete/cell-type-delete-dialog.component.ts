import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { ICellType } from '../cell-type.model';
import { CellTypeService } from '../service/cell-type.service';

@Component({
  standalone: true,
  templateUrl: './cell-type-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class CellTypeDeleteDialogComponent {
  cellType?: ICellType;

  constructor(
    protected cellTypeService: CellTypeService,
    protected activeModal: NgbActiveModal,
  ) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.cellTypeService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
