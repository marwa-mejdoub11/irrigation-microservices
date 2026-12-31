import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { ApiService } from '../api.service';
import { Parcelle } from '../modeles';

@Component({
  selector: 'app-parcelles',
  imports: [FormsModule],
  templateUrl: './parcelles.html'
})
export class Parcelles {
  private api = inject(ApiService);

  parcelles = signal<Parcelle[]>([]);
  // La parcelle dans le formulaire, ou null si le formulaire est fermé
  formulaire = signal<Parcelle | null>(null);
  nouvelle = signal(false);
  succes = signal('');
  erreur = signal('');

  constructor() {
    this.charger();
  }

  charger() {
    this.api.getParcelles().subscribe({
      next: liste => this.parcelles.set(liste),
      error: () => this.erreur.set('Le service Irrigation ne répond pas.')
    });
  }

  ajouter() {
    const id = Math.max(0, ...this.parcelles().map(p => p.id)) + 1;
    this.ouvrir({
      id, nom: '', superficie: 1, seuilHumiditeMin: 25, seuilHumiditeMax: 45,
      debit: 20, dureeMaxArrosage: 60, delaiMinEntreArrosages: 15
    }, true);
  }

  modifier(p: Parcelle) {
    // Une copie, pour pouvoir annuler
    this.ouvrir({ ...p }, false);
  }

  enregistrer(p: Parcelle) {
    this.effacerMessages();
    if (p.seuilHumiditeMin >= p.seuilHumiditeMax) {
      this.erreur.set('Le seuil min doit être plus petit que le seuil max.');
      return;
    }
    const requete = this.nouvelle() ? this.api.ajouterParcelle(p) : this.api.modifierParcelle(p);
    requete.subscribe({
      next: () => this.terminer(`${p.nom} est enregistrée.`),
      error: () => this.erreur.set("La parcelle n'a pas pu être enregistrée.")
    });
  }

  supprimer(p: Parcelle) {
    this.effacerMessages();
    if (!confirm(`Supprimer ${p.nom} ?`)) return;
    this.api.supprimerParcelle(p.id).subscribe({
      next: () => this.terminer(`${p.nom} est supprimée.`),
      error: () => this.erreur.set("La parcelle n'a pas pu être supprimée.")
    });
  }

  private ouvrir(p: Parcelle, nouvelle: boolean) {
    this.effacerMessages();
    this.nouvelle.set(nouvelle);
    this.formulaire.set(p);
  }

  private terminer(message: string) {
    this.formulaire.set(null);
    this.succes.set(message);
    this.charger();
  }

  private effacerMessages() {
    this.succes.set('');
    this.erreur.set('');
  }
}