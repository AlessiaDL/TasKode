import {Component, EventEmitter, inject, Input, Output} from '@angular/core';
import {FormsModule} from '@angular/forms';
import {TaskService} from '../../../services/task.service';

@Component({
  selector: 'app-popup-create-task',
  imports: [FormsModule],
  templateUrl: './popup-create-task.html',
  styleUrl: './popup-create-task.css',
})
export class PopupCreateTask {
  @Input() teamId!: number;
  @Input() repoId!: number;
  @Input() repoName = '';
  @Output() created = new EventEmitter<void>();
  @Output() undo = new EventEmitter<void>();

  private taskService = inject(TaskService);

  newTask = { name: '', description: 'Nessuna descrizione', priority: 'LOW', difficulty: 'EASY', dueDate: '', branchName: '', status: 'TO_DO' };
  today = new Date().toISOString().split('T')[0];

  createTask() {
    if (!this.teamId || !this.repoId) return;
    this.taskService.addTask(this.teamId, this.repoId, this.newTask as any).subscribe({
      next: () => {
        this.newTask = { name: '', description: 'Nessuna descrizione', priority: 'LOW', difficulty: 'EASY', dueDate: '', branchName: '', status: 'TO_DO' };
        this.created.emit();
      }
    });
  }
}
