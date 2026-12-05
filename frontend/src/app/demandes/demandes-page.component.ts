import { Component, OnInit, inject, signal } from '@angular/core';
import { CurrencyPipe, DatePipe, DecimalPipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { HttpErrorResponse } from '@angular/common/http';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { InputNumberModule } from 'primeng/inputnumber';
import { SelectModule } from 'primeng/select';
import { TagModule } from 'primeng/tag';
import { TextareaModule } from 'primeng/textarea';
import { FormsModule } from '@angular/forms';
import { MessageService } from 'primeng/api';
import { DemandeService } from './demande.service';
import {
  Demande, LIBELLES_RECOMMANDATION, Recommandation, StatutDemande, severiteRecommandation,
} from './demande.model';

@Component({
  selector: 'app-demandes-page',
  imports: [
    ReactiveFormsModule, FormsModule, TableModule, ButtonModule, DialogModule, InputTextModule, InputNumberModule,
    SelectModule, TagModule, TextareaModule, CurrencyPipe, DatePipe, DecimalPipe,
  ],
  templateUrl: './demandes-page.component.html',
})
export class DemandesPageComponent implements OnInit {
  private readonly service = inject(DemandeService);
  private readonly messages = inject(MessageService);
  private readonly fb = inject(FormBuilder);

  readonly demandes = signal<Demande[]>([]);
  readonly chargement = signal(false);
  filtre: StatutDemande | null = null;
  readonly statuts: { label: string; value: StatutDemande }[] = [
    { label: 'Évaluée', value: 'EVALUEE' },
    { label: 'Accordée', value: 'ACCORDEE' },
    { label: 'Refusée', value: 'REFUSEE' },
  ];

  dialogueDepot = false;
  dialogueDecision = false;
  selection: Demande | null = null;

  readonly formulaireDepot = this.fb.nonNullable.group({
    nom: ['', [Validators.required, Validators.maxLength(120)]],
    revenusMensuels: [0, [Validators.required, Validators.min(0.01)]],
    chargesMensuelles: [0, [Validators.required, Validators.min(0)]],
    montant: [0, [Validators.required, Validators.min(1000), Validators.max(500000)]],
    dureeMois: [240, [Validators.required, Validators.min(12), Validators.max(300)]],
  });

  readonly formulaireDecision = this.fb.nonNullable.group({
    analyste: ['', [Validators.required, Validators.maxLength(120)]],
    motif: ['', [Validators.required, Validators.maxLength(500)]],
  });

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.chargement.set(true);
    this.service.lister(this.filtre).subscribe({
      next: d => { this.demandes.set(d); this.chargement.set(false); },
      error: e => { this.chargement.set(false); this.erreur(e); },
    });
  }

  deposer(): void {
    if (this.formulaireDepot.invalid) {
      this.formulaireDepot.markAllAsTouched();
      return;
    }
    this.service.deposer(this.formulaireDepot.getRawValue()).subscribe({
      next: d => {
        this.dialogueDepot = false;
        this.formulaireDepot.reset();
        this.messages.add({ severity: 'success', summary: 'Demande déposée', detail: `Recommandation : ${this.libelle(d.recommandation)}` });
        this.charger();
      },
      error: e => this.erreur(e),
    });
  }

  ouvrirDecision(d: Demande): void {
    this.selection = d;
    this.formulaireDecision.reset();
    this.dialogueDecision = true;
  }

  statuer(accordee: boolean): void {
    if (!this.selection || this.formulaireDecision.invalid) {
      this.formulaireDecision.markAllAsTouched();
      return;
    }
    this.service.statuer(this.selection.id, { accordee, ...this.formulaireDecision.getRawValue() }).subscribe({
      next: () => {
        this.dialogueDecision = false;
        this.messages.add({ severity: 'success', summary: accordee ? 'Crédit accordé' : 'Crédit refusé' });
        this.charger();
      },
      error: e => this.erreur(e),
    });
  }

  libelle(r: Recommandation | null): string {
    return r ? LIBELLES_RECOMMANDATION[r] : '—';
  }

  severite(r: Recommandation | null) {
    return severiteRecommandation(r);
  }

  private erreur(e: HttpErrorResponse): void {
    const detail = (e.error && e.error.detail) || 'Service indisponible';
    this.messages.add({ severity: 'error', summary: 'Erreur', detail });
  }
}
