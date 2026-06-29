import {ChangeDetectionStrategy, ChangeDetectorRef, Component} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import { inject } from '@angular/core';
import {DatePipe, NgClass, NgForOf, NgIf} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {TeamService} from '../../services/team.service'
import {TaskService} from '../../services/task.service'
import {Team} from '../../models/team.model';
import {Repo} from '../../models/repo.model';
import {Task} from '../../models/task.model';
import {HistoryLog} from '../../models/history.model';
import {Role} from '../../models/enumerations/role.enum';
import {TeamMember} from '../../models/team-member.model';
import {UserService} from '../../services/user.service';
import {debounceTime, distinctUntilChanged, filter, Subject, switchMap} from 'rxjs';
import {User} from '../../models/user.model';
import {TaskCard} from './task-card/task-card';
import {Window} from './window/window';
import {WindowRepo} from './window-repo/window-repo';
import {WindowTaskDetails} from './window-task-details/window-task-details';
import {PopupCreateTask} from './popup-create-task/popup-create-task';

@Component({
  selector: 'app-team',
  changeDetection: ChangeDetectionStrategy.Eager,
  imports: [
    NgForOf,
    NgIf,
    NgClass,
    DatePipe,
    FormsModule,
    TaskCard,
    Window,
    WindowRepo,
    WindowTaskDetails,
    PopupCreateTask
  ],
  templateUrl: './team.html',
  styleUrl: './team.css',
})
export class TeamDashboard {
  activeSection = 'tasks';
  team: Team | null = null;
  selectedRepo: Repo | null = null;
  selectedTask: Task | null = null;
  teamHistory: HistoryLog[]=[];
  repoHistory: HistoryLog[]=[];
  historyPage=0;
  historyTotalPages=0;
  userRole='';
  userUsername='';
  private keycloakId='';
  private route = inject(ActivatedRoute);
  searchResults: User[] = [];
  hasSearched = false;
  private searchUsername = new Subject<string>();
  showAddMemberPopup:boolean=false;
  showCreateTaskPopup = false;
  filterResults: Task[] = [];
  historyLoading = false;

  constructor(private teamService: TeamService, private taskService: TaskService, private cdr: ChangeDetectorRef, private userService: UserService) {}

  ngOnInit(){
    this.userService.syncMe().subscribe(user => {
      this.keycloakId = user.keycloakId;
      this.loadTeam();
    });


    this.searchUsername.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      filter(query => query.trim().length >= 2),
      switchMap(query => this.userService.searchByUsername(query, 0, 10))
    ).subscribe(data => { this.searchResults = data.content; this.hasSearched = true; this.cdr.detectChanges(); });
  }

  loadTeam(keepSelection = false){
    const id = Number(this.route.snapshot.params['id']);
    const prevRepoId = this.selectedRepo?.id;
    const prevTaskId = this.selectedTask?.id;
    this.teamService.getTeamById(id).subscribe({
      next: (data) => {
        this.team = data;
        const member = data.members?.find(
          m => m.user.keycloakId === this.keycloakId);
        this.userRole = member?.role ?? '';
        this.userUsername = member?.user.username ?? '';
        if (keepSelection) {
          this.selectedRepo = data.repositories?.find(r => r.id === prevRepoId) ?? null;
          this.selectedTask = this.selectedRepo?.tasks?.find(t => t.id === prevTaskId) ?? null;
        }
        this.cdr.detectChanges();
      }
    });
  }

  loadTeamHistory(){
    const id = Number(this.route.snapshot.params['id']);
    this.teamService.getTeamHistory(id,this.historyPage,15).subscribe({
      next:(data)=>{
        this.teamHistory=[...data.content];
        this.historyTotalPages=data.totalPages;
        this.cdr.detectChanges();
      }
    })
  }

  loadRepoHistory(){
    const id = Number(this.route.snapshot.params['id']);
    this.historyLoading = true;
    if(!this.selectedRepo) return;
    this.teamService.getRepoHistory(id,this.selectedRepo?.id,this.historyPage,15).subscribe({
      next:(data)=>{
        this.repoHistory=[...data.content];
        this.historyTotalPages=data.totalPages;
        this.historyLoading = false;
        this.cdr.detectChanges();
      }
    })
  }

  displayFilterResults(results: Task[]): void {
    this.filterResults = results;
    this.activeSection = 'search';
    this.cdr.detectChanges();
  }

  selectRepo(repo: Repo) {
    this.selectedRepo = null;
    this.cdr.detectChanges();
    this.selectedRepo = repo;
    this.activeSection = 'repo';
  }

  selectTask(task: Task) {
    this.selectedTask = task;
    this.activeSection = 'task';
  }


  changeRole(member: TeamMember, role: string): void {
    if (!this.team) return;
    this.teamService.changeMemberRole(this.team.id, member.user.keycloakId, role as Role).subscribe({
      next: () => this.loadTeam(true)
    });
  }

  onSearch(value: string) {
    this.searchResults = [];
    this.searchUsername.next(value);
  }

  addMember(user:User): void{
    if(!this.team) return;
    this.teamService.addMember(user.keycloakId,this.team.id).subscribe({
      next: () => {
        this.searchResults=[];
        this.hasSearched = false;
        this.showAddMemberPopup = false;
        this.loadTeam(true);
      }
    })
  }




}


