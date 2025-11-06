import dayjs from 'dayjs/esm';

export interface IMember {
  id: number;
  name?: string | null;
  email?: string | null;
  phone?: string | null;
  department?: string | null;
  municipality?: string | null;
  colony?: string | null;
  datebirth?: dayjs.Dayjs | null;
  codigocelupaz?: string | null;
}

export type NewMember = Omit<IMember, 'id'> & { id: null };
