import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { MessageService } from 'primeng/api';
import { providePrimeNG } from 'primeng/config';
import { AssistantPageComponent } from './assistant-page.component';

describe('AssistantPageComponent', () => {
  it('envoie la question et affiche la réponse sourcée', async () => {
    await TestBed.configureTestingModule({
      imports: [AssistantPageComponent],
      providers: [provideHttpClient(), provideHttpClientTesting(), provideNoopAnimations(), providePrimeNG(), MessageService],
    }).compileComponents();
    const f = TestBed.createComponent(AssistantPageComponent);
    const http = TestBed.inject(HttpTestingController);
    f.componentInstance.question = 'Quel est le plafond ?';
    f.componentInstance.demander();
    const req = http.expectOne('/assistant/questions');
    expect(req.request.body).toEqual({ question: 'Quel est le plafond ?' });
    req.flush({ reponse: '[1] Plafond : 35 %', sources: ['politique_credit.md – Plafond d\'endettement'], mode: 'local' });
    f.detectChanges();
    expect((f.nativeElement as HTMLElement).querySelector('[data-testid="reponse"]')?.textContent).toContain('35 %');
    http.verify();
  });
});
