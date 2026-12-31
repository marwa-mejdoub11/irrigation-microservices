import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ActionIrrigation, AlerteStress, Capteur, Mesure, Parcelle } from './modeles';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  getParcelles(): Observable<Parcelle[]> {
    return this.http.get<Parcelle[]>('/api/irrigation/parcelle/');
  }

  getDernieresMesures(parcelleId: number): Observable<Mesure[]> {
    return this.http.get<Mesure[]>(`/api/capteurs/mesure/parcelle/${parcelleId}`);
  }

  getActions(parcelleId: number): Observable<ActionIrrigation[]> {
    return this.http.get<ActionIrrigation[]>(`/api/irrigation/action/parcelle/${parcelleId}`);
  }

  getAlertes(parcelleId: number): Observable<AlerteStress[]> {
    return this.http.get<AlerteStress[]>(`/api/irrigation/alerte/parcelle/${parcelleId}`);
  }

  // Java répond avec du texte ("parcelle ajoutée"), pas du JSON
  ajouterParcelle(p: Parcelle): Observable<string> {
    return this.http.post('/api/irrigation/parcelle/', p, { responseType: 'text' });
  }

  modifierParcelle(p: Parcelle): Observable<string> {
    return this.http.put(`/api/irrigation/parcelle/${p.id}`, p, { responseType: 'text' });
  }

  supprimerParcelle(id: number): Observable<string> {
    return this.http.delete(`/api/irrigation/parcelle/${id}`, { responseType: 'text' });
  }

  getCapteurs(): Observable<Capteur[]> {
    return this.http.get<Capteur[]>('/api/capteurs/capteur/');
  }

  ajouterCapteur(c: Capteur): Observable<string> {
    return this.http.post('/api/capteurs/capteur/', c, { responseType: 'text' });
  }

  modifierCapteur(c: Capteur): Observable<string> {
    return this.http.put(`/api/capteurs/capteur/${c.id}`, c, { responseType: 'text' });
  }

  supprimerCapteur(id: number): Observable<string> {
    return this.http.delete(`/api/capteurs/capteur/${id}`, { responseType: 'text' });
  }

  envoyerMesure(capteurId: number, valeur: number, unite: string): Observable<string> {
    return this.http.post('/api/capteurs/mesure/', { capteurId, valeur, unite }, { responseType: 'text' });
  }
}