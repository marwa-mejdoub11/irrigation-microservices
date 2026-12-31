import { Routes } from '@angular/router';

import { TableauDeBord } from './tableau-de-bord/tableau-de-bord';

export const routes: Routes = [
  { path: '', component: TableauDeBord },
  { path: '**', redirectTo: '' }
];