import { ComponentFixture, TestBed } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { FormBuilder } from '@angular/forms';
import { ActivatedRoute } from '@angular/router';
import { RouterTestingModule } from '@angular/router/testing';
import { of, Subject, from } from 'rxjs';

import { AlmaService } from '../service/alma.service';
import { IAlma } from '../alma.model';
import { AlmaFormService } from './alma-form.service';

import { AlmaUpdateComponent } from './alma-update.component';

describe('Alma Management Update Component', () => {
  let comp: AlmaUpdateComponent;
  let fixture: ComponentFixture<AlmaUpdateComponent>;
  let activatedRoute: ActivatedRoute;
  let almaFormService: AlmaFormService;
  let almaService: AlmaService;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, RouterTestingModule.withRoutes([]), AlmaUpdateComponent],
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
      .overrideTemplate(AlmaUpdateComponent, '')
      .compileComponents();

    fixture = TestBed.createComponent(AlmaUpdateComponent);
    activatedRoute = TestBed.inject(ActivatedRoute);
    almaFormService = TestBed.inject(AlmaFormService);
    almaService = TestBed.inject(AlmaService);

    comp = fixture.componentInstance;
  });

  describe('ngOnInit', () => {
    it('Should update editForm', () => {
      const alma: IAlma = { id: 456 };

      activatedRoute.data = of({ alma });
      comp.ngOnInit();

      expect(comp.alma).toEqual(alma);
    });
  });

  describe('save', () => {
    it('Should call update service on save for existing entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAlma>>();
      const alma = { id: 123 };
      jest.spyOn(almaFormService, 'getAlma').mockReturnValue(alma);
      jest.spyOn(almaService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ alma });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: alma }));
      saveSubject.complete();

      // THEN
      expect(almaFormService.getAlma).toHaveBeenCalled();
      expect(comp.previousState).toHaveBeenCalled();
      expect(almaService.update).toHaveBeenCalledWith(expect.objectContaining(alma));
      expect(comp.isSaving).toEqual(false);
    });

    it('Should call create service on save for new entity', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAlma>>();
      const alma = { id: 123 };
      jest.spyOn(almaFormService, 'getAlma').mockReturnValue({ id: null });
      jest.spyOn(almaService, 'create').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ alma: null });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.next(new HttpResponse({ body: alma }));
      saveSubject.complete();

      // THEN
      expect(almaFormService.getAlma).toHaveBeenCalled();
      expect(almaService.create).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).toHaveBeenCalled();
    });

    it('Should set isSaving to false on error', () => {
      // GIVEN
      const saveSubject = new Subject<HttpResponse<IAlma>>();
      const alma = { id: 123 };
      jest.spyOn(almaService, 'update').mockReturnValue(saveSubject);
      jest.spyOn(comp, 'previousState');
      activatedRoute.data = of({ alma });
      comp.ngOnInit();

      // WHEN
      comp.save();
      expect(comp.isSaving).toEqual(true);
      saveSubject.error('This is an error!');

      // THEN
      expect(almaService.update).toHaveBeenCalled();
      expect(comp.isSaving).toEqual(false);
      expect(comp.previousState).not.toHaveBeenCalled();
    });
  });
});
