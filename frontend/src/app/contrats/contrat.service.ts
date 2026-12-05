import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';
import { ClasseRisque, Contrat, EvenementAudit } from './contrat.model';

@Injectable({ providedIn: 'root' })
export class ContratService {
  private readonly http = inject(HttpClient);

  portefeuille(arrete: string | null, classe: ClasseRisque | null): Observable<Contrat[]> {
    let params = new HttpParams();
    if (arrete) params = params.set('arrete', arrete);
    if (classe) params = params.set('classe', classe);
    return this.http.get<Contrat[]>('/api/contrats', { params });
  }

  consulter(id: string, arrete: string | null): Observable<Contrat> {
    const params = arrete ? new HttpParams().set('arrete', arrete) : undefined;
    return this.http.get<Contrat>(`/api/contrats/${id}`, { params });
  }

  encaisser(id: string, montant: number, acteur: string): Observable<Contrat> {
    return this.http.post<Contrat>(`/api/contrats/${id}/paiements`, { montant, acteur });
  }

  historique(id: string): Observable<EvenementAudit[]> {
    return this.http.get<EvenementAudit[]>(`/api/audit/${id}`);
  }
}
