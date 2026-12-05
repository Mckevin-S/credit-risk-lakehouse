import { TestBed } from '@angular/core/testing';
import { provideHttpClient } from '@angular/common/http';
import { HttpTestingController, provideHttpClientTesting } from '@angular/common/http/testing';
import { DemandeService } from './demande.service';
import { severiteRecommandation } from './demande.model';

describe('DemandeService', () => {
  let service: DemandeService;
  let http: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({ providers: [provideHttpClient(), provideHttpClientTesting()] });
    service = TestBed.inject(DemandeService);
    http = TestBed.inject(HttpTestingController);
  });

  afterEach(() => http.verify());

  it('liste avec filtre de statut', () => {
    service.lister('ACCORDEE').subscribe(d => expect(d.length).toBe(0));
    const req = http.expectOne(r => r.url === '/api/demandes' && r.params.get('statut') === 'ACCORDEE');
    expect(req.request.method).toBe('GET');
    req.flush([]);
  });

  it('liste sans filtre', () => {
    service.lister(null).subscribe();
    const req = http.expectOne('/api/demandes');
    expect(req.request.params.has('statut')).toBeFalse();
    req.flush([]);
  });

  it('poste une décision sur la bonne ressource', () => {
    service.statuer('abc', { accordee: true, analyste: 'a', motif: 'm' }).subscribe();
    const req = http.expectOne('/api/demandes/abc/decision');
    expect(req.request.method).toBe('POST');
    expect(req.request.body.accordee).toBeTrue();
    req.flush({});
  });

  it('associe une couleur à chaque recommandation', () => {
    expect(severiteRecommandation('ACCORD_FAVORABLE')).toBe('success');
    expect(severiteRecommandation('ETUDE_APPROFONDIE')).toBe('warn');
    expect(severiteRecommandation('REFUS_AUTOMATIQUE')).toBe('danger');
    expect(severiteRecommandation(null)).toBe('secondary');
  });
});
