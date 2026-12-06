import { Routes } from '@angular/router';
import { adminRoleGuard, authGuard, hikerRoleGuard } from './auth';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'hikes' },
  {
    path: 'hikes',
    loadComponent: () => import('./features/hikes/hike-pages').then((pages) => pages.BrowseHikesPage),
    title: 'Browse hikes | PathFinder',
  },
  {
    path: 'sign-in',
    loadComponent: () => import('./features/auth/auth-pages').then((pages) => pages.SignInPage),
    title: 'Sign in | PathFinder',
  },
  {
    path: 'sign-out',
    loadComponent: () => import('./features/auth/auth-pages').then((pages) => pages.SignOutPage),
    canActivate: [authGuard],
    title: 'Sign out | PathFinder',
  },
  {
    path: 'register',
    loadComponent: () => import('./features/auth/auth-pages').then((pages) => pages.RegisterPage),
    title: 'Register | PathFinder',
  },
  {
    path: 'profile',
    loadComponent: () => import('./features/profile/profile-page').then((pages) => pages.HikerProfilePage),
    canActivate: [authGuard, hikerRoleGuard],
    title: 'My Profile | PathFinder',
  },
  {
    path: 'profile/:hikerId',
    loadComponent: () => import('./features/profile/profile-page').then((pages) => pages.HikerProfilePage),
    canActivate: [authGuard, adminRoleGuard],
    title: 'Hiker Profile | PathFinder',
  },
  {
    path: 'users',
    loadComponent: () => import('./features/users/users-page').then((pages) => pages.UsersPage),
    canActivate: [authGuard, adminRoleGuard],
    title: 'Users | PathFinder',
  },
  { path: 'create-hike', loadComponent: () => import('./features/hikes/create-hike-page').then((p) => p.CreateHikePage), canActivate: [authGuard, hikerRoleGuard], title: 'Create Hike | PathFinder' },
  { path: 'my-hikes', loadComponent: () => import('./features/hikes/manage-hikes-page').then((p) => p.ManageHikesPage), canActivate: [authGuard], title: 'My Hikes | PathFinder' },
  {
    path: 'trail-usage-report',
    loadComponent: () => import('./features/reports/trail-usage-page').then((p) => p.TrailUsagePage),
    canActivate: [authGuard, adminRoleGuard],
    title: 'Trail Usage Report | PathFinder',
  },
  { path: '**', redirectTo: 'hikes' },
];
