import { Routes, CanActivateFn } from '@angular/router';
import { inject } from '@angular/core';
import Keycloak from 'keycloak-js';
import { Landing } from './components/landing/landing';
import { About } from './components/about/about';
import { Dashboard } from './components/dashboard/dashboard';
import { TeamDashboard } from './components/teamdashboard/teamdashboard'
import { TeamMembers } from './components/teamdashboard/team-members/team-members';
import { TeamHistorySection } from './components/teamdashboard/wrapper/team-history-section/team-history-section';
import { TeamAddRepoSection } from './components/teamdashboard/wrapper/team-addrepo-section/team-addrepo-section';
import { TeamBinSection } from './components/teamdashboard/wrapper/team-bin-section/team-bin-section';
import { WindowHelp } from './components/teamdashboard/window-help/window-help';
import { RepoSection } from './components/teamdashboard/wrapper/repo-section/repo-section';
import { RepoTaskSection } from './components/teamdashboard/wrapper/repo-task-section/repo-task-section';
import { RepoHistorySection } from './components/teamdashboard/wrapper/repo-history-section/repo-history-section';
import { RepoSearchSection } from './components/teamdashboard/wrapper/repo-search-section/repo-search-section';
import { NotFound } from './components/not-found/not-found';

const authGuard: CanActivateFn = () => {
  const keycloak = inject(Keycloak);
  if (keycloak.authenticated) {
    return true;
  }
  keycloak.login({ redirectUri: window.location.origin + '/dashboard' });
  return false;
};

export const routes: Routes = [
  { path: '', component: Landing },
  { path: 'about', component: About },
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  {
    path: 'team/:id',
    component: TeamDashboard,
    canActivate: [authGuard],
    children: [
      { path: 'membri', component: TeamMembers },
      { path: 'history', component: TeamHistorySection },
      { path: 'addrepo', component: TeamAddRepoSection },
      { path: 'cestino', component: TeamBinSection },
      { path: 'guida', component: WindowHelp },
      {
        path: 'repo/:repoId',
        children: [
          { path: '', component: RepoSection },
          { path: 'task/:taskId', component: RepoTaskSection },
          { path: 'history', component: RepoHistorySection },
          { path: 'search', component: RepoSearchSection }
        ]
      }
    ]
  },
  { path: '**', component: NotFound }
];
