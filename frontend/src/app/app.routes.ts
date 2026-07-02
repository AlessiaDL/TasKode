import { Routes, CanActivateFn } from '@angular/router';
import { inject } from '@angular/core';
import Keycloak from 'keycloak-js';
import { Landing } from './components/landing/landing';
import { Dashboard } from './components/dashboard/dashboard';
import { TeamDashboard } from './components/teamdashboard/teamdashboard'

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
  { path: 'dashboard', component: Dashboard, canActivate: [authGuard] },
  { path: 'team/:id', component: TeamDashboard, canActivate: [authGuard] }
];
