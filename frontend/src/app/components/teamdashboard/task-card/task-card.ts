import {Component, EventEmitter, Input, Output} from '@angular/core';
import{NgClass,NgIf} from '@angular/common'
import {Task} from '../../../models/task.model';

@Component({
  selector: 'app-task-card',
  imports: [NgClass],
  templateUrl: './task-card.html',
  styleUrl: './task-card.css',
})
export class TaskCard {
  @Input() task!: Task;
  @Output() selectedTask = new EventEmitter<Task>();

  get shortDescription(): string {
    const desc = this.task?.description ?? '';
    if (desc.length <= 60) return desc;
    const cut = desc.lastIndexOf(' ', 60);
    return desc.substring(0, cut > 0 ? cut : 60) + '...';
  }

  get statusLabel(): string {
    return ({ TO_DO: 'DA FARE', IN_PROGRESS: 'IN CORSO', REVIEW: 'IN REVISIONE', COMPLETED: 'COMPLETATO', CANCELLED: 'CANCELLATO' } as any)[this.task.status] ?? this.task.status;
  }
}
