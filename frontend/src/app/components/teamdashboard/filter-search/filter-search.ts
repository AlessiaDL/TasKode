import {Component, EventEmitter, inject, Input, Output} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {TaskService} from '../../../services/task.service';
import {Task} from '../../../models/task.model';

@Component({
  selector: 'app-filter-search',
  imports: [FormsModule],
  templateUrl: './filter-search.html',
  styleUrl: './filter-search.css',
})
export class FilterSearch {
  @Input() teamId!: number;
  @Input() repoId!: number;
  @Output() results = new EventEmitter<Task[]>();

  private taskService = inject(TaskService);

  searchTask = { name: '', priority: '', difficulty: '', status: '', from: '', to: '', expiringDays: undefined as number | undefined };

  filterTasks(): void {
    this.taskService.filterTasks(
      this.teamId, this.repoId, 0, 10,
      this.searchTask.status || undefined,
      this.searchTask.priority || undefined,
      this.searchTask.difficulty || undefined,
      this.searchTask.from || undefined,
      this.searchTask.to || undefined,
      this.searchTask.expiringDays || undefined,
      this.searchTask.name || undefined
    ).subscribe({ next: (data) => this.results.emit(data.content) });
  }

  reset(): void {
    this.searchTask = { name: '', priority: '', difficulty: '', status: '', from: '', to: '', expiringDays: undefined };
  }
}
