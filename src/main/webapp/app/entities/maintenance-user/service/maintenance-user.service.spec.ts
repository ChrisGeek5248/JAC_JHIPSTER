import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IMaintenanceUser } from '../maintenance-user.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../maintenance-user.test-samples';

import { MaintenanceUserService } from './maintenance-user.service';

const requireRestSample: IMaintenanceUser = {
  ...sampleWithRequiredData,
};

describe('MaintenanceUser Service', () => {
  let service: MaintenanceUserService;
  let httpMock: HttpTestingController;
  let expectedResult: IMaintenanceUser | IMaintenanceUser[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(MaintenanceUserService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  describe('Service methods', () => {
    it('should find an element', () => {
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.find(123).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should create a MaintenanceUser', () => {
      const maintenanceUser = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(maintenanceUser).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a MaintenanceUser', () => {
      const maintenanceUser = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(maintenanceUser).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a MaintenanceUser', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of MaintenanceUser', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a MaintenanceUser', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addMaintenanceUserToCollectionIfMissing', () => {
      it('should add a MaintenanceUser to an empty array', () => {
        const maintenanceUser: IMaintenanceUser = sampleWithRequiredData;
        expectedResult = service.addMaintenanceUserToCollectionIfMissing([], maintenanceUser);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(maintenanceUser);
      });

      it('should not add a MaintenanceUser to an array that contains it', () => {
        const maintenanceUser: IMaintenanceUser = sampleWithRequiredData;
        const maintenanceUserCollection: IMaintenanceUser[] = [
          {
            ...maintenanceUser,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addMaintenanceUserToCollectionIfMissing(maintenanceUserCollection, maintenanceUser);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a MaintenanceUser to an array that doesn't contain it", () => {
        const maintenanceUser: IMaintenanceUser = sampleWithRequiredData;
        const maintenanceUserCollection: IMaintenanceUser[] = [sampleWithPartialData];
        expectedResult = service.addMaintenanceUserToCollectionIfMissing(maintenanceUserCollection, maintenanceUser);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(maintenanceUser);
      });

      it('should add only unique MaintenanceUser to an array', () => {
        const maintenanceUserArray: IMaintenanceUser[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const maintenanceUserCollection: IMaintenanceUser[] = [sampleWithRequiredData];
        expectedResult = service.addMaintenanceUserToCollectionIfMissing(maintenanceUserCollection, ...maintenanceUserArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const maintenanceUser: IMaintenanceUser = sampleWithRequiredData;
        const maintenanceUser2: IMaintenanceUser = sampleWithPartialData;
        expectedResult = service.addMaintenanceUserToCollectionIfMissing([], maintenanceUser, maintenanceUser2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(maintenanceUser);
        expect(expectedResult).toContain(maintenanceUser2);
      });

      it('should accept null and undefined values', () => {
        const maintenanceUser: IMaintenanceUser = sampleWithRequiredData;
        expectedResult = service.addMaintenanceUserToCollectionIfMissing([], null, maintenanceUser, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(maintenanceUser);
      });

      it('should return initial array if no MaintenanceUser is added', () => {
        const maintenanceUserCollection: IMaintenanceUser[] = [sampleWithRequiredData];
        expectedResult = service.addMaintenanceUserToCollectionIfMissing(maintenanceUserCollection, undefined, null);
        expect(expectedResult).toEqual(maintenanceUserCollection);
      });
    });

    describe('compareMaintenanceUser', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareMaintenanceUser(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareMaintenanceUser(entity1, entity2);
        const compareResult2 = service.compareMaintenanceUser(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareMaintenanceUser(entity1, entity2);
        const compareResult2 = service.compareMaintenanceUser(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareMaintenanceUser(entity1, entity2);
        const compareResult2 = service.compareMaintenanceUser(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
