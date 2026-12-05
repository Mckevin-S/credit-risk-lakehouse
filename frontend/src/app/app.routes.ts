import { Routes } from '@angular/router';

export const routes: Routes = [
  { path: '', pathMatch: 'full', redirectTo: 'demandes' },
  { path: 'demandes', loadComponent: () => import('./demandes/demandes-page.component').then(m => m.DemandesPageComponent) },
  { path: 'contrats', loadComponent: () => import('./contrats/contrats-page.component').then(m => m.ContratsPageComponent) },
  { path: 'assistant', loadComponent: () => import('./assistant/assistant-page.component').then(m => m.AssistantPageComponent) },
  { path: '**', redirectTo: 'demandes' },
];
