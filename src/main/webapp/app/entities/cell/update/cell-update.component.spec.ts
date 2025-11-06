import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { ICellType } from 'app/entities/cell-type/cell-type.model';
import { CellTypeService } from 'app/entities/cell-type/service/cell-type.service';
import { CellService } from '../service/cell.service';
import { ICell } from '../cell.model';
import { CellFormService } from './cell-form.service';

import { CellUpdateComponent } from './cell-update.component';

describe('Cell Management Update Component', () => {
  let comp: CellUpdateComponent;
  let fixture: ComponentFixture<CellUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let cellFormService: CellFormService;
  let cellService: CellService;
  let cellTypeService: CellTypeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([]), CellUpdateComponent],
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
      .overrideTemplate(CellUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(CellUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    cellFormService = TestBed.inject(CellFormService);
    cellService = TestBed.inject(CellService);
    cellTypeService = TestBed.inject(CellTypeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call CellType query and add missing value', () => {
      const cell: ICell = { id: 456 };
      const cellType: ICellType = { id: 12620 };
      cell.cellType = cellType;

      const cellTypeCollection: ICellType[] = [{ id: 30301 }];
      jest.spyOn(cellTypeService, 'query').mockReturnValue(of(new HttpResponse({ body: cellTypeCollection })));
      const additionalCellTypes = [cellType];
      const expectedCollection: ICellType[] = [...additionalCellTypes, ...cellTypeCollection];
      jest.spyOn(cellTypeService, 'addCellTypeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ cell });
      comp.ngOnInit();

      expect(cellTypeService.query).toHaveBeenCalled();
      expect(cellTypeService.addCellTypeToCollectionIfMissing).toHaveBeenCalledWith(
        cellTypeCollection,
        ...additionalCellTypes.map(expect.objectContaining),
      );
      expect(comp.cellTypesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const cell: ICell = { id: 456 };
      const cellType: ICellType = { id: 2656 };
      cell.cellType = cellType;

      activatedRoute.data = of({ cell });
      comp.ngOnInit();

      expect(comp.cellTypesSharedCollection).toContain(cellType);
      expect(comp.cell).toEqual(cell);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICell>>();
      const cell = { id: 123 };
      jest.spyOn(cellFormService, 'getCell').mockReturnValue(cell);
      jest.spyOn(cellService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ cell });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: cell }));
      saveSubject.complete();

      // THEN
      expect(cellFormService.getCell).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(cellService.update).toHaveBeenCalledWith(expect.objectContaining(cell));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICell>>();
      const cell = { id: 123 };
      jest.spyOn(cellFormService, 'getCell').mockReturnValue({ id: null });
      jest.spyOn(cellService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ cell: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: cell }));
      saveSubject.complete();

      // THEN
      expect(cellFormService.getCell).toHaveBeenCalled();
      expect(cellService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<ICell>>();
      const cell = { id: 123 };
      jest.spyOn(cellService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ cell });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(cellService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareCellType', () => {
      it('Should forward to cellTypeService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(cellTypeService, 'compareCellType');
        comp.compareCellType(entity, entity2);
        expect(cellTypeService.compareCellType).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
