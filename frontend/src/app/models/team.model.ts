
import { TeamMember } from './team-member.model';
import { Repo } from './repo.model';
export interface Team{
  id: number;
  name: String;
  members: TeamMember[];
  repositories: Repo[];
}
