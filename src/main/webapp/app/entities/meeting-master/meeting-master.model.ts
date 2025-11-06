import dayjs from 'dayjs/esm';

export interface IMeetingMaster {
  id: number;
  datemeeting?: dayjs.Dayjs | null;
  ofrenda?: number | null;
  visitacor?: boolean | null;
  visitatu?: boolean | null;
  realizada?: boolean | null;
  note?: string | null;
  doneby?: string | null;
  foto?: string | null;
  fotoContentType?: string | null;
  evento?: boolean | null;
  tema?: string | null;
}

export type NewMeetingMaster = Omit<IMeetingMaster, 'id'> & { id: null };
