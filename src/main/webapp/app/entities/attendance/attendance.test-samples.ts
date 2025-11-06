import { IAttendance, NewAttendance } from './attendance.model';

export const sampleWithRequiredData: IAttendance = {
  id: 28880,
};

export const sampleWithPartialData: IAttendance = {
  id: 20547,
};

export const sampleWithFullData: IAttendance = {
  id: 22108,
  isNew: false,
};

export const sampleWithNewData: NewAttendance = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
