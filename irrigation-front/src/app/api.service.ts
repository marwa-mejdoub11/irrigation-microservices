import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { Parcelle } from './modeles';

@Injectable({ providedIn: 'root' })
export class ApiService {
  private http = inject(HttpClient);

  getParcelles(): Observable<Parcelle[]> {
    return this.http.get<Parcelle[]>('/api/irrigation/parcelle/');
  }
}
//le seul fichier qui parle à la Gateway