import {ChangeDetectorRef, Component} from '@angular/core';
import {ActivatedRoute, Router, RouterOutlet} from '@angular/router';
import { inject } from '@angular/core';
import {NgForOf} from '@angular/common';
import {TeamService} from '../../services/team.service'
import {Team} from '../../models/team.model';
import {Repo} from '../../models/repo.model';
import {UserService} from '../../services/user.service';

@Component({
  selector: 'app-team',
  imports: [
    NgForOf,
    RouterOutlet
  ],
  templateUrl: './teamdashboard.html',
  styleUrl: './teamdashboard.css',
})
export class TeamDashboard {
  team: Team | null = null;
  private keycloakId='';
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  constructor(private teamService: TeamService, private cdr: ChangeDetectorRef, private userService: UserService) {}

  get activeRepositories(): Repo[] {
    return this.team?.repositories?.filter(r => r.status !== 'CANCELLED') ?? [];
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
        this.cdr.detectChanges();
      }
    });
  }

  selectRepo(repo: Repo) {
    this.router.navigate(['repo', repo.id], { relativeTo: this.route });
  }

  openSection(section: string): void {
    this.router.navigate([section], { relativeTo: this.route });
  }
}


