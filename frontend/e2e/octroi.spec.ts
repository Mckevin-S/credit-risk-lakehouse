import { Locator, expect, test } from '@playwright/test';

// Les champs PrimeNG InputNumber réagissent à la frappe : on remplace la valeur au clavier.
async function saisir(champ: Locator, valeur: string): Promise<void> {
  await champ.click();
  await champ.press('Control+a');
  await champ.pressSequentially(valeur);
}

test('un conseiller dépose une demande puis un analyste l’accorde', async ({ page }) => {
  const nom = `E2E ${Date.now()}`;
  await page.goto('/demandes');
  await page.getByTestId('nouvelle-demande').click();
  await page.getByLabel('Nom de l\'emprunteur').fill(nom);
  await saisir(page.locator('#revenus'), '6000');
  await saisir(page.locator('#charges'), '0');
  await saisir(page.locator('#montant'), '200000');
  await saisir(page.locator('#duree'), '240');
  await page.getByRole('button', { name: 'Déposer et évaluer' }).click();

  const ligne = page.getByRole('row').filter({ hasText: nom });
  await expect(ligne).toContainText('Avis favorable');
  await expect(ligne).toContainText('EVALUEE');

  await ligne.getByRole('button', { name: 'Statuer' }).click();
  await page.locator('#analyste').fill('analyste.risque');
  await page.locator('#motif').fill('Endettement maîtrisé, revenus stables');
  await page.getByRole('button', { name: 'Accorder' }).click();

  await expect(page.getByRole('row').filter({ hasText: nom })).toContainText('ACCORDEE');
});
