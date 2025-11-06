import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IAlmaHistory } from '../alma-history.model';
import { AlmaHistoryService } from '../service/alma-history.service';

@Component({
  standalone: true,
  templateUrl: './alma-history-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class AlmaHistoryDeleteDialogComponent {
  almaHistory?: IAlmaHistory;

  constructor(
    protected almaHistoryService: AlmaHistoryService,
    protected activeModal: NgbActiveModal,
  ) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.almaHistoryService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
