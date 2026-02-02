import { Routes } from '@angular/router';

export const TRACING_ROUTES: Routes = [
  {
    path: '',
    loadComponent: () => import('./trace-search/trace-search.component').then(m => m.TraceSearchComponent)
  }
];
