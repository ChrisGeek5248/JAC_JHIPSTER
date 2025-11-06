import { IMember } from 'app/entities/member/member.model';
import { IMeetingMaster } from 'app/entities/meeting-master/meeting-master.model';

export interface IAttendance {
  id: number;
  isNew?: boolean | null;
  member?: Pick<IMember, 'id' | 'name'> | null;
  meetingMaster?: Pick<IMeetingMaster, 'id' | 'datemeeting'> | null;
}

export type NewAttendance = Omit<IAttendance, 'id'> & { id: null };
