import { IUser } from 'app/entities/user/user.model';

export interface IUserPermission {
  id: number;
  codigocelupaz?: string | null;
  user?: Pick<IUser, 'id' | 'login'> | null;
}

export type NewUserPermission = Omit<IUserPermission, 'id'> & { id: null };
