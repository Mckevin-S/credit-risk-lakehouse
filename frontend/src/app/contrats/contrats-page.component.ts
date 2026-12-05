import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { MessageService } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { InputNumberModule } from 'primeng/inputnumber';
import { SelectModule } from 'primeng/select';
import { TagModule } from 'primeng/tag';
import { TimelineModule } from 'primeng/timeline';
import { ContratService } from './contrat.service';
import { ClasseRisque, Contrat, EvenementAudit, severiteClasse } from './contrat.model';

@Component({
  selector: 'app-contrats-page',
  imports: [FormsModule, TableModule, ButtonModule, DialogModule, InputTextModule, InputNumberModule, SelectModule,
    TagModule, TimelineModule, CurrencyPipe, DatePipe],
  templateUrl: './contrats-page.component.html',
})
export class ContratsPageComponent implements OnInit {
  private readonly service = inject(ContratService);
  private readonly messages = inject(MessageService);

  readonly contrats = signal<Contrat[]>([]);
  readonly detail = signal<Contrat | null>(null);
  readonly historique = signal<EvenementAudit[]>([]);
  arrete: string | null = null;
  classe: ClasseRisque | null = null;
  readonly classes = (['SAIN', 'RETARD', 'DEFAUT', 'SOLDE'] as ClasseRisque[]).map(c => ({ label: c, value: c }));
  dialogue = false;
  paiement = { montant: 0, acteur: '' };

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.service.portefeuille(this.arrete, this.classe).subscribe({
      next: c => this.contrats.set(c), error: e => this.erreur(e),
    });
  }

  ouvrir(c: Contrat): void {
    this.service.consulter(c.id, this.arrete).subscribe({
      next: d => { this.detail.set(d); this.dialogue = true; }, error: e => this.erreur(e),
    });
    this.service.historique(c.id).subscribe({ next: h => this.historique.set(h), error: e => this.erreur(e) });
  }

  encaisser(): void {
    const d = this.detail();
    if (!d || this.paiement.montant <= 0 || !this.paiement.acteur) {
      this.messages.add({ severity: 'warn', summary: 'Paiement incomplet', detail: 'Montant positif et acteur requis' });
      return;
    }
    this.service.encaisser(d.id, this.paiement.montant, this.paiement.acteur).subscribe({
      next: maj => {
        this.detail.set(maj);
        this.messages.add({ severity: 'success', summary: 'Paiement encaissé' });
        this.service.historique(d.id).subscribe(h => this.historique.set(h));
        this.charger();
      },
      error: e => this.erreur(e),
    });
  }

  severite(c: ClasseRisque) {
    return severiteClasse(c);
  }

  private erreur(e: HttpErrorResponse): void {
    this.messages.add({ severity: 'error', summary: 'Erreur', detail: (e.error && e.error.detail) || 'Service indisponible' });
  }
}
