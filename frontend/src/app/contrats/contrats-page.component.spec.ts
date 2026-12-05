import { TestBed } from '@angular/core/testing';
import { provideNoopAnimations } from '@angular/platform-browser/animations';
import { of } from 'rxjs';
import { MessageService } from 'primeng/api';
import { providePrimeNG } from 'primeng/config';
import { ContratsPageComponent } from './contrats-page.component';
import { ContratService } from './contrat.service';
import { Contrat, severiteClasse } from './contrat.model';

const CONTRAT: Contrat = {
  id: 'c1', emprunteur: 'Awa', montant: 10000, echeances: [],
  situation: { dateArrete: '2027-07-01', classe: 'DEFAUT', joursDeRetard: 91, montantImpaye: 3415.16, echeancesImpayees: 4, capitalRestantDu: 6716.43 },
};

describe('ContratsPageComponent', () => {
  let service: jasmine.SpyObj<ContratService>;
  let messages: MessageService;

  beforeEach(async () => {
    service = jasmine.createSpyObj<ContratService>('ContratService', ['portefeuille', 'consulter', 'encaisser', 'historique']);
    service.portefeuille.and.returnValue(of([CONTRAT]));
    service.consulter.and.returnValue(of(CONTRAT));
    service.historique.and.returnValue(of([]));
    service.encaisser.and.returnValue(of(CONTRAT));
    await TestBed.configureTestingModule({
      imports: [ContratsPageComponent],
      providers: [provideNoopAnimations(), providePrimeNG(), MessageService, { provide: ContratService, useValue: service }],
    }).compileComponents();
    messages = TestBed.inject(MessageService);
  });

  it('affiche le portefeuille et la classe de risque', () => {
    const f = TestBed.createComponent(ContratsPageComponent);
    f.detectChanges();
    expect((f.nativeElement as HTMLElement).textContent).toContain('DEFAUT');
  });

  it('refuse un paiement incomplet puis encaisse un paiement valide', () => {
    const f = TestBed.createComponent(ContratsPageComponent);
    f.detectChanges();
    const c = f.componentInstance;
    const spy = spyOn(messages, 'add');
    c.ouvrir(CONTRAT);
    c.encaisser();
    expect(service.encaisser).not.toHaveBeenCalled();
    expect(spy).toHaveBeenCalledWith(jasmine.objectContaining({ severity: 'warn' }));
    c.paiement = { montant: 853.79, acteur: 'guichet' };
    c.encaisser();
    expect(service.encaisser).toHaveBeenCalledWith('c1', 853.79, 'guichet');
  });

  it('associe une couleur à chaque classe', () => {
    expect(severiteClasse('SAIN')).toBe('success');
    expect(severiteClasse('DEFAUT')).toBe('danger');
  });
});
