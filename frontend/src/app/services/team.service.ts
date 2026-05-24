import { Injectable } from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import { Observable } from 'rxjs';
import { User } from '../models/user.model';
import {Repo} from '../models/repo.model';
import {Role} from '../models/enumerations/role.enum';
import {TeamMember} from '../models/team-member.model';

@Injectable({providedIn: 'root'})
export class TeamService{
  private baseUrl='http://localhost:8081/teams';

  constructor(private http: HttpClient) {}

  createTeam(name: string): Observable<any> {
    return this.http.post(`${this.baseUrl}?name=${name}`, {});
  }

  addMember(userId: number,teamId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/members/${userId}`, {});
  }

  removeMember(userId: number,teamId: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/${teamId}/members/${userId}`, {});
  }

  changeMemberRole(teamId: number, userId: number, role: Role): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/members/${userId}/role?role=${role}`, {});
  }

  addRepository(teamId: number, repoURL: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/repositories?repoURL=${repoURL}`, {});
  }

  cancelRepository(teamId: number, repoId: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/${teamId}/repositories?repoId=${repoId}`);
  }

  getRepositories(teamId: number): Observable<Repo[]> {
    return this.http.get<Repo[]>(`${this.baseUrl}/${teamId}/repositories`);
  }

  getMyTeams(): Observable<TeamMember[]> {
    return this.http.get<TeamMember[]>(`${this.baseUrl}/my`);
  }

  getTeamHistory(teamId: number, page: number = 0, size: number = 20,
                 action?: string, username?: string, success?: boolean,
                 from?: string, to?: string): Observable<any> {
    let params = new HttpParams();
    params = params.set('page', page);
    params = params.set('size', size);
    if (action) params = params.set('action', action);
    if (username) params = params.set('username', username);
    if (success !== undefined) params = params.set('success', success);
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    return this.http.get(`${this.baseUrl}/${teamId}/history`, { params });
  }

  getRepoHistory(teamId: number, repoId: number, page: number = 0, size: number = 20,
                 action?: string, username?: string, success?: boolean,
                 from?: string, to?: string): Observable<any> {
    let params = new HttpParams();
    params = params.set('page', page);
    params = params.set('size', size);
    if (action) params = params.set('action', action);
    if (username) params = params.set('username', username);
    if (success !== undefined) params = params.set('success', success);
    if (from) params = params.set('from', from);
    if (to) params = params.set('to', to);
    return this.http.get(`${this.baseUrl}/${teamId}/repos/${repoId}/history`, { params });
  }

}

