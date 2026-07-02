import { Component, EventEmitter, Input, Output } from '@angular/core';
import { NgClass } from '@angular/common';

@Component({
  selector: 'app-window',
  imports: [NgClass],
  templateUrl: './window.html',
  styleUrl: './window.css',
})
export class Window {
  @Input() title!: string;
  @Input() path!: string;
  @Input() leftArrowEnabled = false;
  @Input() rightArrowEnabled = false;
  @Input() titlebarClass = '';
  @Output() leftClick = new EventEmitter<void>();
  @Output() rightClick = new EventEmitter<void>();
  @Output() close = new EventEmitter<void>();
}
