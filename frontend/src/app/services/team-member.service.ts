import {HttpClient} from '@angular/common/http';
import {Injectable} from '@angular/core';
import {Observable} from 'rxjs';
import {TeamMember} from '../models/team-member.model';

@Injectable({
  providedIn: 'root'
})
export class TeamMemberService {
  private baseUrl = 'https://localhost:8081/members';

  constructor(private http: HttpClient) {}
  getPendingInvitations(): Observable<TeamMember[]> {
    return this.http.get<TeamMember[]>(`${this.baseUrl}/invitations`);
  }

  acceptPendingInvitations(teamId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/invitations/accept?teamId=${teamId}`, {});
  }

  rejectPendingInvitations(teamId: number): Observable<any> {
    return this.http.post(`${this.baseUrl}/invitations/reject?teamId=${teamId}`, {});
  }

}
