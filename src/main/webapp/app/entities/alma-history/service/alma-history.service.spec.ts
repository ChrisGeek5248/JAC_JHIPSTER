import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IAlmaHistory } from '../alma-history.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../alma-history.test-samples';

import { AlmaHistoryService, RestAlmaHistory } from './alma-history.service';

const requireRestSample: RestAlmaHistory = {
  ...sampleWithRequiredData,
  fecha: sampleWithRequiredData.fecha?.format(DATE_FORMAT),
  fechafin: sampleWithRequiredData.fechafin?.format(DATE_FORMAT),
};

describe('AlmaHistory Service', () => {
  let service: AlmaHistoryService;
  let httpMock: HttpTestingController;
  let expectedResult: IAlmaHistory | IAlmaHistory[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(AlmaHistoryService);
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

    it('should create a AlmaHistory', () => {
      const almaHistory = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(almaHistory).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a AlmaHistory', () => {
      const almaHistory = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(almaHistory).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a AlmaHistory', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of AlmaHistory', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a AlmaHistory', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addAlmaHistoryToCollectionIfMissing', () => {
      it('should add a AlmaHistory to an empty array', () => {
        const almaHistory: IAlmaHistory = sampleWithRequiredData;
        expectedResult = service.addAlmaHistoryToCollectionIfMissing([], almaHistory);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(almaHistory);
      });

      it('should not add a AlmaHistory to an array that contains it', () => {
        const almaHistory: IAlmaHistory = sampleWithRequiredData;
        const almaHistoryCollection: IAlmaHistory[] = [
          {
            ...almaHistory,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAlmaHistoryToCollectionIfMissing(almaHistoryCollection, almaHistory);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a AlmaHistory to an array that doesn't contain it", () => {
        const almaHistory: IAlmaHistory = sampleWithRequiredData;
        const almaHistoryCollection: IAlmaHistory[] = [sampleWithPartialData];
        expectedResult = service.addAlmaHistoryToCollectionIfMissing(almaHistoryCollection, almaHistory);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(almaHistory);
      });

      it('should add only unique AlmaHistory to an array', () => {
        const almaHistoryArray: IAlmaHistory[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const almaHistoryCollection: IAlmaHistory[] = [sampleWithRequiredData];
        expectedResult = service.addAlmaHistoryToCollectionIfMissing(almaHistoryCollection, ...almaHistoryArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const almaHistory: IAlmaHistory = sampleWithRequiredData;
        const almaHistory2: IAlmaHistory = sampleWithPartialData;
        expectedResult = service.addAlmaHistoryToCollectionIfMissing([], almaHistory, almaHistory2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(almaHistory);
        expect(expectedResult).toContain(almaHistory2);
      });

      it('should accept null and undefined values', () => {
        const almaHistory: IAlmaHistory = sampleWithRequiredData;
        expectedResult = service.addAlmaHistoryToCollectionIfMissing([], null, almaHistory, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(almaHistory);
      });

      it('should return initial array if no AlmaHistory is added', () => {
        const almaHistoryCollection: IAlmaHistory[] = [sampleWithRequiredData];
        expectedResult = service.addAlmaHistoryToCollectionIfMissing(almaHistoryCollection, undefined, null);
        expect(expectedResult).toEqual(almaHistoryCollection);
      });
    });

    describe('compareAlmaHistory', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAlmaHistory(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareAlmaHistory(entity1, entity2);
        const compareResult2 = service.compareAlmaHistory(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareAlmaHistory(entity1, entity2);
        const compareResult2 = service.compareAlmaHistory(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareAlmaHistory(entity1, entity2);
        const compareResult2 = service.compareAlmaHistory(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
