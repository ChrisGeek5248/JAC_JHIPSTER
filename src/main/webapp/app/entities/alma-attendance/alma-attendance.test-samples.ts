import { IAlmaAttendance, NewAlmaAttendance } from './alma-attendance.model';

export const sampleWithRequiredData: IAlmaAttendance = {
  id: 21321,
};

export const sampleWithPartialData: IAlmaAttendance = {
  id: 30633,
  permiso: 'plover kindly',
  asistio: true,
  privilegio: 'until',
};

export const sampleWithFullData: IAlmaAttendance = {
  id: 16031,
  permiso: 'sweetly',
  asistio: true,
  privilegio: 'or nor often',
};

export const sampleWithNewData: NewAlmaAttendance = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
