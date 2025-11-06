import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IMaintenanceUser } from '../maintenance-user.model';
import { MaintenanceUserService } from '../service/maintenance-user.service';

@Component({
  standalone: true,
  templateUrl: './maintenance-user-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class MaintenanceUserDeleteDialogComponent {
  maintenanceUser?: IMaintenanceUser;

  constructor(
    protected maintenanceUserService: MaintenanceUserService,
    protected activeModal: NgbActiveModal,
  ) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.maintenanceUserService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
