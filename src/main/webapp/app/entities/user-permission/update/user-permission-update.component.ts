import { Component, OnInit } from '@angular/core';
import { HttpResponse } from '@angular/common/http';
import { ActivatedRoute } from '@angular/router';
import { Observable } from 'rxjs';
import { finalize, map } from 'rxjs/operators';

import SharedModule from 'app/shared/shared.module';
import { FormsModule, ReactiveFormsModule } from '@angular/forms';

import { IUser } from 'app/entities/user/user.model';
import { UserService } from 'app/entities/user/user.service';
import { IUserPermission } from '../user-permission.model';
import { UserPermissionService } from '../service/user-permission.service';
import { UserPermissionFormService, UserPermissionFormGroup } from './user-permission-form.service';

@Component({
  standalone: true,
  selector: 'jhi-user-permission-update',
  templateUrl: './user-permission-update.component.html',
  imports: [SharedModule, FormsModule, ReactiveFormsModule],
})
export class UserPermissionUpdateComponent implements OnInit {
  isSaving = false;
  userPermission: IUserPermission | null = null;

  usersSharedCollection: IUser[] = [];

  editForm: UserPermissionFormGroup = this.userPermissionFormService.createUserPermissionFormGroup();

  constructor(
    protected userPermissionService: UserPermissionService,
    protected userPermissionFormService: UserPermissionFormService,
    protected userService: UserService,
    protected activatedRoute: ActivatedRoute,
  ) {}

  compareUser = (o1: IUser | null, o2: IUser | null): boolean => this.userService.compareUser(o1, o2);

  ngOnInit(): void {
    this.activatedRoute.data.subscribe(({ userPermission }) => {
      this.userPermission = userPermission;
      if (userPermission) {
        this.updateForm(userPermission);
      }

      this.loadRelationshipsOptions();
    });
  }

  previousState(): void {
    window.history.back();
  }

  save(): void {
    this.isSaving = true;
    const userPermission = this.userPermissionFormService.getUserPermission(this.editForm);
    if (userPermission.id !== null) {
      this.subscribeToSaveResponse(this.userPermissionService.update(userPermission));
    } else {
      this.subscribeToSaveResponse(this.userPermissionService.create(userPermission));
    }
  }

  protected subscribeToSaveResponse(result: Observable<HttpResponse<IUserPermission>>): void {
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

  protected updateForm(userPermission: IUserPermission): void {
    this.userPermission = userPermission;
    this.userPermissionFormService.resetForm(this.editForm, userPermission);

    this.usersSharedCollection = this.userService.addUserToCollectionIfMissing<IUser>(this.usersSharedCollection, userPermission.user);
  }

  protected loadRelationshipsOptions(): void {
    this.userService
      .query()
      .pipe(map((res: HttpResponse<IUser[]>) => res.body ?? []))
      .pipe(map((users: IUser[]) => this.userService.addUserToCollectionIfMissing<IUser>(users, this.userPermission?.user)))
      .subscribe((users: IUser[]) => (this.usersSharedCollection = users));
  }
}
