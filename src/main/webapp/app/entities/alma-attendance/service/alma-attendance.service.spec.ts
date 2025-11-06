import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { IAlmaAttendance } from '../alma-attendance.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../alma-attendance.test-samples';

import { AlmaAttendanceService } from './alma-attendance.service';

const requireRestSample: IAlmaAttendance = {
  ...sampleWithRequiredData,
};

describe('AlmaAttendance Service', () => {
  let service: AlmaAttendanceService;
  let httpMock: HttpTestingController;
  let expectedResult: IAlmaAttendance | IAlmaAttendance[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(AlmaAttendanceService);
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

    it('should create a AlmaAttendance', () => {
      const almaAttendance = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(almaAttendance).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a AlmaAttendance', () => {
      const almaAttendance = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(almaAttendance).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a AlmaAttendance', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of AlmaAttendance', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a AlmaAttendance', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addAlmaAttendanceToCollectionIfMissing', () => {
      it('should add a AlmaAttendance to an empty array', () => {
        const almaAttendance: IAlmaAttendance = sampleWithRequiredData;
        expectedResult = service.addAlmaAttendanceToCollectionIfMissing([], almaAttendance);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(almaAttendance);
      });

      it('should not add a AlmaAttendance to an array that contains it', () => {
        const almaAttendance: IAlmaAttendance = sampleWithRequiredData;
        const almaAttendanceCollection: IAlmaAttendance[] = [
          {
            ...almaAttendance,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAlmaAttendanceToCollectionIfMissing(almaAttendanceCollection, almaAttendance);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a AlmaAttendance to an array that doesn't contain it", () => {
        const almaAttendance: IAlmaAttendance = sampleWithRequiredData;
        const almaAttendanceCollection: IAlmaAttendance[] = [sampleWithPartialData];
        expectedResult = service.addAlmaAttendanceToCollectionIfMissing(almaAttendanceCollection, almaAttendance);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(almaAttendance);
      });

      it('should add only unique AlmaAttendance to an array', () => {
        const almaAttendanceArray: IAlmaAttendance[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const almaAttendanceCollection: IAlmaAttendance[] = [sampleWithRequiredData];
        expectedResult = service.addAlmaAttendanceToCollectionIfMissing(almaAttendanceCollection, ...almaAttendanceArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const almaAttendance: IAlmaAttendance = sampleWithRequiredData;
        const almaAttendance2: IAlmaAttendance = sampleWithPartialData;
        expectedResult = service.addAlmaAttendanceToCollectionIfMissing([], almaAttendance, almaAttendance2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(almaAttendance);
        expect(expectedResult).toContain(almaAttendance2);
      });

      it('should accept null and undefined values', () => {
        const almaAttendance: IAlmaAttendance = sampleWithRequiredData;
        expectedResult = service.addAlmaAttendanceToCollectionIfMissing([], null, almaAttendance, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(almaAttendance);
      });

      it('should return initial array if no AlmaAttendance is added', () => {
        const almaAttendanceCollection: IAlmaAttendance[] = [sampleWithRequiredData];
        expectedResult = service.addAlmaAttendanceToCollectionIfMissing(almaAttendanceCollection, undefined, null);
        expect(expectedResult).toEqual(almaAttendanceCollection);
      });
    });

    describe('compareAlmaAttendance', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAlmaAttendance(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareAlmaAttendance(entity1, entity2);
        const compareResult2 = service.compareAlmaAttendance(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareAlmaAttendance(entity1, entity2);
        const compareResult2 = service.compareAlmaAttendance(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareAlmaAttendance(entity1, entity2);
        const compareResult2 = service.compareAlmaAttendance(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
