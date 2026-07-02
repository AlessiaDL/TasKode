import {Component, inject, ChangeDetectorRef, EventEmitter, Input, OnInit, Output} from '@angular/core';
import {DatePipe, NgClass, NgForOf, NgIf} from '@angular/common';
import {TeamService} from '../../../services/team.service';
import {HistoryLog} from '../../../models/history.model';

@Component({
  selector: 'app-window-history',
  imports: [NgForOf, NgIf, DatePipe, NgClass],
  templateUrl: './window-history.html',
  styleUrl: './window-history.css',
})
export class WindowHistory implements OnInit {
  @Input() type: 'team' | 'repo' = 'team';
  @Input() teamId!: number;
  @Input() repoId?: number;
  @Output() loaded = new EventEmitter<void>();

  logs: HistoryLog[] = [];
  historyPage = 0;
  historyTotalPages = 0;

  private teamService = inject(TeamService);
  private cdr = inject(ChangeDetectorRef);

  ngOnInit() { this.loadHistory(); }

  loadHistory() {
    const obs = this.type === 'team'
      ? this.teamService.getTeamHistory(this.teamId, this.historyPage, 15)
      : this.teamService.getRepoHistory(this.teamId, this.repoId!, this.historyPage, 15);

    obs.subscribe(data => {
      this.logs = data.content;
      this.historyTotalPages = data.totalPages;
      this.cdr.detectChanges();
      this.loaded.emit();
    });
  }

  prevPage() { this.historyPage--; this.loadHistory(); }
  nextPage() { this.historyPage++; this.loadHistory(); }
}
