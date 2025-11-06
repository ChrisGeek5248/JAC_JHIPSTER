import { IUserPermission, NewUserPermission } from './user-permission.model';

export const sampleWithRequiredData: IUserPermission = {
  id: 13205,
  codigocelupaz: 'tray',
};

export const sampleWithPartialData: IUserPermission = {
  id: 17977,
  codigocelupaz: 'ack',
};

export const sampleWithFullData: IUserPermission = {
  id: 31602,
  codigocelupaz: 'oh',
};

export const sampleWithNewData: NewUserPermission = {
  codigocelupaz: 'down monumental',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
