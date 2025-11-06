import { TestBed } from '@angular/core/testing';
import { provideRouter, withComponentInputBinding } from '@angular/router';
import { RouterTestingHarness, RouterTestingModule } from '@angular/router/testing';
import { of } from 'rxjs';

import { UserPermissionDetailComponent } from './user-permission-detail.component';

describe('UserPermission Management Detail Component', () => {
  beforeEach(async () => {
    await TestBed.configureTestingModule({
      imports: [UserPermissionDetailComponent, RouterTestingModule.withRoutes([], { bindToComponentInputs: true })],
      providers: [
        provideRouter(
          [
            {
              path: '**',
              component: UserPermissionDetailComponent,
              resolve: { userPermission: () => of({ id: 123 }) },
            },
          ],
          withComponentInputBinding(),
        ),
      ],
    })
      .overrideTemplate(UserPermissionDetailComponent, '')
      .compileComponents();
  });

  describe('OnInit', () => {
    it('Should load userPermission on init', async () => {
      const harness = await RouterTestingHarness.create();
      const instance = await harness.navigateByUrl('/', UserPermissionDetailComponent);

      // THEN
      expect(instance.userPermission).toEqual(expect.objectContaining({ id: 123 }));
    });
  });
});
