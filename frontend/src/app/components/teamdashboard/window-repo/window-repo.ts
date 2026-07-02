import {Component, EventEmitter, Input, Output} from '@angular/core';
import {NgForOf, NgIf} from '@angular/common';
import {Repo} from '../../../models/repo.model';
import {Task} from '../../../models/task.model';
import {TaskCard} from '../task-card/task-card';
import {ExpandableTaskSection} from '../expandable-task-section/expandable-task-section';
import {FilterSearch} from '../filter-search/filter-search';

@Component({
  selector: 'app-window-repo',
  imports: [NgIf, NgForOf, TaskCard, ExpandableTaskSection, FilterSearch],
  templateUrl: './window-repo.html',
  styleUrl: './window-repo.css',
})
export class WindowRepo {
  @Input() repo!: Repo;
  @Input() teamId!: number;
  @Input() userUsername!: string;
  @Input() userRole!: string;

  @Output() taskSelected = new EventEmitter<Task>();
  @Output() results = new EventEmitter<Task[]>();
  @Output() createTask = new EventEmitter<void>();
  @Output() showHistory = new EventEmitter<void>();
  @Output() cancelRepo = new EventEmitter<void>();
}
