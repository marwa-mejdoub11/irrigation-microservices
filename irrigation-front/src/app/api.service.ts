import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ActionIrrigation, AlerteStress, Mesure, Parcelle } from './modeles';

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
}