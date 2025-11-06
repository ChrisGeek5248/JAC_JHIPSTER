import { ICellType, NewCellType } from './cell-type.model';

export const sampleWithRequiredData: ICellType = {
  id: 30080,
  name: 'slowly',
};

export const sampleWithPartialData: ICellType = {
  id: 22939,
  name: 'serenade urban',
};

export const sampleWithFullData: ICellType = {
  id: 23785,
  name: 'across bind',
};

export const sampleWithNewData: NewCellType = {
  name: 'trouser versus',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
