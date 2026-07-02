import {Component, EventEmitter, Input, Output} from '@angular/core';

@Component({
  selector: 'app-popup-are-you-sure',
  imports: [],
  templateUrl: './popup-are-you-sure.html',
  styleUrl: './popup-are-you-sure.css',
})
export class PopupAreYouSure {
  @Input() message!:string;
  @Output() executeAction=new EventEmitter<void>();
  @Output() close=new EventEmitter<void>();
}
