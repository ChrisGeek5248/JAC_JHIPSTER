import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness, RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { MaintenanceUserDetailComponent } from './maintenance-user-detail.component';

describe('MaintenanceUser Management Detail Component', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [MaintenanceUserDetailComponent, RouterTestingModule.withRoutes([], { bindToComponentInputs: true })],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              component: MaintenanceUserDetailComponent,
              resolve: { maintenanceUser: () => of({ id: 123 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(MaintenanceUserDetailComponent, '')
      .compileComponents();
  });

  describe('OnInit', () => {
    it('Should load maintenanceUser on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', MaintenanceUserDetailComponent);

      // THEN
      expect(instance.maintenanceUser).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
