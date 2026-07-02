import {Component, EventEmitter, Input, Output} from '@angular/core';
import {NgForOf, NgIf} from '@angular/common';
import {TeamMember} from '../../../models/team-member.model';

@Component({
  selector: 'app-sidebar',
  imports: [NgForOf, NgIf],
  templateUrl: './sidebar.html',
  styleUrl: './sidebar.css',
})
export class Sidebar {
  @Input() invitations: TeamMember[] = [];
  @Output() acceptInvitation = new EventEmitter<number>();
  @Output() rejectInvitation = new EventEmitter<number>();
  @Output() createTeam = new EventEmitter<string>();

  activeTab = 'inviti';
  newTeamName = '';

  onCreateTeam() {
    this.createTeam.emit(this.newTeamName);
    this.newTeamName = '';
  }
}
