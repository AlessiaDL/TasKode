import {ChangeDetectionStrategy, ChangeDetectorRef, Component} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import { inject } from '@angular/core';
import {ToastrService} from 'ngx-toastr';
import {NgForOf, NgIf} from '@angular/common';
import {TeamService} from '../../services/team.service'
import {Team} from '../../models/team.model';
import {Repo} from '../../models/repo.model';
import {Task} from '../../models/task.model';
import {Role} from '../../models/enumerations/role.enum';
import {TeamMember} from '../../models/team-member.model';
import {UserService} from '../../services/user.service';
import {TaskCard} from './task-card/task-card';
import {Window} from './window/window';
import {WindowRepo} from './window-repo/window-repo';
import {WindowTaskDetails} from './window-task-details/window-task-details';
import {PopupCreateTask} from './popup-create-task/popup-create-task';
import {WindowHistory} from './window-history/window-history';
import {PopupAddMember} from './popup-add-member/popup-add-member';
import {WindowNewRepo} from './window-new-repo/window-new-repo';
import {PopupAreYouSure} from './popup-are-you-sure/popup-are-you-sure';
import {WindowBin} from './window-bin/window-bin';

@Component({
  selector: 'app-team',
  changeDetection: ChangeDetectionStrategy.Eager,
  imports: [
    NgForOf,
    NgIf,
    TaskCard,
    Window,
    WindowRepo,
    WindowTaskDetails,
    PopupCreateTask,
    WindowHistory,
    PopupAddMember,
    WindowNewRepo,
    PopupAreYouSure,
    WindowBin
  ],
  templateUrl: './teamdashboard.html',
  styleUrl: './teamdashboard.css',
})
export class TeamDashboard {
  activeSection = 'tasks';
  team: Team | null = null;
  selectedRepoId: number | null = null;
  selectedTaskId: number | null = null;
  userRole='';
  userUsername='';
  private keycloakId='';
  private route = inject(ActivatedRoute);
  showAddMemberPopup:boolean=false;
  showCreateTaskPopup = false;
  showCancelRepoPopup:boolean=false;
  filterResults: Task[] = [];
  showRemoveMemberPopup = false;
  memberToRemove: TeamMember | null = null;

  private toastr = inject(ToastrService);

  constructor(private teamService: TeamService, private cdr: ChangeDetectorRef, private userService: UserService) {}

  get selectedRepo(): Repo | null {
    return this.team?.repositories?.find(r => r.id === this.selectedRepoId) ?? null;
  }

  get selectedTask(): Task | null {
    return this.selectedRepo?.tasks?.find(t => t.id === this.selectedTaskId) ?? null;
  }

  get activeRepositories(): Repo[] {
    return this.team?.repositories?.filter(r => r.status !== 'CANCELLED') ?? [];
  }

  get cancelledRepositories(): Repo[] {
    return this.team?.repositories?.filter(r => r.status === 'CANCELLED') ?? [];
  }

  ngOnInit(){
    this.userService.syncMe().subscribe(user => {
      this.keycloakId = user.keycloakId;
      this.loadTeam();
    });

  }

  loadTeam(){
    const id = Number(this.route.snapshot.params['id']);
    this.teamService.getTeamById(id).subscribe({
      next: (data) => {
        this.team = data;
        const member = data.members?.find(
          m => m.user.keycloakId === this.keycloakId);
        this.userRole = member?.role ?? '';
        this.userUsername = member?.user.username ?? '';
        this.cdr.detectChanges();
      }
    });
  }

  onHistoryLoaded() { this.cdr.detectChanges(); }

  displayFilterResults(results: Task[]): void {
    this.filterResults = results;
    this.activeSection = 'search';
    this.cdr.detectChanges();
  }

  selectRepo(repo: Repo) {
    this.selectedRepoId = repo.id;
    this.activeSection = 'repo';
  }

  selectTask(task: Task) {
    this.selectedTaskId = task.id;
    this.activeSection = 'task';
  }


  changeRole(member: TeamMember, role: string): void {
    if (!this.team) return;
    this.teamService.changeMemberRole(this.team.id, member.user.keycloakId, role as Role).subscribe({
      next: () => this.loadTeam()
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

  cancelRepository(repoId: number): void {
    if (!this.team) return;
    this.teamService.cancelRepository(this.team.id, repoId).subscribe({
      next: () => {
        this.activeSection = '';
        this.team!.repositories = this.team!.repositories.filter(r => r.id !== repoId);
        this.cdr.detectChanges();
      }
    });
  }



}


