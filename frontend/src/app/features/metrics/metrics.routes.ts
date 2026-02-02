import { Routes } from '@angular/router';

export const METRICS_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () => import('./metrics-explorer/metrics-explorer.component').then(m => m.MetricsExplorerComponent)
  }
];
