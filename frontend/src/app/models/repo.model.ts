import { Team } from './team.model';
import { Task } from './task.model';
import { RepoStatus } from './enumerations/repo-status.enum';

export interface Repo {
  id: number;
  url: string;
  team: Team;
  tasks: Task[];
  status: RepoStatus;
  name: string;
}
