import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { IAlma } from 'app/entities/alma/alma.model';
import { AlmaService } from 'app/entities/alma/service/alma.service';
import { ICell } from 'app/entities/cell/cell.model';
import { CellService } from 'app/entities/cell/service/cell.service';
import { IPrivilege } from 'app/entities/privilege/privilege.model';
import { PrivilegeService } from 'app/entities/privilege/service/privilege.service';
import { IAlmaHistory } from '../alma-history.model';
import { AlmaHistoryService } from '../service/alma-history.service';
import { AlmaHistoryFormService } from './alma-history-form.service';

import { AlmaHistoryUpdateComponent } from './alma-history-update.component';

describe('AlmaHistory Management Update Component', () => {
  let comp: AlmaHistoryUpdateComponent;
  let fixture: ComponentFixture<AlmaHistoryUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let almaHistoryFormService: AlmaHistoryFormService;
  let almaHistoryService: AlmaHistoryService;
  let almaService: AlmaService;
  let cellService: CellService;
  let privilegeService: PrivilegeService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([]), AlmaHistoryUpdateComponent],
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
      .overrideTemplate(AlmaHistoryUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(AlmaHistoryUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    almaHistoryFormService = TestBed.inject(AlmaHistoryFormService);
    almaHistoryService = TestBed.inject(AlmaHistoryService);
    almaService = TestBed.inject(AlmaService);
    cellService = TestBed.inject(CellService);
    privilegeService = TestBed.inject(PrivilegeService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should call Alma query and add missing value', () => {
      const almaHistory: IAlmaHistory = { id: 456 };
      const alma: IAlma = { id: 24411 };
      almaHistory.alma = alma;

      const almaCollection: IAlma[] = [{ id: 13557 }];
      jest.spyOn(almaService, 'query').mockReturnValue(of(new HttpResponse({ body: almaCollection })));
      const additionalAlmas = [alma];
      const expectedCollection: IAlma[] = [...additionalAlmas, ...almaCollection];
      jest.spyOn(almaService, 'addAlmaToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ almaHistory });
      comp.ngOnInit();

      expect(almaService.query).toHaveBeenCalled();
      expect(almaService.addAlmaToCollectionIfMissing).toHaveBeenCalledWith(
        almaCollection,
        ...additionalAlmas.map(expect.objectContaining),
      );
      expect(comp.almasSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Cell query and add missing value', () => {
      const almaHistory: IAlmaHistory = { id: 456 };
      const cell: ICell = { id: 32366 };
      almaHistory.cell = cell;

      const cellCollection: ICell[] = [{ id: 21901 }];
      jest.spyOn(cellService, 'query').mockReturnValue(of(new HttpResponse({ body: cellCollection })));
      const additionalCells = [cell];
      const expectedCollection: ICell[] = [...additionalCells, ...cellCollection];
      jest.spyOn(cellService, 'addCellToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ almaHistory });
      comp.ngOnInit();

      expect(cellService.query).toHaveBeenCalled();
      expect(cellService.addCellToCollectionIfMissing).toHaveBeenCalledWith(
        cellCollection,
        ...additionalCells.map(expect.objectContaining),
      );
      expect(comp.cellsSharedCollection).toEqual(expectedCollection);
    });

    it('Should call Privilege query and add missing value', () => {
      const almaHistory: IAlmaHistory = { id: 456 };
      const privilege: IPrivilege = { id: 27081 };
      almaHistory.privilege = privilege;

      const privilegeCollection: IPrivilege[] = [{ id: 28319 }];
      jest.spyOn(privilegeService, 'query').mockReturnValue(of(new HttpResponse({ body: privilegeCollection })));
      const additionalPrivileges = [privilege];
      const expectedCollection: IPrivilege[] = [...additionalPrivileges, ...privilegeCollection];
      jest.spyOn(privilegeService, 'addPrivilegeToCollectionIfMissing').mockReturnValue(expectedCollection);

      activatedRoute.data = of({ almaHistory });
      comp.ngOnInit();

      expect(privilegeService.query).toHaveBeenCalled();
      expect(privilegeService.addPrivilegeToCollectionIfMissing).toHaveBeenCalledWith(
        privilegeCollection,
        ...additionalPrivileges.map(expect.objectContaining),
      );
      expect(comp.privilegesSharedCollection).toEqual(expectedCollection);
    });

    it('Should update editForm', () => {
      const almaHistory: IAlmaHistory = { id: 456 };
      const alma: IAlma = { id: 24197 };
      almaHistory.alma = alma;
      const cell: ICell = { id: 562 };
      almaHistory.cell = cell;
      const privilege: IPrivilege = { id: 19931 };
      almaHistory.privilege = privilege;

      activatedRoute.data = of({ almaHistory });
      comp.ngOnInit();

      expect(comp.almasSharedCollection).toContain(alma);
      expect(comp.cellsSharedCollection).toContain(cell);
      expect(comp.privilegesSharedCollection).toContain(privilege);
      expect(comp.almaHistory).toEqual(almaHistory);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAlmaHistory>>();
      const almaHistory = { id: 123 };
      jest.spyOn(almaHistoryFormService, 'getAlmaHistory').mockReturnValue(almaHistory);
      jest.spyOn(almaHistoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ almaHistory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: almaHistory }));
      saveSubject.complete();

      // THEN
      expect(almaHistoryFormService.getAlmaHistory).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(almaHistoryService.update).toHaveBeenCalledWith(expect.objectContaining(almaHistory));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAlmaHistory>>();
      const almaHistory = { id: 123 };
      jest.spyOn(almaHistoryFormService, 'getAlmaHistory').mockReturnValue({ id: null });
      jest.spyOn(almaHistoryService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ almaHistory: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: almaHistory }));
      saveSubject.complete();

      // THEN
      expect(almaHistoryFormService.getAlmaHistory).toHaveBeenCalled();
      expect(almaHistoryService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAlmaHistory>>();
      const almaHistory = { id: 123 };
      jest.spyOn(almaHistoryService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ almaHistory });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(almaHistoryService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });

  describe('Compare relationships', () => {
    describe('compareAlma', () => {
      it('Should forward to almaService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(almaService, 'compareAlma');
        comp.compareAlma(entity, entity2);
        expect(almaService.compareAlma).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('compareCell', () => {
      it('Should forward to cellService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(cellService, 'compareCell');
        comp.compareCell(entity, entity2);
        expect(cellService.compareCell).toHaveBeenCalledWith(entity, entity2);
      });
    });

    describe('comparePrivilege', () => {
      it('Should forward to privilegeService', () => {
        const entity = { id: 123 };
        const entity2 = { id: 456 };
        jest.spyOn(privilegeService, 'comparePrivilege');
        comp.comparePrivilege(entity, entity2);
        expect(privilegeService.comparePrivilege).toHaveBeenCalledWith(entity, entity2);
      });
    });
  });
});
