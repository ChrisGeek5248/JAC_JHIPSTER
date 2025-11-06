import dayjs from 'dayjs/esm';

import { IAlmaHistory, NewAlmaHistory } from './alma-history.model';

export const sampleWithRequiredData: IAlmaHistory = {
  id: 25228,
  fecha: dayjs('2025-06-27'),
  fechafin: dayjs('2025-06-27'),
};

export const sampleWithPartialData: IAlmaHistory = {
  id: 32127,
  fecha: dayjs('2025-06-28'),
  fechafin: dayjs('2025-06-27'),
};

export const sampleWithFullData: IAlmaHistory = {
  id: 21058,
  fecha: dayjs('2025-06-27'),
  fechafin: dayjs('2025-06-27'),
  sector: 13964,
  codigocelupaz: 'regenerate pricey pish',
};

export const sampleWithNewData: NewAlmaHistory = {
  fecha: dayjs('2025-06-28'),
  fechafin: dayjs('2025-06-28'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
