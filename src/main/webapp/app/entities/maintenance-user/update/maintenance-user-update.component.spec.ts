import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { MaintenanceUserService } from '../service/maintenance-user.service';
import { IMaintenanceUser } from '../maintenance-user.model';
import { MaintenanceUserFormService } from './maintenance-user-form.service';

import { MaintenanceUserUpdateComponent } from './maintenance-user-update.component';

describe('MaintenanceUser Management Update Component', () => {
  let comp: MaintenanceUserUpdateComponent;
  let fixture: ComponentFixture<MaintenanceUserUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let maintenanceUserFormService: MaintenanceUserFormService;
  let maintenanceUserService: MaintenanceUserService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([]), MaintenanceUserUpdateComponent],
      providers: [
        FormBuilder,
        {
          provide: ActivatedRoute,
          useValue: {
            params: from([{}]),
          },
        },
      ],
    })
      .overrideTemplate(MaintenanceUserUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(MaintenanceUserUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    maintenanceUserFormService = TestBed.inject(MaintenanceUserFormService);
    maintenanceUserService = TestBed.inject(MaintenanceUserService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should update editForm', () => {
      const maintenanceUser: IMaintenanceUser = { id: 456 };

      activatedRoute.data = of({ maintenanceUser });
      comp.ngOnInit();

      expect(comp.maintenanceUser).toEqual(maintenanceUser);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IMaintenanceUser>>();
      const maintenanceUser = { id: 123 };
      jest.spyOn(maintenanceUserFormService, 'getMaintenanceUser').mockReturnValue(maintenanceUser);
      jest.spyOn(maintenanceUserService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ maintenanceUser });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: maintenanceUser }));
      saveSubject.complete();

      // THEN
      expect(maintenanceUserFormService.getMaintenanceUser).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(maintenanceUserService.update).toHaveBeenCalledWith(expect.objectContaining(maintenanceUser));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IMaintenanceUser>>();
      const maintenanceUser = { id: 123 };
      jest.spyOn(maintenanceUserFormService, 'getMaintenanceUser').mockReturnValue({ id: null });
      jest.spyOn(maintenanceUserService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ maintenanceUser: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: maintenanceUser }));
      saveSubject.complete();

      // THEN
      expect(maintenanceUserFormService.getMaintenanceUser).toHaveBeenCalled();
      expect(maintenanceUserService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IMaintenanceUser>>();
      const maintenanceUser = { id: 123 };
      jest.spyOn(maintenanceUserService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ maintenanceUser });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(maintenanceUserService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
