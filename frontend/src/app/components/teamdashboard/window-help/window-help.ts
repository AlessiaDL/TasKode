import { Component, inject } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { Window } from '../window/window';

@Component({
  selector: 'app-window-help',
  imports: [Window],
  templateUrl: './window-help.html',
  styleUrl: './window-help.css',
})
export class WindowHelp {
  private route = inject(ActivatedRoute);
  private router = inject(Router);

  teamId = Number(this.route.snapshot.paramMap.get('id'));

  close(): void {
    this.router.navigate(['/team', this.teamId]);
  }
}
