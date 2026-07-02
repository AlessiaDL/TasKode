import {Component, EventEmitter, Input, Output} from '@angular/core';
import {NgForOf, NgIf} from '@angular/common';
import {Repo} from '../../../models/repo.model';

@Component({
  selector: 'app-window-bin',
  imports: [NgIf, NgForOf],
  templateUrl: './window-bin.html',
  styleUrl: './window-bin.css',
})
export class WindowBin {
  @Input() cancelledRepositories: Repo[] = [];
  @Output() repoSelected = new EventEmitter<Repo>();
}
