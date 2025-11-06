import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { CellTypeService } from '../service/cell-type.service';
import { ICellType } from '../cell-type.model';
import { CellTypeFormService } from './cell-type-form.service';

import { CellTypeUpdateComponent } from './cell-type-update.component';

describe('CellType Management Update Component', () => {
  let comp: CellTypeUpdateComponent;
  let fixture: ComponentFixture<CellTypeUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let cellTypeFormService: CellTypeFormService;
  let cellTypeService: CellTypeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([]), CellTypeUpdateComponent],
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
      .overrideTemplate(CellTypeUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(CellTypeUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    cellTypeFormService = TestBed.inject(CellTypeFormService);
    cellTypeService = TestBed.inject(CellTypeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should update editForm', () => {
      const cellType: ICellType = { id: 456 };

      activatedRoute.data = of({ cellType });
      comp.ngOnInit();

      expect(comp.cellType).toEqual(cellType);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICellType>>();
      const cellType = { id: 123 };
      jest.spyOn(cellTypeFormService, 'getCellType').mockReturnValue(cellType);
      jest.spyOn(cellTypeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ cellType });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: cellType }));
      saveSubject.complete();

      // THEN
      expect(cellTypeFormService.getCellType).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(cellTypeService.update).toHaveBeenCalledWith(expect.objectContaining(cellType));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICellType>>();
      const cellType = { id: 123 };
      jest.spyOn(cellTypeFormService, 'getCellType').mockReturnValue({ id: null });
      jest.spyOn(cellTypeService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ cellType: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: cellType }));
      saveSubject.complete();

      // THEN
      expect(cellTypeFormService.getCellType).toHaveBeenCalled();
      expect(cellTypeService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICellType>>();
      const cellType = { id: 123 };
      jest.spyOn(cellTypeService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ cellType });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(cellTypeService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
