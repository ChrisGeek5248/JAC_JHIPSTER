import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IUserPermission } from '../user-permission.model';
import { UserPermissionService } from '../service/user-permission.service';

@Component({
  standalone: true,
  templateUrl: './user-permission-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class UserPermissionDeleteDialogComponent {
  userPermission?: IUserPermission;

  constructor(
    protected userPermissionService: UserPermissionService,
    protected activeModal: NgbActiveModal,
  ) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.userPermissionService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
