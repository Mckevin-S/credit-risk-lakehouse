export type ClasseRisque = 'SAIN' | 'RETARD' | 'DEFAUT' | 'SOLDE';

export interface Situation {
  dateArrete: string;
  classe: ClasseRisque;
  joursDeRetard: number;
  montantImpaye: number;
  echeancesImpayees: number;
  capitalRestantDu: number;
}

export interface Echeance {
  numero: number;
  dateEcheance: string;
  montantDu: number;
  interets: number;
  capital: number;
  capitalRestantDu: number;
  montantPaye: number;
}

export interface Contrat {
  id: string;
  emprunteur: string;
  montant: number;
  situation: Situation;
  echeances: Echeance[];
}

export interface EvenementAudit {
  dossierId: string;
  type: string;
  acteur: string;
  horodatage: string;
  details: Record<string, string>;
}

export function severiteClasse(c: ClasseRisque): 'success' | 'warn' | 'danger' | 'info' {
  return c === 'SAIN' ? 'success' : c === 'RETARD' ? 'warn' : c === 'DEFAUT' ? 'danger' : 'info';
}
