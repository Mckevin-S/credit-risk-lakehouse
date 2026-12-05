export type StatutDemande = 'DEPOSEE' | 'EVALUEE' | 'ACCORDEE' | 'REFUSEE';
export type Recommandation = 'ACCORD_FAVORABLE' | 'ETUDE_APPROFONDIE' | 'REFUS_AUTOMATIQUE';

export interface Demande {
  id: string;
  nom: string;
  revenusMensuels: number;
  chargesMensuelles: number;
  montant: number;
  dureeMois: number;
  deposeeLe: string;
  statut: StatutDemande;
  tauxAnnuel: number | null;
  mensualite: number | null;
  tauxEndettement: number | null;
  recommandation: Recommandation | null;
  decisionAccordee: boolean | null;
  decisionAnalyste: string | null;
  decisionMotif: string | null;
  probabiliteDefaut: number | null;
  classeScore: string | null;
}

export interface NouvelleDemande {
  nom: string;
  revenusMensuels: number;
  chargesMensuelles: number;
  montant: number;
  dureeMois: number;
}

export interface DecisionAnalyste {
  accordee: boolean;
  analyste: string;
  motif: string;
}

export const LIBELLES_RECOMMANDATION: Record<Recommandation, string> = {
  ACCORD_FAVORABLE: 'Avis favorable',
  ETUDE_APPROFONDIE: 'Étude approfondie',
  REFUS_AUTOMATIQUE: 'Refus automatique',
};

export function severiteRecommandation(r: Recommandation | null): 'success' | 'warn' | 'danger' | 'secondary' {
  switch (r) {
    case 'ACCORD_FAVORABLE': return 'success';
    case 'ETUDE_APPROFONDIE': return 'warn';
    case 'REFUS_AUTOMATIQUE': return 'danger';
    default: return 'secondary';
  }
}
