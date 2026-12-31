import { DatePipe } from '@angular/common';
import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { ApiService } from '../api.service';
import { Capteur, Parcelle } from '../modeles';

@Component({
  selector: 'app-capteurs',
  imports: [FormsModule, DatePipe],
  templateUrl: './capteurs.html'
})
export class Capteurs {
  private api = inject(ApiService);

  capteurs = signal<Capteur[]>([]);
  parcelles = signal<Parcelle[]>([]);
  formulaire = signal<Capteur | null>(null);
  nouveau = signal(false);
  succes = signal('');
  erreur = signal('');

  // Simulation d'une mesure
  capteurChoisi: Capteur | null = null;
  valeur = 20;

  readonly types = { HUMIDITE: 'Humidité', TEMPERATURE: 'Température' };
  readonly etats = { ACTIF: 'Actif', INACTIF: 'Inactif', EN_PANNE: 'En panne' };

  constructor() {
    this.charger();
    this.api.getParcelles().subscribe({
      next: liste => this.parcelles.set(liste),
      error: () => this.erreur.set('Le service Irrigation ne répond pas.')
    });
  }

  charger() {
    this.api.getCapteurs().subscribe({
      next: liste => this.capteurs.set(liste),
      error: () => this.erreur.set('Le service Capteurs ne répond pas.')
    });
  }

  nomParcelle(id: number): string {
    return this.parcelles().find(p => p.id === id)?.nom ?? `Parcelle ${id} (inconnue)`;
  }

  ajouter() {
    const id = Math.max(0, ...this.capteurs().map(c => c.id)) + 1;
    this.ouvrir({
      id, type: 'HUMIDITE', localisation: '', etat: 'ACTIF',
      dateInstallation: new Date().toLocaleDateString('en-CA'),
      parcelleId: this.parcelles()[0]?.id ?? 1
    }, true);
  }

  modifier(c: Capteur) {
    this.ouvrir({ ...c }, false);
  }

  enregistrer(c: Capteur) {
    this.effacerMessages();
    const requete = this.nouveau() ? this.api.ajouterCapteur(c) : this.api.modifierCapteur(c);
    requete.subscribe({
      next: () => this.terminer(`Le capteur ${c.id} est enregistré.`),
      error: () => this.erreur.set("Le capteur n'a pas pu être enregistré.")
    });
  }

  supprimer(c: Capteur) {
    this.effacerMessages();
    if (!confirm(`Supprimer le capteur ${c.id} ?`)) return;
    this.api.supprimerCapteur(c.id).subscribe({
      next: () => this.terminer(`Le capteur ${c.id} est supprimé.`),
      error: () => this.erreur.set("Le capteur n'a pas pu être supprimé.")
    });
  }

  simuler() {
    const c = this.capteurChoisi;
    if (!c) return;
    this.effacerMessages();
    const unite = c.type === 'HUMIDITE' ? '%' : '°C';
    this.api.envoyerMesure(c.id, this.valeur, unite).subscribe({
      next: () => this.succes.set(`Mesure de ${this.valeur} ${unite} envoyée par le capteur ${c.id}.`),
      error: () => this.erreur.set("La mesure n'a pas pu être envoyée.")
    });
  }

  private ouvrir(c: Capteur, nouveau: boolean) {
    this.effacerMessages();
    this.nouveau.set(nouveau);
    this.formulaire.set(c);
  }

  private terminer(message: string) {
    this.formulaire.set(null);
    this.capteurChoisi = null;
    this.succes.set(message);
    this.charger();
  }

  private effacerMessages() {
    this.succes.set('');
    this.erreur.set('');
  }
}