import { Routes } from '@angular/router';
import { authGuard, hikerRoleGuard } from './auth';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'hikes' },
  {
    path: 'hikes',
    loadComponent: () => import('./features/hikes/hike-pages').then((pages) => pages.BrowseHikesPage),
    title: 'Browse hikes | PathFinder',
  },
  {
    path: 'hikes/:id',
    loadComponent: () => import('./features/hikes/hike-pages').then((pages) => pages.HikeDetailPage),
    title: 'Hike details | PathFinder',
  },
  {
    path: 'sign-in',
    loadComponent: () => import('./features/auth/auth-pages').then((pages) => pages.SignInPage),
    title: 'Sign in | PathFinder',
  },
  {
    path: 'sign-out',
    loadComponent: () => import('./features/auth/auth-pages').then((pages) => pages.SignOutPage),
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
    title: 'Hiker profile | PathFinder',
  },
  { path: '**', redirectTo: 'hikes' },
];
