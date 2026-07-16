import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Window } from '../../window/window';
import { WindowTaskDetails } from '../../window-task-details/window-task-details';
import { TeamService } from '../../../../services/team.service';
import { UserService } from '../../../../services/user.service';
import { Team } from '../../../../models/team.model';
import { Repo } from '../../../../models/repo.model';
import { Task } from '../../../../models/task.model';

@Component({
  selector: 'app-repo-task-section',
  imports: [NgIf, Window, WindowTaskDetails],
  templateUrl: './repo-task-section.html',
  styleUrl: './repo-task-section.css',
})
export class RepoTaskSection implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private teamService = inject(TeamService);
  private userService = inject(UserService);
  private cdr = inject(ChangeDetectorRef);

  team: Team | null = null;
  repo: Repo | null = null;
  task: Task | null = null;
  userRole = '';
  userUsername = '';
  teamId!: number;
  repoId!: number;
  taskId!: number;

  ngOnInit(): void {
    this.teamId = Number(this.route.parent!.parent!.snapshot.paramMap.get('id'));
    this.repoId = Number(this.route.parent!.snapshot.paramMap.get('repoId'));
    this.taskId = Number(this.route.snapshot.paramMap.get('taskId'));
    this.reload();
  }

  reload(): void {
    this.userService.syncMe().subscribe(user => {
      this.teamService.getTeamById(this.teamId).subscribe(team => {
        this.team = team;
        this.repo = team.repositories.find(r => r.id === this.repoId) ?? null;
        this.task = this.repo?.tasks?.find(t => t.id === this.taskId) ?? null;
        const member = team.members?.find(m => m.user.keycloakId === user.keycloakId);
        this.userRole = member?.role ?? '';
        this.userUsername = member?.user.username ?? '';
        this.cdr.detectChanges();
      });
    });
  }

  close(): void {
    this.router.navigate(['/team', this.teamId, 'repo', this.repoId]);
  }
}
