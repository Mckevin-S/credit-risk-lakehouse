import { Component, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { HttpClient, HttpErrorResponse } from '@angular/common/http';
import { ButtonModule } from 'primeng/button';
import { TextareaModule } from 'primeng/textarea';
import { CardModule } from 'primeng/card';
import { MessageService } from 'primeng/api';

export interface ReponseAssistant { reponse: string; sources: string[]; mode: string; }

@Component({
  selector: 'app-assistant-page',
  imports: [FormsModule, ButtonModule, TextareaModule, CardModule],
  template: `
    <h2 class="mt-0">Assistant de l'analyste risque</h2>
    <p class="mt-0 text-600">Répond à partir de la politique de crédit et des règles de suivi, avec ses sources.</p>
    <div class="flex flex-column gap-2" style="max-width: 48rem">
      <label for="question">Votre question</label>
      <textarea pTextarea id="question" rows="3" [(ngModel)]="question"></textarea>
      <p-button label="Demander" icon="pi pi-send" (onClick)="demander()" [disabled]="question.trim().length < 3 || enCours()" />
      @if (reponse(); as r) {
        <p-card>
          <p class="white-space-pre-line mt-0" data-testid="reponse">{{ r.reponse }}</p>
          <small>Sources : {{ r.sources.join(' ; ') }} ({{ r.mode === 'llm' ? 'synthèse IA' : 'extraits' }})</small>
        </p-card>
      }
    </div>
  `,
})
export class AssistantPageComponent {
  private readonly http = inject(HttpClient);
  private readonly messages = inject(MessageService);
  question = '';
  readonly reponse = signal<ReponseAssistant | null>(null);
  readonly enCours = signal(false);

  demander(): void {
    this.enCours.set(true);
    this.http.post<ReponseAssistant>('/assistant/questions', { question: this.question }).subscribe({
      next: r => { this.reponse.set(r); this.enCours.set(false); },
      error: (e: HttpErrorResponse) => {
        this.enCours.set(false);
        this.messages.add({ severity: 'error', summary: 'Assistant indisponible', detail: e.message });
      },
    });
  }
}
