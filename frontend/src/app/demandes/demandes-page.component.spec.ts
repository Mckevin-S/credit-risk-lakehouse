import { ComponentFixture, TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { of, throwError } from 'rxjs';
import { HttpErrorResponse } from '@angular/common/http';
import { MessageService } from 'primeng/api';
import { providePrimeNG } from 'primeng/config';
import { DemandesPageComponent } from './demandes-page.component';
import { DemandeService } from './demande.service';
import { Demande } from './demande.model';

const DEMANDE: Demande = {
  id: '1', nom: 'Awa Diallo', revenusMensuels: 6000, chargesMensuelles: 0, montant: 200000, dureeMois: 240,
  deposeeLe: '2027-03-01T09:00:00Z', statut: 'EVALUEE', tauxAnnuel: 3.8, mensualite: 1190.99,
  tauxEndettement: 19.85, recommandation: 'ACCORD_FAVORABLE', decisionAccordee: null, decisionAnalyste: null,
  decisionMotif: null, probabiliteDefaut: 0.0312, classeScore: 'B',
};

describe('DemandesPageComponent', () => {
  let fixture: ComponentFixture<DemandesPageComponent>;
  let service: jasmine.SpyObj<DemandeService>;
  let messages: MessageService;

  beforeEach(async () => {
    service = jasmine.createSpyObj<DemandeService>('DemandeService', ['lister', 'deposer', 'statuer']);
    service.lister.and.returnValue(of([DEMANDE]));
    await TestBed.configureTestingModule({
      imports: [DemandesPageComponent],
      providers: [provideNoopAnimations(), providePrimeNG(), MessageService, { provide: DemandeService, useValue: service }],
    }).compileComponents();
    fixture = TestBed.createComponent(DemandesPageComponent);
    messages = TestBed.inject(MessageService);
    fixture.detectChanges();
  });

  it('affiche les demandes chargées', () => {
    const texte = (fixture.nativeElement as HTMLElement).textContent ?? '';
    expect(texte).toContain('Awa Diallo');
    expect(texte).toContain('Avis favorable');
    expect(texte).toMatch(/B \(3[.,]1 %\)/);
  });

  it('ne dépose pas un formulaire invalide', () => {
    const c = fixture.componentInstance;
    c.formulaireDepot.setValue({ nom: '', revenusMensuels: 0, chargesMensuelles: 0, montant: 500, dureeMois: 5 });
    c.deposer();
    expect(service.deposer).not.toHaveBeenCalled();
    expect(c.formulaireDepot.touched).toBeTrue();
  });

  it('dépose une demande valide puis recharge la liste', () => {
    const c = fixture.componentInstance;
    service.deposer.and.returnValue(of(DEMANDE));
    c.formulaireDepot.setValue({ nom: 'Awa', revenusMensuels: 6000, chargesMensuelles: 0, montant: 200000, dureeMois: 240 });
    c.deposer();
    expect(service.deposer).toHaveBeenCalled();
    expect(service.lister).toHaveBeenCalledTimes(2);
  });

  it('affiche le détail d’une erreur métier', () => {
    const c = fixture.componentInstance;
    const spy = spyOn(messages, 'add');
    service.statuer.and.returnValue(throwError(() => new HttpErrorResponse({ status: 422, error: { detail: 'Accord impossible' } })));
    c.ouvrirDecision(DEMANDE);
    c.formulaireDecision.setValue({ analyste: 'a', motif: 'm' });
    c.statuer(true);
    expect(spy).toHaveBeenCalledWith(jasmine.objectContaining({ severity: 'error', detail: 'Accord impossible' }));
  });
});
