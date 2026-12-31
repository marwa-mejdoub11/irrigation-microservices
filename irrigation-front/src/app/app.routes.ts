import { Routes } from '@angular/router';

import { Capteurs } from './capteurs/capteurs';
import { Parcelles } from './parcelles/parcelles';
import { TableauDeBord } from './tableau-de-bord/tableau-de-bord';

export const routes: Routes = [
  { path: '', component: TableauDeBord },
  { path: 'parcelles', component: Parcelles },
  { path: 'capteurs', component: Capteurs },
  { path: '**', redirectTo: '' }
];