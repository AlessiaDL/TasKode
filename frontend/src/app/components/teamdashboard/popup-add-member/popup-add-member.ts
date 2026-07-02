import {ChangeDetectorRef, Component, EventEmitter, inject, Input, OnInit, Output} from '@angular/core';
import {NgForOf, NgIf} from '@angular/common';
import {User} from '../../../models/user.model';
import {TeamService} from '../../../services/team.service';
import {debounceTime, distinctUntilChanged, filter, Subject, switchMap} from 'rxjs';
import {UserService} from '../../../services/user.service';

@Component({
  selector: 'app-popup-add-member',
  imports: [NgForOf, NgIf],
  templateUrl: './popup-add-member.html',
  styleUrl: './popup-add-member.css',
})
export class PopupAddMember implements OnInit {
  @Input() teamId!: number;
  @Output() memberAdded = new EventEmitter<void>();
  @Output() undo = new EventEmitter<void>();

  searchResults: User[] = [];
  hasSearched = false;
  private searchUsername = new Subject<string>();

  private teamService = inject(TeamService);
  private userService = inject(UserService);
  private cdr = inject(ChangeDetectorRef);

  ngOnInit(){
    this.searchUsername.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      filter(query => query.trim().length >= 2),
      switchMap(query => this.userService.searchByUsername(query, 0, 10))
    ).subscribe(data => { this.searchResults = data.content; this.hasSearched = true; this.cdr.detectChanges(); });
  }

  addMember(user:User): void{
    this.teamService.addMember(user.keycloakId,this.teamId).subscribe({
      next: () => {
        this.searchResults=[];
        this.hasSearched = false;
        this.memberAdded.emit();
      }
    })
  }

  onSearch(value: string) {
    this.searchResults = [];
    this.searchUsername.next(value);
  }
}
