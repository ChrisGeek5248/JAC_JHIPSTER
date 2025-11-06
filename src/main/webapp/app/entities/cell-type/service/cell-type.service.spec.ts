import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { ICellType } from '../cell-type.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../cell-type.test-samples';

import { CellTypeService } from './cell-type.service';

const requireRestSample: ICellType = {
  ...sampleWithRequiredData,
};

describe('CellType Service', () => {
  let service: CellTypeService;
  let httpMock: HttpTestingController;
  let expectedResult: ICellType | ICellType[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(CellTypeService);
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

    it('should create a CellType', () => {
      const cellType = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(cellType).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a CellType', () => {
      const cellType = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(cellType).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a CellType', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of CellType', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a CellType', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addCellTypeToCollectionIfMissing', () => {
      it('should add a CellType to an empty array', () => {
        const cellType: ICellType = sampleWithRequiredData;
        expectedResult = service.addCellTypeToCollectionIfMissing([], cellType);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(cellType);
      });

      it('should not add a CellType to an array that contains it', () => {
        const cellType: ICellType = sampleWithRequiredData;
        const cellTypeCollection: ICellType[] = [
          {
            ...cellType,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addCellTypeToCollectionIfMissing(cellTypeCollection, cellType);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a CellType to an array that doesn't contain it", () => {
        const cellType: ICellType = sampleWithRequiredData;
        const cellTypeCollection: ICellType[] = [sampleWithPartialData];
        expectedResult = service.addCellTypeToCollectionIfMissing(cellTypeCollection, cellType);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(cellType);
      });

      it('should add only unique CellType to an array', () => {
        const cellTypeArray: ICellType[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const cellTypeCollection: ICellType[] = [sampleWithRequiredData];
        expectedResult = service.addCellTypeToCollectionIfMissing(cellTypeCollection, ...cellTypeArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const cellType: ICellType = sampleWithRequiredData;
        const cellType2: ICellType = sampleWithPartialData;
        expectedResult = service.addCellTypeToCollectionIfMissing([], cellType, cellType2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(cellType);
        expect(expectedResult).toContain(cellType2);
      });

      it('should accept null and undefined values', () => {
        const cellType: ICellType = sampleWithRequiredData;
        expectedResult = service.addCellTypeToCollectionIfMissing([], null, cellType, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(cellType);
      });

      it('should return initial array if no CellType is added', () => {
        const cellTypeCollection: ICellType[] = [sampleWithRequiredData];
        expectedResult = service.addCellTypeToCollectionIfMissing(cellTypeCollection, undefined, null);
        expect(expectedResult).toEqual(cellTypeCollection);
      });
    });

    describe('compareCellType', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareCellType(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareCellType(entity1, entity2);
        const compareResult2 = service.compareCellType(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareCellType(entity1, entity2);
        const compareResult2 = service.compareCellType(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareCellType(entity1, entity2);
        const compareResult2 = service.compareCellType(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
