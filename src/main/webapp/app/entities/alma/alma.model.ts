import dayjs from 'dayjs/esm';

export interface IAlma {
  id: number;
  name?: string | null;
  email?: string | null;
  phone?: string | null;
  department?: string | null;
  municipality?: string | null;
  colony?: string | null;
  description?: string | null;
  foto?: string | null;
  fotoContentType?: string | null;
  blobformat?: string | null;
  datebirth?: dayjs.Dayjs | null;
  social?: string | null;
  document?: string | null;
  ocupation?: string | null;
  memberSince?: dayjs.Dayjs | null;
}

export type NewAlma = Omit<IAlma, 'id'> & { id: null };
