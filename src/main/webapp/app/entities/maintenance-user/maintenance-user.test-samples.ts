import { IMaintenanceUser, NewMaintenanceUser } from './maintenance-user.model';

export const sampleWithRequiredData: IMaintenanceUser = {
  id: 4386,
  login: 'inquisitively',
  codigocelupaz: 'garden',
};

export const sampleWithPartialData: IMaintenanceUser = {
  id: 14133,
  login: 'geez',
  codigocelupaz: 'instead ick meanwhile',
};

export const sampleWithFullData: IMaintenanceUser = {
  id: 1233,
  login: 'extend so ack',
  codigocelupaz: 'yesterday',
};

export const sampleWithNewData: NewMaintenanceUser = {
  login: 'modulo pish',
  codigocelupaz: 'as',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
