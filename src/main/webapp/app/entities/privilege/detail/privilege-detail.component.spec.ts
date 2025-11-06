import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness, RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { PrivilegeDetailComponent } from './privilege-detail.component';

describe('Privilege Management Detail Component', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [PrivilegeDetailComponent, RouterTestingModule.withRoutes([], { bindToComponentInputs: true })],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              component: PrivilegeDetailComponent,
              resolve: { privilege: () => of({ id: 123 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(PrivilegeDetailComponent, '')
      .compileComponents();
  });

  describe('OnInit', () => {
    it('Should load privilege on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', PrivilegeDetailComponent);

      // THEN
      expect(instance.privilege).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
