import { DatePipe, DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { takeUntilDestroyed } from '@angular/core/rxjs-interop';
import { EMPTY, Observable, catchError, forkJoin, map, of, switchMap, timer } from 'rxjs';

import { ApiService } from '../api.service';
import { ActionIrrigation, AlerteStress, Mesure, Parcelle } from '../modeles';

interface EtatParcelle {
  parcelle: Parcelle;
  humidite: number | null;
  dateMesure: string | null;
  enCours: ActionIrrigation | undefined;
  alerte: AlerteStress | undefined;
  capteursOk: boolean;
}

@Component({
  selector: 'app-tableau-de-bord',
  imports: [DatePipe, DecimalPipe],
  templateUrl: './tableau-de-bord.html',
  styleUrl: './tableau-de-bord.css'
})
export class TableauDeBord {
  private api = inject(ApiService);

  etats = signal<EtatParcelle[]>([]);
  erreur = signal('');
  miseAJour = signal<Date | null>(null);
  modeSecours = computed(() => this.etats().some(e => !e.capteursOk));

  constructor() {
    // Tout de suite, puis toutes les 10 secondes
    timer(0, 10000).pipe(
      switchMap(() => this.charger()),
      takeUntilDestroyed()
    ).subscribe(etats => {
      this.etats.set(etats);
      this.erreur.set('');
      this.miseAJour.set(new Date());
    });
  }

  private charger(): Observable<EtatParcelle[]> {
    return this.api.getParcelles().pipe(
      switchMap(liste => liste.length ? forkJoin(liste.map(p => this.chargerEtat(p))) : of([])),
      catchError(() => {
        this.erreur.set('Le service Irrigation ne répond pas. Nouvel essai dans 10 secondes.');
        return EMPTY;
      })
    );
  }

  private chargerEtat(p: Parcelle): Observable<EtatParcelle> {
    return forkJoin({
      // null = le service Capteurs est en panne
      mesures: this.api.getDernieresMesures(p.id).pipe(catchError(() => of(null))),
      actions: this.api.getActions(p.id),
      alertes: this.api.getAlertes(p.id)
    }).pipe(
      map(r => {
        const connue = r.mesures ? this.resumer(r.mesures) : this.valeurPrecedente(p.id);
        return {
          parcelle: p,
          humidite: connue.humidite,
          dateMesure: connue.dateMesure,
          enCours: r.actions.find(a => a.statut === 'EN_COURS'),
          alerte: r.alertes[0],
          capteursOk: r.mesures !== null
        };
      })
    );
  }

  // Moyenne des capteurs de la parcelle, et date la plus récente
  private resumer(mesures: Mesure[]) {
    if (mesures.length === 0) {
      return { humidite: null, dateMesure: null };
    }
    const somme = mesures.reduce((total, m) => total + m.valeur, 0);
    const dates = mesures.map(m => m.dateMesure).sort();
    return { humidite: somme / mesures.length, dateMesure: dates[dates.length - 1] };
  }

  // Pendant une panne, on garde la dernière valeur affichée
  private valeurPrecedente(parcelleId: number) {
    const ancien = this.etats().find(e => e.parcelle.id === parcelleId);
    return { humidite: ancien?.humidite ?? null, dateMesure: ancien?.dateMesure ?? null };
  }

  situation(e: EtatParcelle): string {
    if (e.humidite === null) return 'Aucune mesure';
    if (e.humidite < e.parcelle.seuilHumiditeMin) return 'Sol trop sec';
    if (e.humidite >= e.parcelle.seuilHumiditeMax) return 'Sol assez humide';
    return 'Entre les deux seuils';
  }
}