import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Task } from '../models/task.model';
import { Status } from '../models/enumerations/status.enum';
import { Priority } from '../models/enumerations/priority.enum';
import { Difficulty } from '../models/enumerations/difficulty.enum';

@Injectable({
  providedIn: 'root'
})
export class TaskService {

  private baseUrl = 'http://localhost:8081/teams';

  constructor(private http: HttpClient) {}

  addTask(teamId: number, repoId: number, task: Task): Observable<Task> {
    return this.http.post<Task>(`${this.baseUrl}/${teamId}/tasks/${repoId}`, task);
  }

  acceptTask(teamId: number, taskId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/tasks/${taskId}/accept`, {});
  }

  goToReview(teamId: number, taskId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/tasks/${taskId}/review`, {});
  }

  approveReview(teamId: number, taskId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/tasks/${taskId}/approve`, {});
  }

  rejectReview(teamId: number, taskId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/tasks/${taskId}/reject`, {});
  }

  cancelTask(teamId: number, taskId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/tasks/${taskId}/cancel`, {});
  }

  getActiveTasksByRepo(teamId: number, repoId: number): Observable<Task[]> {
    return this.http.get<Task[]>(`${this.baseUrl}/${teamId}/tasks/repo/${repoId}/active`);
  }

  getActiveTasksByTeam(teamId: number): Observable<Task[]> {
    return this.http.get<Task[]>(`${this.baseUrl}/${teamId}/tasks/active`);
  }

  filterTasks(teamId: number, repoId: number,
              page: number = 0, size: number = 20,
              status?: Status, priority?: Priority, difficulty?: Difficulty,
              from?: string, to?: string, expiringDays?: number): Observable<any> {

    let params = new HttpParams();
    params = params.set('repo', repoId);
    params = params.set('page', page);
    params = params.set('size', size);

    if (status) params = params.set('status', status);
    if (priority) params = params.set('priority', priority);
    if (difficulty) params = params.set('difficulty', difficulty);
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    if (expiringDays !== undefined) params = params.set('expiringDays', expiringDays);

    return this.http.get(`${this.baseUrl}/${teamId}/tasks`, { params });
  }
}
