import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Window } from '../../window/window';
import { WindowRepo } from '../../window-repo/window-repo';
import { PopupAreYouSure } from '../../popup-are-you-sure/popup-are-you-sure';
import { PopupCreateTask } from '../../popup-create-task/popup-create-task';
import { TeamService } from '../../../../services/team.service';
import { UserService } from '../../../../services/user.service';
import { Team } from '../../../../models/team.model';
import { Repo } from '../../../../models/repo.model';
import { Task } from '../../../../models/task.model';

@Component({
  selector: 'app-repo-section',
  imports: [NgIf, Window, WindowRepo, PopupAreYouSure, PopupCreateTask],
  templateUrl: './repo-section.html',
  styleUrl: './repo-section.css',
})
export class RepoSection implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private teamService = inject(TeamService);
  private userService = inject(UserService);
  private cdr = inject(ChangeDetectorRef);

  team: Team | null = null;
  repo: Repo | null = null;
  userRole = '';
  userUsername = '';
  teamId!: number;
  repoId!: number;
  showCreateTaskPopup = false;
  showCancelRepoPopup = false;

  ngOnInit(): void {
    this.teamId = Number(this.route.parent!.parent!.snapshot.paramMap.get('id'));
    this.route.parent!.paramMap.subscribe(params => {
      this.repoId = Number(params.get('repoId'));
      this.repo = null;
      this.reload();
    });
  }

  reload(): void {
    this.userService.syncMe().subscribe(user => {
      this.teamService.getTeamById(this.teamId).subscribe(team => {
        this.team = team;
        this.repo = team.repositories.find(r => r.id === this.repoId) ?? null;
        const member = team.members?.find(m => m.user.keycloakId === user.keycloakId);
        this.userRole = member?.role ?? '';
        this.userUsername = member?.user.username ?? '';
        this.cdr.detectChanges();
      });
    });
  }

  close(): void {
    this.router.navigate(['/team', this.teamId]);
  }

  selectTask(task: Task): void {
    this.router.navigate(['/team', this.teamId, 'repo', this.repoId, 'task', task.id]);
  }

  showSearch(results: Task[]): void {
    this.router.navigate(['/team', this.teamId, 'repo', this.repoId, 'search'], { state: { results } });
  }

  showHistory(): void {
    this.router.navigate(['/team', this.teamId, 'repo', this.repoId, 'history']);
  }

  cancelRepo(): void {
    if (!this.repo) return;
    this.teamService.cancelRepository(this.teamId, this.repo.id).subscribe({
      next: () => {
        this.showCancelRepoPopup = false;
        this.close();
      }
    });
  }
}
