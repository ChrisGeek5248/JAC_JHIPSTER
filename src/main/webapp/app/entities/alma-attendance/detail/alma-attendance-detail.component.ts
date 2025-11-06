import { Component, Input } from '@angular/core';
import { ActivatedRoute, RouterModule } from '@angular/router';

import SharedModule from 'app/shared/shared.module';
import { DurationPipe, FormatMediumDatetimePipe, FormatMediumDatePipe } from 'app/shared/date';
import { IAlmaAttendance } from '../alma-attendance.model';

@Component({
  standalone: true,
  selector: 'jhi-alma-attendance-detail',
  templateUrl: './alma-attendance-detail.component.html',
  imports: [SharedModule, RouterModule, DurationPipe, FormatMediumDatetimePipe, FormatMediumDatePipe],
})
export class AlmaAttendanceDetailComponent {
  @Input() almaAttendance: IAlmaAttendance | null = null;

  constructor(protected activatedRoute: ActivatedRoute) {}

  previousState(): void {
    window.history.back();
  }
}
