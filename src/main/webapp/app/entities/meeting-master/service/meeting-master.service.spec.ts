import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';

import { DATE_FORMAT } from 'app/config/input.constants';
import { IMeetingMaster } from '../meeting-master.model';
import { sampleWithRequiredData, sampleWithNewData, sampleWithPartialData, sampleWithFullData } from '../meeting-master.test-samples';

import { MeetingMasterService, RestMeetingMaster } from './meeting-master.service';

const requireRestSample: RestMeetingMaster = {
  ...sampleWithRequiredData,
  datemeeting: sampleWithRequiredData.datemeeting?.format(DATE_FORMAT),
};

describe('MeetingMaster Service', () => {
  let service: MeetingMasterService;
  let httpMock: HttpTestingController;
  let expectedResult: IMeetingMaster | IMeetingMaster[] | boolean | null;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
    });
    expectedResult = null;
    service = TestBed.inject(MeetingMasterService);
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

    it('should create a MeetingMaster', () => {
      const meetingMaster = { ...sampleWithNewData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.create(meetingMaster).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'POST' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should update a MeetingMaster', () => {
      const meetingMaster = { ...sampleWithRequiredData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.update(meetingMaster).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PUT' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should partial update a MeetingMaster', () => {
      const patchObject = { ...sampleWithPartialData };
      const returnedFromService = { ...requireRestSample };
      const expected = { ...sampleWithRequiredData };

      service.partialUpdate(patchObject).subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'PATCH' });
      req.flush(returnedFromService);
      expect(expectedResult).toMatchObject(expected);
    });

    it('should return a list of MeetingMaster', () => {
      const returnedFromService = { ...requireRestSample };

      const expected = { ...sampleWithRequiredData };

      service.query().subscribe(resp => (expectedResult = resp.body));

      const req = httpMock.expectOne({ method: 'GET' });
      req.flush([returnedFromService]);
      httpMock.verify();
      expect(expectedResult).toMatchObject([expected]);
    });

    it('should delete a MeetingMaster', () => {
      const expected = true;

      service.delete(123).subscribe(resp => (expectedResult = resp.ok));

      const req = httpMock.expectOne({ method: 'DELETE' });
      req.flush({ status: 200 });
      expect(expectedResult).toBe(expected);
    });

    describe('addMeetingMasterToCollectionIfMissing', () => {
      it('should add a MeetingMaster to an empty array', () => {
        const meetingMaster: IMeetingMaster = sampleWithRequiredData;
        expectedResult = service.addMeetingMasterToCollectionIfMissing([], meetingMaster);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(meetingMaster);
      });

      it('should not add a MeetingMaster to an array that contains it', () => {
        const meetingMaster: IMeetingMaster = sampleWithRequiredData;
        const meetingMasterCollection: IMeetingMaster[] = [
          {
            ...meetingMaster,
          },
          sampleWithPartialData,
        ];
        expectedResult = service.addMeetingMasterToCollectionIfMissing(meetingMasterCollection, meetingMaster);
        expect(expectedResult).toHaveLength(2);
      });

      it("should add a MeetingMaster to an array that doesn't contain it", () => {
        const meetingMaster: IMeetingMaster = sampleWithRequiredData;
        const meetingMasterCollection: IMeetingMaster[] = [sampleWithPartialData];
        expectedResult = service.addMeetingMasterToCollectionIfMissing(meetingMasterCollection, meetingMaster);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(meetingMaster);
      });

      it('should add only unique MeetingMaster to an array', () => {
        const meetingMasterArray: IMeetingMaster[] = [sampleWithRequiredData, sampleWithPartialData, sampleWithFullData];
        const meetingMasterCollection: IMeetingMaster[] = [sampleWithRequiredData];
        expectedResult = service.addMeetingMasterToCollectionIfMissing(meetingMasterCollection, ...meetingMasterArray);
        expect(expectedResult).toHaveLength(3);
      });

      it('should accept varargs', () => {
        const meetingMaster: IMeetingMaster = sampleWithRequiredData;
        const meetingMaster2: IMeetingMaster = sampleWithPartialData;
        expectedResult = service.addMeetingMasterToCollectionIfMissing([], meetingMaster, meetingMaster2);
        expect(expectedResult).toHaveLength(2);
        expect(expectedResult).toContain(meetingMaster);
        expect(expectedResult).toContain(meetingMaster2);
      });

      it('should accept null and undefined values', () => {
        const meetingMaster: IMeetingMaster = sampleWithRequiredData;
        expectedResult = service.addMeetingMasterToCollectionIfMissing([], null, meetingMaster, undefined);
        expect(expectedResult).toHaveLength(1);
        expect(expectedResult).toContain(meetingMaster);
      });

      it('should return initial array if no MeetingMaster is added', () => {
        const meetingMasterCollection: IMeetingMaster[] = [sampleWithRequiredData];
        expectedResult = service.addMeetingMasterToCollectionIfMissing(meetingMasterCollection, undefined, null);
        expect(expectedResult).toEqual(meetingMasterCollection);
      });
    });

    describe('compareMeetingMaster', () => {
      it('Should return true if both entities are null', () => {
        const entity1 = null;
        const entity2 = null;

        const compareResult = service.compareMeetingMaster(entity1, entity2);

        expect(compareResult).toEqual(true);
      });

      it('Should return false if one entity is null', () => {
        const entity1 = { id: 123 };
        const entity2 = null;

        const compareResult1 = service.compareMeetingMaster(entity1, entity2);
        const compareResult2 = service.compareMeetingMaster(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey differs', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 456 };

        const compareResult1 = service.compareMeetingMaster(entity1, entity2);
        const compareResult2 = service.compareMeetingMaster(entity2, entity1);

        expect(compareResult1).toEqual(false);
        expect(compareResult2).toEqual(false);
      });

      it('Should return false if primaryKey matches', () => {
        const entity1 = { id: 123 };
        const entity2 = { id: 123 };

        const compareResult1 = service.compareMeetingMaster(entity1, entity2);
        const compareResult2 = service.compareMeetingMaster(entity2, entity1);

        expect(compareResult1).toEqual(true);
        expect(compareResult2).toEqual(true);
      });
    });
  });

  afterEach(() => {
    httpMock.verify();
  });
});
