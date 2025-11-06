export interface ICellType {
  id: number;
  name?: string | null;
}

export type NewCellType = Omit<ICellType, 'id'> & { id: null };
