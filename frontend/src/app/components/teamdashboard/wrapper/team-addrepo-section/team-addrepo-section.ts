import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Window } from '../../window/window';
import { WindowNewRepo } from '../../window-new-repo/window-new-repo';
import { TeamService } from '../../../../services/team.service';
import { Team } from '../../../../models/team.model';

@Component({
  selector: 'app-team-addrepo-section',
  imports: [NgIf, Window, WindowNewRepo],
  templateUrl: './team-addrepo-section.html',
  styleUrl: './team-addrepo-section.css',
})
export class TeamAddRepoSection implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private teamService = inject(TeamService);
  private cdr = inject(ChangeDetectorRef);

  team: Team | null = null;
  teamId!: number;

  ngOnInit(): void {
    this.teamId = Number(this.route.snapshot.paramMap.get('id'));
    this.teamService.getTeamById(this.teamId).subscribe(team => {
      this.team = team;
      this.cdr.detectChanges();
    });
  }

  close(): void {
    this.router.navigate(['/team', this.teamId]);
  }

  onRepoCreated(url: string): void {
    this.teamService.getTeamById(this.teamId).subscribe(team => {
      const repo = team.repositories.find(r => r.url === url);
      if (repo) {
        this.router.navigate(['/team', this.teamId, 'repo', repo.id]);
      }
    });
  }
}
