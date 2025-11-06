import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness, RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { CellTypeDetailComponent } from './cell-type-detail.component';

describe('CellType Management Detail Component', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CellTypeDetailComponent, RouterTestingModule.withRoutes([], { bindToComponentInputs: true })],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              component: CellTypeDetailComponent,
              resolve: { cellType: () => of({ id: 123 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(CellTypeDetailComponent, '')
      .compileComponents();
  });

  describe('OnInit', () => {
    it('Should load cellType on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', CellTypeDetailComponent);

      // THEN
      expect(instance.cellType).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
