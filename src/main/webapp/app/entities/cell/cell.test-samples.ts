import dayjs from 'dayjs/esm';

import { ICell, NewCell } from './cell.model';

export const sampleWithRequiredData: ICell = {
  id: 2992,
};

export const sampleWithPartialData: ICell = {
  id: 23151,
  description: 'although incidentally',
};

export const sampleWithFullData: ICell = {
  id: 31741,
  startDate: dayjs('2025-06-27'),
  description: 'ew outrageous mmm',
};

export const sampleWithNewData: NewCell = {
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
