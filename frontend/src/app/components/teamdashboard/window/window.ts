import { Component, EventEmitter, Input, Output } from '@angular/core';
import { NgClass, NgIf } from '@angular/common';

@Component({
  selector: 'app-window',
  imports: [NgClass, NgIf],
  templateUrl: './window.html',
  styleUrl: './window.css',
})
export class Window {
  @Input() title!: string;
  @Input() path!: string;
  @Input() leftArrowEnabled = false;
  @Input() rightArrowEnabled = false;
  @Input() titlebarClass = '';
  @Input() loading = false;
  @Output() leftClick = new EventEmitter<void>();
  @Output() rightClick = new EventEmitter<void>();
  @Output() close = new EventEmitter<void>();
}
