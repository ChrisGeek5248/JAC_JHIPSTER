jest.mock('@ng-bootstrap/ng-bootstrap');

import { ComponentFixture, TestBed, inject, fakeAsync, tick } from '@angular/core/testing';
import { HttpResponse } from '@angular/common/http';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { of } from 'rxjs';
import { NgbActiveModal } from '@ng-bootstrap/ng-bootstrap';

import { AlmaAttendanceService } from '../service/alma-attendance.service';

import { AlmaAttendanceDeleteDialogComponent } from './alma-attendance-delete-dialog.component';

describe('AlmaAttendance Management Delete Component', () => {
  let comp: AlmaAttendanceDeleteDialogComponent;
  let fixture: ComponentFixture<AlmaAttendanceDeleteDialogComponent>;
  let service: AlmaAttendanceService;
  let mockActiveModal: NgbActiveModal;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule, AlmaAttendanceDeleteDialogComponent],
      providers: [NgbActiveModal],
    })
      .overrideTemplate(AlmaAttendanceDeleteDialogComponent, '')
      .compileComponents();
    fixture = TestBed.createComponent(AlmaAttendanceDeleteDialogComponent);
    comp = fixture.componentInstance;
    service = TestBed.inject(AlmaAttendanceService);
    mockActiveModal = TestBed.inject(NgbActiveModal);
  });

  describe('confirmDelete', () => {
    it('Should call delete service on confirmDelete', inject(
      [],
      fakeAsync(() => {
        // GIVEN
        jest.spyOn(service, 'delete').mockReturnValue(of(new HttpResponse({ body: {} })));

        // WHEN
        comp.confirmDelete(123);
        tick();

        // THEN
        expect(service.delete).toHaveBeenCalledWith(123);
        expect(mockActiveModal.close).toHaveBeenCalledWith('deleted');
      }),
    ));

    it('Should not call delete service on clear', () => {
      // GIVEN
      jest.spyOn(service, 'delete');

      // WHEN
      comp.cancel();

      // THEN
      expect(service.delete).not.toHaveBeenCalled();
      expect(mockActiveModal.close).not.toHaveBeenCalled();
      expect(mockActiveModal.dismiss).toHaveBeenCalled();
    });
  });
});
