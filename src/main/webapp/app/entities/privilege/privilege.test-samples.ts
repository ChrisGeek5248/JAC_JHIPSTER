import { IPrivilege, NewPrivilege } from './privilege.model';

export const sampleWithRequiredData: IPrivilege = {
  id: 25892,
  name: 'reap chef',
};

export const sampleWithPartialData: IPrivilege = {
  id: 29593,
  name: 'recklessly within generously',
};

export const sampleWithFullData: IPrivilege = {
  id: 22777,
  name: 'out cylindrical cleverly',
};

export const sampleWithNewData: NewPrivilege = {
  name: 'classic',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
