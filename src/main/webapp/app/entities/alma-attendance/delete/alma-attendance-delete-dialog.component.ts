import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IAlmaAttendance } from '../alma-attendance.model';
import { AlmaAttendanceService } from '../service/alma-attendance.service';

@Component({
  standalone: true,
  templateUrl: './alma-attendance-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class AlmaAttendanceDeleteDialogComponent {
  almaAttendance?: IAlmaAttendance;

  constructor(
    protected almaAttendanceService: AlmaAttendanceService,
    protected activeModal: NgbActiveModal,
  ) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.almaAttendanceService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
