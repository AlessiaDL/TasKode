import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Window } from '../../window/window';
import { WindowHistory } from '../../window-history/window-history';
import { TeamService } from '../../../../services/team.service';
import { Team } from '../../../../models/team.model';
import { Repo } from '../../../../models/repo.model';

@Component({
  selector: 'app-repo-history-section',
  imports: [NgIf, Window, WindowHistory],
  templateUrl: './repo-history-section.html',
  styleUrl: './repo-history-section.css',
})
export class RepoHistorySection implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private teamService = inject(TeamService);
  private cdr = inject(ChangeDetectorRef);

  team: Team | null = null;
  repo: Repo | null = null;
  teamId!: number;
  repoId!: number;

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
}
