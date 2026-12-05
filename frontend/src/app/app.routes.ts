import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'demandes' },
  { path: 'demandes', loadComponent: () => import('./demandes/demandes-page.component').then(m => m.DemandesPageComponent) },
  { path: '**', redirectTo: 'demandes' },
];
