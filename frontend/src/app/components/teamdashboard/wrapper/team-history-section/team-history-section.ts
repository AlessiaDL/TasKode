import { ChangeDetectorRef, Component, OnInit, inject } from '@angular/core';
import { NgIf } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { Window } from '../../window/window';
import { WindowHistory } from '../../window-history/window-history';
import { TeamService } from '../../../../services/team.service';
import { Team } from '../../../../models/team.model';

@Component({
  selector: 'app-team-history-section',
  imports: [NgIf, Window, WindowHistory],
  templateUrl: './team-history-section.html',
  styleUrl: './team-history-section.css',
})
export class TeamHistorySection implements OnInit {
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

  onHistoryLoaded(): void {
    this.cdr.detectChanges();
  }
}
