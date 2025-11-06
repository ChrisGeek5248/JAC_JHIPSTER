import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IMaintenanceUser } from '../maintenance-user.model';
import { MaintenanceUserService } from '../service/maintenance-user.service';
import { MaintenanceUserFormService, MaintenanceUserFormGroup } from './maintenance-user-form.service';

@Component({
  standalone: true,
  selector: 'jhi-maintenance-user-update',
  templateUrl: './maintenance-user-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class MaintenanceUserUpdateComponent implements OnInit {
  isSaving = false;
  maintenanceUser: IMaintenanceUser | null = null;

  editForm: MaintenanceUserFormGroup = this.maintenanceUserFormService.createMaintenanceUserFormGroup();

  constructor(
    protected maintenanceUserService: MaintenanceUserService,
    protected maintenanceUserFormService: MaintenanceUserFormService,
    protected activatedRoute: ActivatedRoute,
  ) {}

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ maintenanceUser }) => {
      this.maintenanceUser = maintenanceUser;
      if (maintenanceUser) {
        this.updateForm(maintenanceUser);
      }
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const maintenanceUser = this.maintenanceUserFormService.getMaintenanceUser(this.editForm);
    if (maintenanceUser.id !== null) {
      this.subscribeToSaveResponse(this.maintenanceUserService.update(maintenanceUser));
    } else {
      this.subscribeToSaveResponse(this.maintenanceUserService.create(maintenanceUser));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IMaintenanceUser>>): void {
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

  protected updateForm(maintenanceUser: IMaintenanceUser): void {
    this.maintenanceUser = maintenanceUser;
    this.maintenanceUserFormService.resetForm(this.editForm, maintenanceUser);
  }
}
