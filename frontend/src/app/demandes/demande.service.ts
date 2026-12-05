import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { DecisionAnalyste, Demande, NouvelleDemande, StatutDemande } from './demande.model';

@Injectable({ providedIn: 'root' })
export class DemandeService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/demandes';

  lister(statut?: StatutDemande | null): Observable<Demande[]> {
    const params = statut ? new HttpParams().set('statut', statut) : undefined;
    return this.http.get<Demande[]>(this.url, { params });
  }

  deposer(demande: NouvelleDemande): Observable<Demande> {
    return this.http.post<Demande>(this.url, demande);
  }

  statuer(id: string, decision: DecisionAnalyste): Observable<Demande> {
    return this.http.post<Demande>(`${this.url}/${id}/decision`, decision);
  }
}
