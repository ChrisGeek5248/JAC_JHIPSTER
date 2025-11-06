import { Component } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import SharedModule from 'app/shared/shared.module';
import { ITEM_DELETED_EVENT } from 'app/config/navigation.constants';
import { IMeetingMaster } from '../meeting-master.model';
import { MeetingMasterService } from '../service/meeting-master.service';

@Component({
  standalone: true,
  templateUrl: './meeting-master-delete-dialog.component.html',
  imports: [SharedModule, FormsModule],
})
export class MeetingMasterDeleteDialogComponent {
  meetingMaster?: IMeetingMaster;

  constructor(
    protected meetingMasterService: MeetingMasterService,
    protected activeModal: NgbActiveModal,
  ) {}

  cancel(): void {
    this.activeModal.dismiss();
  }

  confirmDelete(id: number): void {
    this.meetingMasterService.delete(id).subscribe(() => {
      this.activeModal.close(ITEM_DELETED_EVENT);
    });
  }
}
