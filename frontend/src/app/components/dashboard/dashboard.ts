import {ChangeDetectorRef, Component, OnInit} from '@angular/core';
import {TeamService} from '../../services/team.service';
import {TeamMember} from '../../models/team-member.model';
import {JsonPipe, NgForOf, NgIf} from '@angular/common';
import {TeamMemberService} from '../../services/team-member.service';
import {UserService} from '../../services/user.service';
import {TaskService} from '../../services/task.service';
import {Task} from '../../models/task.model';
import {Team} from '../../models/team.model';
import {Observable} from 'rxjs';
import {Router} from '@angular/router';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [NgForOf, NgIf],
  templateUrl: './dashboard.html',
  styleUrl: './dashboard.css'
})
export class Dashboard implements OnInit{
  teamMembers: TeamMember[] = []
  invitations: TeamMember[] = []
  currentTime: string = ''
  username: string = ''
  userActiveTasks: Task[] = []
  activeTasksCount: {[teamId: number]: number} = {}
  activeTab: string = 'inviti'
  newTeamName: string = '';


  constructor(private router: Router,
              private teamService: TeamService,
              private teamMemberService: TeamMemberService,
              private cdr: ChangeDetectorRef,
              private userService: UserService,
              private taskService: TaskService) {}

  ngOnInit() {
    setInterval(() => {
      this.currentTime = new Date().toLocaleTimeString('it-IT');
      this.cdr.detectChanges();
    }, 1000);

    this.userService.syncMe().subscribe(() => {
      this.loadTeams();
      this.teamMemberService.getPendingInvitations().subscribe(data => {
        this.invitations = data;
        this.cdr.detectChanges();
      });
      this.userService.getActiveTasks().subscribe(data => {
        this.userActiveTasks = data;
        this.cdr.detectChanges();
      });
    });
  }

  loadTeams() {
    this.teamService.getMyTeams().subscribe(data => {
      this.teamMembers = data;
      this.username = data[0].user.username;
      this.cdr.detectChanges();
      data.forEach(m =>
        this.taskService.getActiveTasksByTeam(m.team.id).subscribe(tasks => {
          this.activeTasksCount[m.team.id] = tasks.length;
          this.cdr.detectChanges();
        })
      );
    });
  }



  getActiveTasks(item: TeamMember): number {
    return this.activeTasksCount[item.team.id] ?? 0;
  }

  createTeam(name: string) {

    this.teamService.createTeam(name).subscribe(data => {this.newTeamName=data.name, this.loadTeams();});

  }

  acceptInvitation(teamId: number) {
    this.teamMemberService.acceptPendingInvitations(teamId).subscribe(() => {
      this.invitations = this.invitations.filter(inv => inv.team.id !== teamId);
      this.loadTeams();
      this.cdr.detectChanges();
    });
  }

  rejectInvitation(teamId: number) {
    this.teamMemberService.rejectPendingInvitations(teamId).subscribe(() => {
      this.invitations = this.invitations.filter(inv => inv.team.id !== teamId);
      this.cdr.detectChanges();
    });
  }

  teamRedirect(teamId:number){
    this.router.navigate(['/team', teamId]);
  }
}
