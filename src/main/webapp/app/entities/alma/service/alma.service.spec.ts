import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IAlma } from '../alma.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../alma.test-samples';

import { AlmaService, RestAlma } from './alma.service';

const requireRestSample: RestAlma = {
  ...sampleWithRequiredData,
  datebirth: sampleWithRequiredData.datebirth?.format(DATE_FORMAT),
  memberSince: sampleWithRequiredData.memberSince?.format(DATE_FORMAT),
};

describe('Alma Service', () => {
  let service: AlmaService;
  let httpMock: HttpTestingController;
  let expectedResult: IAlma | IAlma[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(AlmaService);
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

    it('should create a Alma', () => {
      const alma = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(alma).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a Alma', () => {
      const alma = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(alma).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a Alma', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of Alma', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a Alma', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addAlmaToCollectionIfMissing', () => {
      it('should add a Alma to an empty array', () => {
        const alma: IAlma = sampleWithRequiredData;
        expectedResult = service.addAlmaToCollectionIfMissing([], alma);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(alma);
      });

      it('should not add a Alma to an array that contains it', () => {
        const alma: IAlma = sampleWithRequiredData;
        const almaCollection: IAlma[] = [
          {
            ...alma,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addAlmaToCollectionIfMissing(almaCollection, alma);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a Alma to an array that doesn't contain it", () => {
        const alma: IAlma = sampleWithRequiredData;
        const almaCollection: IAlma[] = [sampleWithPartialData];
        expectedResult = service.addAlmaToCollectionIfMissing(almaCollection, alma);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(alma);
      });

      it('should add only unique Alma to an array', () => {
        const almaArray: IAlma[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const almaCollection: IAlma[] = [sampleWithRequiredData];
        expectedResult = service.addAlmaToCollectionIfMissing(almaCollection, ...almaArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const alma: IAlma = sampleWithRequiredData;
        const alma2: IAlma = sampleWithPartialData;
        expectedResult = service.addAlmaToCollectionIfMissing([], alma, alma2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(alma);
        expect(expectedResult).toContain(alma2);
      });

      it('should accept null and undefined values', () => {
        const alma: IAlma = sampleWithRequiredData;
        expectedResult = service.addAlmaToCollectionIfMissing([], null, alma, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(alma);
      });

      it('should return initial array if no Alma is added', () => {
        const almaCollection: IAlma[] = [sampleWithRequiredData];
        expectedResult = service.addAlmaToCollectionIfMissing(almaCollection, undefined, null);
        expect(expectedResult).toEqual(almaCollection);
      });
    });

    describe('compareAlma', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareAlma(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareAlma(entity1, entity2);
        const compareResult2 = service.compareAlma(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareAlma(entity1, entity2);
        const compareResult2 = service.compareAlma(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareAlma(entity1, entity2);
        const compareResult2 = service.compareAlma(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
