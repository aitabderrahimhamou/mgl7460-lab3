package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandeurPret;

/**
 * Implémentation d'un demandeur de prêt hypothécaire.
 *
 * Rôle métier :
 * - représenter une personne demandant un prêt,
 * - contenir les informations financières utilisées lors de l'évaluation,
 * - exposer des indicateurs calculés (taux d'endettement).
 *
 * TP3 :
 * - cette classe est une ressource du domaine "REST-ready"
 *   (identifiant String obligatoire),
 * - utilisée comme fait d'entrée pour les règles métier (Drools).
 */
public class DemandeurPretImpl implements DemandeurPret {

    /** Identifiant unique du demandeur (exposé via l’API REST) */
    private final String id;

    /** Prénom du demandeur */
    private String prenom;

    /** Nom de famille du demandeur */
    private String nom;

    /** Numéro d’assurance sociale (NAS) */
    private String nas;

    /** Revenu annuel brut du demandeur */
    private float revenuAnnuel;

    /** Total des obligations financières annuelles */
    private float obligationsAnnuelles;

    /** Score de crédit du demandeur */
    private int scoreCredit;

    /**
     * Constructeur principal.
     * Initialise l'identité de base du demandeur.
     */
    public DemandeurPretImpl(String id, String prenom, String nom, String nas) {
        this.id = id;
        this.prenom = prenom;
        this.nom = nom;
        this.nas = nas;
    }

    /** @return identifiant unique du demandeur */
    @Override
    public String getID() {
        return id;
    }

    /** @return nom de famille */
    @Override
    public String getNom() {
        return nom;
    }

    /** @return prénom */
    @Override
    public String getPrenom() {
        return prenom;
    }

    /** @return numéro d’assurance sociale */
    @Override
    public String getNas() {
        return nas;
    }

    /** @return revenu annuel */
    @Override
    public float getRevenuAnnuel() {
        return revenuAnnuel;
    }

    /**
     * Met à jour le revenu annuel du demandeur.
     * Utilisé lors de la création ou de l'évaluation de la demande.
     */
    @Override
    public void setRevenuAnnuel(float revenu) {
        this.revenuAnnuel = revenu;
    }

    /** @return montant total des obligations annuelles */
    @Override
    public float getObligationsAnnuelles() {
        return obligationsAnnuelles;
    }

    /**
     * Met à jour les obligations financières annuelles.
     */
    @Override
    public void setObligationsAnnuelles(float obligations) {
        obligationsAnnuelles = obligations;
    }

    /**
     * Calcule le taux d'endettement du demandeur.
     * Formule : obligations annuelles / revenu annuel.
     * Utilisé directement dans les règles métier (Drools).
     */
    @Override
    public float getTauxEndettement() {
        return obligationsAnnuelles / revenuAnnuel;
    }

    /** @return score de crédit */
    @Override
    public int getScoreCredit() {
        return scoreCredit;
    }

    /**
     * Met à jour le score de crédit du demandeur.
     */
    @Override
    public void setScoreCredit(int score) {
        this.scoreCredit = score;
    }

    /**
     * Représentation textuelle du demandeur.
     * Utile pour les logs, le débogage et l'analyse des règles.
     */
    @Override
    public String toString() {
        StringBuilder builder = new StringBuilder("DEMANDEUR[");
        builder.append(nom)
                .append(", ")
                .append(prenom)
                .append(", NAS: ")
                .append(nas);
        builder.append(", Revenu annuel: ")
                .append(revenuAnnuel);
        builder.append(", Total obligations ann: ")
                .append(obligationsAnnuelles);
        builder.append(", Score credit: ")
                .append(scoreCredit)
                .append("]");
        return builder.toString();
    }
}
