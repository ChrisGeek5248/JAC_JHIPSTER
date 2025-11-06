import dayjs from 'dayjs/esm';
import { IAlma } from 'app/entities/alma/alma.model';
import { ICell } from 'app/entities/cell/cell.model';
import { IPrivilege } from 'app/entities/privilege/privilege.model';

export interface IAlmaHistory {
  id: number;
  fecha?: dayjs.Dayjs | null;
  fechafin?: dayjs.Dayjs | null;
  sector?: number | null;
  codigocelupaz?: string | null;
  alma?: Pick<IAlma, 'id' | 'name'> | null;
  cell?: Pick<ICell, 'id' | 'description'> | null;
  privilege?: Pick<IPrivilege, 'id' | 'name'> | null;
}

export type NewAlmaHistory = Omit<IAlmaHistory, 'id'> & { id: null };
