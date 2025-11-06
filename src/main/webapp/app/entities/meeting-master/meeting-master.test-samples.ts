import dayjs from 'dayjs/esm';

import { IMeetingMaster, NewMeetingMaster } from './meeting-master.model';

export const sampleWithRequiredData: IMeetingMaster = {
  id: 9806,
  datemeeting: dayjs('2025-06-28'),
};

export const sampleWithPartialData: IMeetingMaster = {
  id: 28925,
  datemeeting: dayjs('2025-06-27'),
  ofrenda: 21596.02,
  visitacor: false,
  visitatu: true,
  doneby: 'yawningly excluding bah',
  foto: '../fake-data/blob/hipster.png',
  fotoContentType: 'unknown',
};

export const sampleWithFullData: IMeetingMaster = {
  id: 23476,
  datemeeting: dayjs('2025-06-28'),
  ofrenda: 14824.17,
  visitacor: false,
  visitatu: false,
  realizada: true,
  note: 'innocence though when',
  doneby: 'when likewise',
  foto: '../fake-data/blob/hipster.png',
  fotoContentType: 'unknown',
  evento: true,
  tema: 'open blur supposing',
};

export const sampleWithNewData: NewMeetingMaster = {
  datemeeting: dayjs('2025-06-27'),
  id: null,
};

Object.freeze(sampleWithNewData);
Object.freeze(sampleWithRequiredData);
Object.freeze(sampleWithPartialData);
Object.freeze(sampleWithFullData);
