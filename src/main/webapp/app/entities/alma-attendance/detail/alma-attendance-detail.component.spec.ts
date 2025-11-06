import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness, RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { AlmaAttendanceDetailComponent } from './alma-attendance-detail.component';

describe('AlmaAttendance Management Detail Component', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [AlmaAttendanceDetailComponent, RouterTestingModule.withRoutes([], { bindToComponentInputs: true })],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              component: AlmaAttendanceDetailComponent,
              resolve: { almaAttendance: () => of({ id: 123 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(AlmaAttendanceDetailComponent, '')
      .compileComponents();
  });

  describe('OnInit', () => {
    it('Should load almaAttendance on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', AlmaAttendanceDetailComponent);

      // THEN
      expect(instance.almaAttendance).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
