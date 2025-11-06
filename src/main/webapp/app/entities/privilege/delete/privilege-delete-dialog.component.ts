import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IPrivilege } from '../privilege.model';
import { PrivilegeService } from '../service/privilege.service';

@Component({
  standalone: true,
  templateUrl: './privilege-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class PrivilegeDeleteDialogComponent {
  privilege?: IPrivilege;

  constructor(
    protected privilegeService: PrivilegeService,
    protected activeModal: NgbActiveModal,
  ) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.privilegeService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
