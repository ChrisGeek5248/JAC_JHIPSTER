import dayjs from 'dayjs/esm';

import { IAlma, NewAlma } from './alma.model';

export const sampleWithRequiredData: IAlma = {
  id: 13098,
  name: 'garage unto',
};

export const sampleWithPartialData: IAlma = {
  id: 32624,
  name: 'tractor',
  department: 'shrilly fumble',
  municipality: 'forgive',
  foto: '../fake-data/blob/hipster.png',
  fotoContentType: 'unknown',
  datebirth: dayjs('2025-06-28'),
  social: 'loosely',
  ocupation: 'gun misdirect stingy',
};

export const sampleWithFullData: IAlma = {
  id: 17328,
  name: 'deadly',
  email: 'Dagmar82@yahoo.com',
  phone: '942.436.0717',
  department: 'psst crew',
  municipality: 'employ',
  colony: 'regarding',
  description: 'in',
  foto: '../fake-data/blob/hipster.png',
  fotoContentType: 'unknown',
  blobformat: 'woot into',
  datebirth: dayjs('2025-06-27'),
  social: 'orderly clear guitarist',
  document: 'inasmuch',
  ocupation: 'noxious athwart',
  memberSince: dayjs('2025-06-27'),
};

export const sampleWithNewData: NewAlma = {
  name: 'close equal',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
