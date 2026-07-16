import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { NgForOf, NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { ToastrService } from 'ngx-toastr';
import { Window } from '../window/window';
import { PopupAddMember } from '../popup-add-member/popup-add-member';
import { PopupAreYouSure } from '../popup-are-you-sure/popup-are-you-sure';
import { TeamService } from '../../../services/team.service';
import { UserService } from '../../../services/user.service';
import { Team } from '../../../models/team.model';
import { TeamMember } from '../../../models/team-member.model';
import { Role } from '../../../models/enumerations/role.enum';

@Component({
  selector: 'app-team-members',
  imports: [NgForOf, NgIf, Window, PopupAddMember, PopupAreYouSure],
  templateUrl: './team-members.html',
  styleUrl: './team-members.css',
})
export class TeamMembers implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private teamService = inject(TeamService);
  private userService = inject(UserService);
  private toastr = inject(ToastrService);
  private cdr = inject(ChangeDetectorRef);

  team: Team | null = null;
  userRole = '';
  showAddMemberPopup = false;
  showRemoveMemberPopup = false;
  memberToRemove: TeamMember | null = null;
  teamId!: number;

  get visibleMembers(): TeamMember[] {
    return this.team?.members?.filter(m => m.role !== Role.REMOVED) ?? [];
  }

  ngOnInit(): void {
    this.teamId = Number(this.route.snapshot.paramMap.get('id'));
    this.reload();
  }

  close(): void {
    this.router.navigate(['/team', this.teamId]);
  }

  changeRole(member: TeamMember, role: string): void {
    if (!this.team) return;
    this.teamService.changeMemberRole(this.team.id, member.user.keycloakId, role as Role).subscribe({
      next: () => this.reload()
    });
  }

  confirmRemoveMember(member: TeamMember): void {
    this.memberToRemove = member;
    this.showRemoveMemberPopup = true;
  }

  removeMember(): void {
    if (!this.team || !this.memberToRemove) return;
    const keycloakId = this.memberToRemove.user.keycloakId;
    this.teamService.removeMember(keycloakId, this.team.id).subscribe({
      next: () => {
        this.team!.members = this.team!.members.filter(m => m.user.keycloakId !== keycloakId);
        this.toastr.success('Membro rimosso con successo');
        this.showRemoveMemberPopup = false;
        this.memberToRemove = null;
        this.cdr.detectChanges();
      }
    });
  }

  reload(): void {
    const teamId = Number(this.route.snapshot.paramMap.get('id'));
    this.userService.syncMe().subscribe(user => {
      this.teamService.getTeamById(teamId).subscribe(team => {
        this.team = team;
        const member = team.members?.find(m => m.user.keycloakId === user.keycloakId);
        this.userRole = member?.role ?? '';
        this.cdr.detectChanges();
      });
    });
  }
}
