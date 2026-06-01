import {ChangeDetectionStrategy, ChangeDetectorRef, Component} from '@angular/core';
import {ActivatedRoute} from '@angular/router';
import { inject } from '@angular/core';
import {DatePipe, NgClass, NgForOf, NgIf} from '@angular/common';
import {FormsModule} from '@angular/forms';
import {TeamService} from '../../services/team.service'
import {TaskService} from '../../services/task.service'
import {Team as TeamModel} from '../../models/team.model';
import {Repo} from '../../models/repo.model';
import {Task} from '../../models/task.model';
import {HistoryLog} from '../../models/history.model';
import {Role} from '../../models/enumerations/role.enum';
import {TeamMember} from '../../models/team-member.model';
import {UserService} from '../../services/user.service';
import {debounceTime, distinctUntilChanged, filter, Subject, switchMap} from 'rxjs';
import {User} from '../../models/user.model';

@Component({
  selector: 'app-team',
  changeDetection: ChangeDetectionStrategy.Eager,
  imports: [
    NgForOf,
    NgIf,
    NgClass,
    DatePipe,
    FormsModule,
  ],
  templateUrl: './team.html',
  styleUrl: './team.css',
})
export class Team {
  activeSection = 'tasks';
  team: TeamModel | null = null;
  selectedRepo: Repo | null = null;
  selectedTask: Task | null = null;
  teamHistory: HistoryLog[]=[];
  historyPage=0;
  historyTotalPages=0;
  historyLoading=false;
  userRole='';
  userUsername='';
  private keycloakId='';
  private route = inject(ActivatedRoute);
  searchResults: User[] = [];
  hasSearched = false;
  private searchUsername = new Subject<string>();
  showAddMemberPopup:boolean=false;
  showMyTasks = true;
  showAllTasks = true;
  showDoneTasks = false;
  showCreateTaskPopup = false;
  showFilters = false;
  filterResults: Task[] = [];
  newTask = { name: '', description: 'Nessuna descrizione', priority: 'LOW', difficulty: 'EASY', dueDate: '', branchName: '', status: 'TO_DO' };
  searchTask={ name: '', priority: '', difficulty: '', status: '', from: '', to: '', expiringDays: undefined as number|undefined };
  today = new Date().toISOString().split('T')[0];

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
    this.historyLoading = true;
    this.teamService.getTeamHistory(id,this.historyPage,15).subscribe({
      next:(data)=>{
        this.teamHistory=[...data.content];
        this.historyTotalPages=data.totalPages;
        this.historyLoading = false;
        this.cdr.detectChanges();
      }
    })
  }

  selectRepo(repo: Repo) {
    this.selectedRepo = repo;
    this.activeSection = 'repo';
  }

  selectTask(task: Task) {
    this.selectedTask = task;
    this.activeSection = 'task';
  }

  acceptTask(){
    if(!this.team || !this.selectedTask) return;
    this.taskService.acceptTask(this.team.id, this.selectedTask.id).subscribe({
      next: () => this.loadTeam(true)
    });
  }

  sendToReview(){
    if(!this.team || !this.selectedTask) return;
    this.taskService.goToReview(this.team.id, this.selectedTask.id).subscribe({
      next: () => this.loadTeam(true)
    });
  }

  approveReview(){
    if(!this.team || !this.selectedTask) return;
    this.taskService.approveReview(this.team.id, this.selectedTask.id).subscribe({
      next: () => this.loadTeam(true)
    });
  }

  rejectReview(){
    if(!this.team || !this.selectedTask) return;
    this.taskService.rejectReview(this.team.id, this.selectedTask.id).subscribe({
      next: () => this.loadTeam(true)
    });
  }
  cancelTask(){
    if(!this.team || !this.selectedTask) return;
    this.taskService.cancelTask(this.team.id, this.selectedTask.id).subscribe({
      next: () => {this.loadTeam(true); this.cdr.detectChanges();}
    });
  }

  createTask(){
    if(!this.team || !this.selectedRepo) return;
    this.taskService.addTask(this.team.id, this.selectedRepo.id, this.newTask as any).subscribe({
      next: () => {
        this.showCreateTaskPopup = false;
        this.newTask = { name: '', description: '', priority: 'LOW', difficulty: 'EASY', dueDate: '', branchName: '', status: 'TO_DO' };
        this.cdr.detectChanges();
        this.loadTeam(true);
      }
    });
  }


  changeRole(member: TeamMember, role: string): void {
    if (!this.team) return;
    this.teamService.changeMemberRole(this.team.id, member.user.keycloakId, role as Role).subscribe({
      next: () => this.loadTeam(true)
    });
  }

  priorityLabel(p: string): string {
    return ({ LOW: 'Bassa', MEDIUM: 'Media', HIGH: 'Alta' } as any)[p] ?? p;
  }

  difficultyLabel(d: string): string {
    return ({ EASY: 'Facile', MEDIUM: 'Media', HARD: 'Difficile' } as any)[d] ?? d;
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

  filterTasks():void{
    if(!this.team || !this.selectedRepo) return;
    this.taskService.filterTasks(
      this.team.id,this.selectedRepo.id,0,10,
      this.searchTask.status ||
      undefined,this.searchTask.priority ||
      undefined,this.searchTask.difficulty || undefined,
      this.searchTask.from || undefined,
      this.searchTask.to || undefined,
      this.searchTask.expiringDays || undefined,
      this.searchTask.name || undefined)
      .subscribe({ next: (data) => {
        this.filterResults = [...data.content];
        this.activeSection = 'search';
        this.cdr.detectChanges();
      } });
  }


}


