import {Component, EventEmitter, inject, Input, Output} from '@angular/core';
import {DatePipe, NgClass, NgIf} from '@angular/common';
import {Task} from '../../../models/task.model';
import {TaskService} from '../../../services/task.service';

@Component({
  selector: 'app-window-task-details',
  imports: [NgIf, NgClass, DatePipe],
  templateUrl: './window-task-details.html',
  styleUrl: './window-task-details.css',
})
export class WindowTaskDetails {
  @Input() selectedTask!: Task;
  @Input() teamId!: number;
  @Input() userRole = '';
  @Input() userUsername = '';
  @Input() repoUrl: string | undefined;
  @Input() repoCancelled = false;
  @Output() reload = new EventEmitter<void>();

  private taskService = inject(TaskService);

  acceptTask() {
    if (!this.teamId || !this.selectedTask) return;
    this.taskService.acceptTask(this.teamId, this.selectedTask.id).subscribe({
      next: () => this.reload.emit()
    });
  }

  sendToReview() {
    if (!this.teamId || !this.selectedTask) return;
    this.taskService.goToReview(this.teamId, this.selectedTask.id).subscribe({
      next: () => this.reload.emit()
    });
  }

  approveReview() {
    if (!this.teamId || !this.selectedTask) return;
    this.taskService.approveReview(this.teamId, this.selectedTask.id).subscribe({
      next: () => this.reload.emit()
    });
  }

  rejectReview() {
    if (!this.teamId || !this.selectedTask) return;
    this.taskService.rejectReview(this.teamId, this.selectedTask.id).subscribe({
      next: () => this.reload.emit()
    });
  }

  cancelTask() {
    if (!this.teamId || !this.selectedTask) return;
    this.taskService.cancelTask(this.teamId, this.selectedTask.id).subscribe({
      next: () => this.reload.emit()
    });
  }

  priorityLabel(p: string): string {
    return ({ LOW: 'Bassa', MEDIUM: 'Media', HIGH: 'Alta' } as any)[p] ?? p;
  }

  difficultyLabel(d: string): string {
    return ({ EASY: 'Facile', MEDIUM: 'Media', HARD: 'Difficile' } as any)[d] ?? d;
  }

  statusLabel(s: string): string {
    return ({ TO_DO: 'DA FARE', IN_PROGRESS: 'IN CORSO', REVIEW: 'IN REVISIONE', COMPLETED: 'COMPLETATO', CANCELLED: 'CANCELLATO' } as any)[s] ?? s;
  }
}
