import dayjs from 'dayjs/esm';

import { IMember, NewMember } from './member.model';

export const sampleWithRequiredData: IMember = {
  id: 18806,
  name: 'nibble',
};

export const sampleWithPartialData: IMember = {
  id: 30102,
  name: 'wry big-hearted',
  email: 'Audie.Cruickshank62@hotmail.com',
  department: 'briefing aha',
};

export const sampleWithFullData: IMember = {
  id: 3988,
  name: 'oxidise fluctuate beneath',
  email: 'Davon_Pollich38@yahoo.com',
  phone: '728.470.3255 x71074',
  department: 'supposing drat lasting',
  municipality: 'ack shrilly vice',
  colony: 'vagrant',
  datebirth: dayjs('2025-06-27'),
  codigocelupaz: 'absorb cohort sharpen',
};

export const sampleWithNewData: NewMember = {
  name: 'impale surprisingly psst',
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
