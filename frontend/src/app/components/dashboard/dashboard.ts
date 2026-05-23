import {ChangeDetectorRef, Component, OnInit} from '@angular/core';
import {TeamService} from '../../services/team.service';
import {TeamMember} from '../../models/team-member.model';
import {JsonPipe, NgForOf, NgIf} from '@angular/common';
import {TeamMemberService} from '../../services/team-member.service';
import {UserService} from '../../services/user.service';
import {TaskService} from '../../services/task.service';
import {Task} from '../../models/task.model';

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

  constructor(private teamService: TeamService,
              private teamMemberService: TeamMemberService,
              private cdr: ChangeDetectorRef,
              private userService: UserService,
              private taskService: TaskService) {}

  ngOnInit() {
    this.teamService.getMyTeams().subscribe
    (data => {
      this.teamMembers = data;
      this.username = data[0].user.username;

      data.forEach(m =>
        this.taskService.getActiveTasksByTeam(m.team.id).subscribe(tasks =>
          this.activeTasksCount[m.team.id] = tasks.length
        )

      );
    });

    this.teamMemberService.getPendingInvitations().subscribe(data => this.invitations = data);

    setInterval(() => {
      this.currentTime = new Date().toLocaleTimeString('it-IT');
      this.cdr.detectChanges();
    }, 1000);

    this.userService.getActiveTasks().subscribe(data => this.userActiveTasks = data);
  }

  getActiveTasks(item: TeamMember): number {
    return this.activeTasksCount[item.team.id] ?? 0;
  }
}
