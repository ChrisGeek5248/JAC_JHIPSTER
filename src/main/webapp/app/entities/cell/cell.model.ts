import dayjs from 'dayjs/esm';
import { ICellType } from 'app/entities/cell-type/cell-type.model';

export interface ICell {
  id: number;
  startDate?: dayjs.Dayjs | null;
  description?: string | null;
  cellType?: Pick<ICellType, 'id' | 'name'> | null;
}

export type NewCell = Omit<ICell, 'id'> & { id: null };
