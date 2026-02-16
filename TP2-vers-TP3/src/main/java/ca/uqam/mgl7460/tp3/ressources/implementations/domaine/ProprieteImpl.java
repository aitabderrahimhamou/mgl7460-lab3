package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.Adresse;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Propriete;

/**
 * Implémentation d'une propriété immobilière.
 *
 * Rôle métier :
 * - représenter le bien immobilier faisant l’objet d’une demande de prêt,
 * - fournir les informations nécessaires aux calculs financiers
 *   (ex. ratio emprunt / valeur),
 * - être utilisée comme fait d’entrée dans les règles métier (Drools).
 *
 * TP3 :
 * - ressource du domaine "REST-ready",
 * - identifiant technique String obligatoire,
 * - utilisée par les tâches et les transitions du processus.
 */
public class ProprieteImpl implements Propriete {

    /** Identifiant unique de la propriété (exposé via l’API REST) */
    private final String id;

    /** Adresse physique de la propriété */
    private final Adresse adresse;

    /** Valeur marchande actuelle de la propriété */
    private float valeurDeMarche;

    /**
     * Constructeur principal.
     * Initialise une propriété avec son identifiant et son adresse.
     */
    public ProprieteImpl(String id, Adresse adresse) {
        this.id = id;
        this.adresse = adresse;
    }

    /**
     * Constructeur avec valeur marchande initiale.
     * Délègue l’initialisation de base au constructeur principal.
     */
    public ProprieteImpl(String id, Adresse adresse, float valeur) {
        this(id, adresse);
        this.valeurDeMarche = valeur;
    }

    /**
     * Met à jour la valeur marchande de la propriété.
     * Utilisée lors de l’évaluation financière et par les règles métier.
     */
    @Override
    public void setValeurDeMarche(float valeurDeMarche) {
        this.valeurDeMarche = valeurDeMarche;
    }

    /** @return identifiant unique de la propriété */
    @Override
    public String getID() {
        return id;
    }

    /** @return adresse de la propriété */
    @Override
    public Adresse getAdresse() {
        return adresse;
    }

    /** @return valeur marchande actuelle de la propriété */
    @Override
    public float getValeurDeMarche() {
        return valeurDeMarche;
    }
}
