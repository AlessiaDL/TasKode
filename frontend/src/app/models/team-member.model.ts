import { User } from './user.model';
import { Team } from './team.model';
import { Role } from './enumerations/role.enum';

export interface TeamMember {
  id: number;
  user: User;
  team: Team;
  role: Role;
}
