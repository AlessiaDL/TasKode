import { Injectable } from '@angular/core';
import {HttpClient, HttpParams} from '@angular/common/http';
import { Observable } from 'rxjs';
import { User } from '../models/user.model';
import {Repo} from '../models/repo.model';
import {Role} from '../models/enumerations/role.enum';
import {TeamMember} from '../models/team-member.model';
import {Team} from '../models/team.model';

@Injectable({
  providedIn: 'root'
})
export class TeamService{
  private baseUrl='https://localhost:8081/teams';

  constructor(private http: HttpClient) {}

  createTeam(name: string): Observable<any> {
    return this.http.post(`${this.baseUrl}?name=${name}`, {});
  }

  addMember(keycloakId: string, teamId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/members/${keycloakId}`, {});
  }

  removeMember(keycloakId: string, teamId: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/${teamId}/members/${keycloakId}`, {});
  }

  changeMemberRole(teamId: number, keycloakId: string, role: Role): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/members/${keycloakId}/role?role=${role}`, {});
  }

  addRepository(teamId: number, repoName: string, repoURL: string): Observable<any> {
    return this.http.post(`${this.baseUrl}/${teamId}/repositories?repoName=${repoName}&repoURL=${repoURL}`, {});
  }

  cancelRepository(teamId: number, repoId: number): Observable<any> {
    return this.http.delete(`${this.baseUrl}/${teamId}/repositories?repoId=${repoId}`);
  }

  getRepositories(teamId: number): Observable<Repo[]> {
    return this.http.get<Repo[]>(`${this.baseUrl}/${teamId}/repositories`);
  }

  getTeamById(teamId: number): Observable<Team> {
    return this.http.get<Team>(`${this.baseUrl}/${teamId}`);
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

