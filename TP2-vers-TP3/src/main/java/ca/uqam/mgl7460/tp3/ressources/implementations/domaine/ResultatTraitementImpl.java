package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.ResultatTraitement;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;

/**
 * Implémentation du résultat de traitement d'une demande de prêt.
 *
 * Rôle métier :
 * - conserver l'état global de la demande (ACCEPTEE, REFUSEE, NONDETERMINE),
 * - accumuler des messages explicatifs produits par les tâches ou règles,
 * - servir de support de traçabilité pour les décisions métier.
 *
 * TP3 :
 * - ressource du domaine "REST-ready",
 * - identifiant String obligatoire,
 * - manipulée par les tâches et les règles Drools.
 */
public class ResultatTraitementImpl implements ResultatTraitement {

    /** Identifiant unique du résultat de traitement (obligatoire TP3) */
    private final String id;

    /** Résultat global du traitement de la demande */
    private Resultat resultat;

    /** Messages explicatifs associés aux décisions prises */
    private final Collection<String> messages;

    /**
     * Constructeur principal.
     * Utilisé par la Fabrique pour créer un résultat initialisé.
     *
     * @param id identifiant unique du résultat
     * @param resultat état initial du traitement
     */
    public ResultatTraitementImpl(String id, Resultat resultat) {
        this.id = id;
        this.resultat = resultat;
        this.messages = new ArrayList<>();
    }

    /**
     * Constructeur de convenance.
     * Initialise un résultat avec un identifiant par défaut.
     * Utilisé pour simplifier certaines initialisations.
     */
    public ResultatTraitementImpl(Resultat resultat) {
        this("RESTRT0", resultat);
        // Variante possible : lever une exception si l'ID doit être explicitement fourni
    }

    /** @return identifiant unique du résultat */
    @Override
    public String getID() {
        return id;
    }

    /** @return état courant du résultat de traitement */
    @Override
    public Resultat getResultat() {
        return this.resultat;
    }

    /**
     * Met à jour le résultat global du traitement.
     * Typiquement appelé par les règles Drools ou les tâches métier.
     */
    @Override
    public void setResultat(Resultat resultat) {
        this.resultat = resultat;
    }

    /**
     * @return itérateur sur les messages explicatifs
     */
    @Override
    public Iterator<String> getMessages() {
        return messages.iterator();
    }

    /**
     * Ajoute un message explicatif au résultat.
     * Utilisé pour tracer les raisons d'une acceptation ou d'un refus.
     */
    @Override
    public void ajouteMessage(String message) {
        messages.add(message);
    }
}
