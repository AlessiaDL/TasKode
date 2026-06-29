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
}
