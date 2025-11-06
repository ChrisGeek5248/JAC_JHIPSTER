import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness, RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { CellDetailComponent } from './cell-detail.component';

describe('Cell Management Detail Component', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [CellDetailComponent, RouterTestingModule.withRoutes([], { bindToComponentInputs: true })],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              component: CellDetailComponent,
              resolve: { cell: () => of({ id: 123 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(CellDetailComponent, '')
      .compileComponents();
  });

  describe('OnInit', () => {
    it('Should load cell on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', CellDetailComponent);

      // THEN
      expect(instance.cell).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
