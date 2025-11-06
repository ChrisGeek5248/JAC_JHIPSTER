import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IAlma } from '../alma.model';
import { AlmaService } from '../service/alma.service';

@Component({
  standalone: true,
  templateUrl: './alma-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class AlmaDeleteDialogComponent {
  alma?: IAlma;

  constructor(
    protected almaService: AlmaService,
    protected activeModal: NgbActiveModal,
  ) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.almaService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
