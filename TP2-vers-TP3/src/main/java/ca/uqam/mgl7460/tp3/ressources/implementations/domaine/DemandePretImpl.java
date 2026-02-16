package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import java.time.Instant;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandeurPret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.ResultatTraitement;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Propriete;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.TermesPret;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;

/**
 * Implémentation d'une demande de prêt hypothécaire.
 *
 * Rôle métier :
 * - encapsuler toutes les informations liées à une demande (demandeur, propriété, montants),
 * - exposer des calculs financiers (montant du prêt, ratio emprunt/valeur),
 * - porter le résultat de traitement (ACCEPTEE, REFUSEE, NONDETERMINE).
 *
 * TP3 :
 * - ressource "REST-ready" (ID String obligatoire),
 * - initialisation du résultat via la Fabrique,
 * - utilisée par les tâches et règles Drools.
 */
public class DemandePretImpl implements DemandePret {

    /** Identifiant unique de la demande (exposé via l’API REST) */
    private final String id;

    /** Date et heure de création de la demande */
    private Instant dateDemande;

    /** Demandeur associé à la demande de prêt */
    private DemandeurPret demandeurPret;

    /** Propriété faisant l'objet du financement */
    private Propriete propriete;

    /** Montant de la mise de fonds fournie par le demandeur */
    private float montantMiseDeFonds;

    /** Prix d'achat de la propriété */
    private float prixAchat;

    /** Termes du prêt (taux, durée, etc.) – définis après évaluation */
    private TermesPret termesPret;

    /** Résultat du traitement de la demande (état + messages) */
    private ResultatTraitement resultatTraitement;

    /** Numéro métier lisible de la demande (ex: DPH1, DPH2, ...) */
    private String numeroDemande;

    /** Séquence statique servant à générer les numéros de demande */
    private static int numeroSequence = 0;

    /**
     * Génère le prochain numéro de demande métier.
     * (Indépendant de l'ID technique utilisé par l'API REST)
     */
    private static String prochainNumeroDemande() {
        numeroSequence++;
        return "DPH" + numeroSequence;
    }

    /**
     * Constructeur minimal.
     * Initialise la demande avec :
     * - une date courante,
     * - un numéro de demande unique,
     * - un résultat NONDETERMINE.
     */
    public DemandePretImpl(String id, DemandeurPret demandeur, Propriete propriete){
        this.id = id;
        this.dateDemande = Instant.now();
        this.numeroDemande = prochainNumeroDemande();
        this.demandeurPret = demandeur;
        this.propriete = propriete;

        // Initialisation du résultat via la Fabrique (pattern centralisé)
        this.resultatTraitement =
                Fabrique.getSingletonFabrique()
                        .creerResultatTraitement(Resultat.NONDETERMINE);
    }

    /**
     * Constructeur complet.
     * Délègue l'initialisation de base au constructeur minimal,
     * puis définit les montants financiers.
     */
    public DemandePretImpl(DemandeurPret demandeur,
                           Propriete propriete,
                           String id,
                           float prixAchat,
                           float montantMiseDeFonds){
        this(id, demandeur, propriete);
        this.montantMiseDeFonds = montantMiseDeFonds;
        this.prixAchat = prixAchat;
    }

    /** @return identifiant unique de la demande */
    @Override
    public String getID() {
        return id;
    }

    /** @return date de création de la demande */
    @Override
    public Instant getDateDemande() {
        return dateDemande;
    }

    /** @return demandeur associé */
    @Override
    public DemandeurPret getDemandeurPret() {
        return demandeurPret;
    }

    /** @return propriété financée */
    @Override
    public Propriete getPropriete() {
        return propriete;
    }

    /**
     * Calcule le montant du prêt demandé.
     * Montant = prix d'achat − mise de fonds
     */
    @Override
    public float getMontantPret() {
        return prixAchat - montantMiseDeFonds;
    }

    /** @return montant de la mise de fonds */
    @Override
    public float getMontantMiseDeFonds() {
        return montantMiseDeFonds;
    }

    /** Met à jour la mise de fonds */
    @Override
    public void setMontantMiseDeFonds(float montant) {
        montantMiseDeFonds = montant;
    }

    /** @return résultat du traitement de la demande */
    @Override
    public ResultatTraitement getResultatTraitement() {
        return resultatTraitement;
    }

    /** Met à jour le résultat du traitement (règles / tâches) */
    @Override
    public void setResultatTraitement(ResultatTraitement resultat) {
        resultatTraitement = resultat;
    }

    /**
     * Calcule le ratio emprunt / valeur (LTV).
     * Utilisé par les règles métier (Drools).
     */
    @Override
    public float getRatioEmpruntValeur() {
        return (prixAchat - montantMiseDeFonds) / propriete.getValeurDeMarche();
    }

    /** @return termes du prêt */
    @Override
    public TermesPret getTermesPret() {
        return termesPret;
    }

    /** Définit les termes du prêt après approbation */
    @Override
    public void setTermesPret(TermesPret terms) {
        termesPret = terms;
    }

    /** @return prix d'achat */
    @Override
    public float getPrixAchat() {
        return prixAchat;
    }

    /** Met à jour le prix d'achat */
    @Override
    public void setPrixAchat(float prixAchat) {
        this.prixAchat = prixAchat;
    }

    /**
     * Représentation textuelle de la demande.
     * Utile pour les logs et le débogage.
     */
    @Override
    public String toString() {
        StringBuilder builder =
                new StringBuilder("Demande Pret Hypothecaire [Numéro: "
                        + numeroDemande + ", Date: " + dateDemande + ", ");

        builder.append("Prix achat: ")
                .append(prixAchat)
                .append(", Mise de fonds: ")
                .append(montantMiseDeFonds)
                .append("\n\t");

        builder.append(demandeurPret).append("\n\t");
        builder.append(propriete).append("\n]");

        return builder.toString();
    }

    /** @return numéro métier de la demande */
    @Override
    public String getNumeroDemande() {
        return numeroDemande;
    }
}
