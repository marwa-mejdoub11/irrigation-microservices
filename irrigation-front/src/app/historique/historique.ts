import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { forkJoin } from 'rxjs';

import { ApiService } from '../api.service';
import { ActionIrrigation, AlerteStress, Parcelle } from '../modeles';

@Component({
  selector: 'app-historique',
  imports: [FormsModule, DatePipe, DecimalPipe],
  templateUrl: './historique.html'
})
export class Historique {
  private api = inject(ApiService);

  parcelles = signal<Parcelle[]>([]);
  parcelleId = signal<number | null>(null);
  actions = signal<ActionIrrigation[]>([]);
  alertes = signal<AlerteStress[]>([]);
  erreur = signal('');

  // Recalculé tout seul quand la liste des arrosages change
  volumeTotal = computed(() => this.actions().reduce((total, a) => total + a.volumeEau, 0));

  readonly statuts = { EN_COURS: 'En cours', TERMINEE: 'Terminé', INTERROMPUE: 'Interrompu' };

  constructor() {
    this.api.getParcelles().subscribe({
      next: liste => {
        this.parcelles.set(liste);
        if (liste.length) this.choisir(liste[0].id);
      },
      error: () => this.erreur.set('Le service Irrigation ne répond pas.')
    });
  }

  choisir(id: number) {
    this.parcelleId.set(id);
    this.erreur.set('');
    forkJoin({
      actions: this.api.getActions(id),
      alertes: this.api.getAlertes(id)
    }).subscribe({
      next: r => {
        // Une autre parcelle a été choisie entre-temps
        if (this.parcelleId() !== id) return;
        this.actions.set(r.actions);
        this.alertes.set(r.alertes);
      },
      error: () => this.erreur.set("L'historique n'a pas pu être chargé.")
    });
  }
}