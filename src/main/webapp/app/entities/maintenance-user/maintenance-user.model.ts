export interface IMaintenanceUser {
  id: number;
  login?: string | null;
  codigocelupaz?: string | null;
}

export type NewMaintenanceUser = Omit<IMaintenanceUser, 'id'> & { id: null };
