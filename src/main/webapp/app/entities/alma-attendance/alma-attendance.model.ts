import { IAlmaHistory } from 'app/entities/alma-history/alma-history.model';
import { IMeetingMaster } from 'app/entities/meeting-master/meeting-master.model';

export interface IAlmaAttendance {
  id: number;
  permiso?: string | null;
  asistio?: boolean | null;
  privilegio?: string | null;
  almaHistory?: Pick<IAlmaHistory, 'id' | 'codigocelupaz'> | null;
  meetingMaster?: Pick<IMeetingMaster, 'id' | 'datemeeting'> | null;
}

export type NewAlmaAttendance = Omit<IAlmaAttendance, 'id'> & { id: null };
