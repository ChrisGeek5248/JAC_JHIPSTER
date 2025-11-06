export interface IPrivilege {
  id: number;
  name?: string | null;
}

export type NewPrivilege = Omit<IPrivilege, 'id'> & { id: null };
