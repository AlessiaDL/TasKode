import { HistoryAction } from './enumerations/history-action.enum';

export interface HistoryLog {
  id: number;
  username: string;
  action: HistoryAction;
  entityType: string;
  entityId: number;
  details: string;
  createdAt: string;
  success: boolean;
}
