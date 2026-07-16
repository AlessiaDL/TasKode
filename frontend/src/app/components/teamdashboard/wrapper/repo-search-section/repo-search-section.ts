import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { Location, NgForOf, NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Window } from '../../window/window';
import { TaskCard } from '../../task-card/task-card';
import { TeamService } from '../../../../services/team.service';
import { Team } from '../../../../models/team.model';
import { Repo } from '../../../../models/repo.model';
import { Task } from '../../../../models/task.model';

@Component({
  selector: 'app-repo-search-section',
  imports: [NgForOf, NgIf, Window, TaskCard],
  templateUrl: './repo-search-section.html',
  styleUrl: './repo-search-section.css',
})
export class RepoSearchSection implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private teamService = inject(TeamService);
  private cdr = inject(ChangeDetectorRef);
  private location = inject(Location);

  team: Team | null = null;
  repo: Repo | null = null;
  teamId!: number;
  repoId!: number;
  results: Task[] = [];

  constructor() {
    const nav = this.router.getCurrentNavigation();
    this.results = (nav?.extras.state?.['results'] as Task[]) ?? [];
  }

  ngOnInit(): void {
    this.teamId = Number(this.route.parent!.parent!.snapshot.paramMap.get('id'));
    this.repoId = Number(this.route.parent!.snapshot.paramMap.get('repoId'));
    this.teamService.getTeamById(this.teamId).subscribe(team => {
      this.team = team;
      this.repo = team.repositories.find(r => r.id === this.repoId) ?? null;
      this.cdr.detectChanges();
    });
  }

  close(): void {
    this.router.navigate(['/team', this.teamId, 'repo', this.repoId]);
  }

  goBack(): void {
    this.location.back();
  }

  selectTask(task: Task): void {
    this.router.navigate(['/team', this.teamId, 'repo', this.repoId, 'task', task.id]);
  }
}
