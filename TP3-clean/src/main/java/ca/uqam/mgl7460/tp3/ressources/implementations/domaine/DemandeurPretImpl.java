
package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandeurPret;

/**
 * Implémentation concrète de l'interface DemandeurPret.
 * 
 * Cette classe représente une personne qui fait une demande de prêt hypothécaire.
 * Elle contient toutes les informations nécessaires pour évaluer l'éligibilité
 * du demandeur: informations personnelles, revenus, obligations et score de crédit.
 */
public class DemandeurPretImpl implements DemandeurPret{
    private final String id;
    private String prenom;

    private String nom;

    private String nas;

    private float revenuAnnuel;

    private float obligationsAnnuelles;

    private int scoreCredit;

    public DemandeurPretImpl(String id, String prenom, String nom, String nas) {
        this.id = id;
        this.prenom = prenom;
        this.nom = nom;
        this.nas = nas;
    }
    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public String getPrenom() {
        return prenom;
    }

    @Override
    public String getNas() {
        return nas;
    }

    @Override
    public float getRevenuAnnuel() {
        return revenuAnnuel;
    }

    @Override
    public void setRevenuAnnuel(float revenu) {
        this.revenuAnnuel = revenu;
    }

    @Override
    public float getObligationsAnnuelles() {
        return obligationsAnnuelles;
    }

    @Override
    public void setObligationsAnnuelles(float obligations) {
        obligationsAnnuelles = obligations;
    }

    @Override
    public float getTauxEndettement() {
        return obligationsAnnuelles/revenuAnnuel;
    }

    @Override
    public int getScoreCredit() {
        return scoreCredit;
    }

    @Override
    public void setScoreCredit(int score) {
        this.scoreCredit = score;
    }
    
    public String toString() {
        StringBuilder builder = new StringBuilder("DEMANDEUR[");
        builder.append(nom + ", " + prenom).append(", NAS: " + nas);
        builder.append(", Revenu annuel: "+revenuAnnuel);
        builder.append(", Total obligations ann: "+obligationsAnnuelles);
        builder.append(", Score credit: "+scoreCredit).append("]");
        return builder.toString();
    }
}
