import { Repo } from './repo.model';
import { TeamMember } from './team-member.model';
import { Status } from './enumerations/status.enum';
import { Priority } from './enumerations/priority.enum';
import { Difficulty } from './enumerations/difficulty.enum';

export interface Task {
  id: number;
  repository: Repo;
  name: string;
  description?: string;
  status: Status;
  priority: Priority;
  difficulty: Difficulty;
  dueDate?: string;
  createdAt: string;
  branchName?: string;
  assigner: TeamMember;
  assignedTo?: TeamMember;
}
