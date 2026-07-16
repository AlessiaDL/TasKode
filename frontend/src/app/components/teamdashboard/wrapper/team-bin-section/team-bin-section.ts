import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Window } from '../../window/window';
import { WindowBin } from '../../window-bin/window-bin';
import { TeamService } from '../../../../services/team.service';
import { Team } from '../../../../models/team.model';
import { Repo } from '../../../../models/repo.model';

@Component({
  selector: 'app-team-bin-section',
  imports: [Window, WindowBin],
  templateUrl: './team-bin-section.html',
  styleUrl: './team-bin-section.css',
})
export class TeamBinSection implements OnInit {
  private route = inject(ActivatedRoute);
  private router = inject(Router);
  private teamService = inject(TeamService);
  private cdr = inject(ChangeDetectorRef);

  team: Team | null = null;
  teamId!: number;

  get cancelledRepositories(): Repo[] {
    return this.team?.repositories?.filter(r => r.status === 'CANCELLED') ?? [];
  }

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

  openRepo(repo: Repo): void {
    this.router.navigate(['/team', this.teamId, 'repo', repo.id]);
  }
}
