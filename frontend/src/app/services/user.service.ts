import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { User } from '../models/user.model';
import {Task} from '../models/task.model';

@Injectable({
  providedIn: 'root'
})
export class UserService {

  private baseUrl = 'http://localhost:8081/users';

  constructor(private http: HttpClient) {}

  getAll(page: number, size: number): Observable<any> {
    return this.http.get(`${this.baseUrl}?page=${page}&size=${size}`);
  }

  getById(id: number): Observable<User> {
    return this.http.get<User>(`${this.baseUrl}/${id}`);
  }

  syncMe(): Observable<User> {
    return this.http.get<User>(`${this.baseUrl}/me`);
  }

  searchByUsername(username: string, page: number, size: number): Observable<any> {
    return this.http.get(`${this.baseUrl}/search?username=${username}&page=${page}&size=${size}`);
  }

  register(user: {username: string, email: string, password: string}): Observable<any> {
    return this.http.post(`${this.baseUrl}/register`, user);
  }

  getActiveTasks(): Observable<Task[]>{
    return this.http.get<Task[]>(`${this.baseUrl}/me/tasks/active`)
  }
}
