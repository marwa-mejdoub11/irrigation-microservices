import { Component, inject, signal } from '@angular/core';

import { ApiService } from './api.service';
import { Parcelle } from './modeles';

@Component({
  selector: 'app-root',
  templateUrl: './app.html',
  styleUrl: './app.css'
})
export class App {
  private api = inject(ApiService);

  parcelles = signal<Parcelle[]>([]);
  erreur = signal('');

  constructor() {
    this.api.getParcelles().subscribe({
      next: liste => this.parcelles.set(liste),
      error: () => this.erreur.set('La Gateway ne répond pas')
    });
  }
}