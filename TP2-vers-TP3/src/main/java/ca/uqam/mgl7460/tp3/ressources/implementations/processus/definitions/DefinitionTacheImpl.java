package ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions;

import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.TraitementTache;

/**
 * Implémentation d'une définition de tâche dans un processus.
 *
 * Rôle :
 * - représente une étape abstraite du workflow,
 * - peut être exécutée soit par une lambda Java (TP2),
 *   soit par un fichier de règles Drools (TP3).
 *
 * Cette classe est une ressource de définition :
 * - elle ne contient aucune logique d'exécution directe,
 * - elle sert de modèle aux instances de tâches (`InstanceTache`).
 */
public class DefinitionTacheImpl implements DefinitionTache {

    /** Nom fonctionnel de la tâche (lisible pour l'utilisateur) */
    private String nom;

    /** Identifiant unique de la tâche (obligatoire – TP3 / REST) */
    private final String id;

    /** Description textuelle de la tâche */
    private String description;

    /**
     * Traitement associé à la tâche (mode EXPRESSIONS_LAMBDA – TP2).
     * Peut être null si l'exécution se fait via Drools.
     */
    private TraitementTache traitementTache;

    /**
     * Nom du fichier de règles Drools associé à la tâche (TP3).
     * Si présent, l'exécution se fera via le moteur de règles.
     */
    private String nomFichierRegles;

    /**
     * Constructeur de base.
     * Utilisé pour créer une tâche sans logique d'exécution immédiate.
     */
    public DefinitionTacheImpl(String nom, String id, String description) {
        this.nom = nom;
        this.id = id;
        this.description = description;
    }

    /** @return identifiant unique de la tâche */
    @Override
    public String getID() {
        return id;
    }

    /**
     * Constructeur avec traitement lambda (TP2).
     * La logique d'exécution est définie en Java.
     */
    public DefinitionTacheImpl(String nom,
                               String description,
                               String id,
                               TraitementTache traitementTache) {
        this(nom, id, description);
        this.traitementTache = traitementTache;
    }

    /**
     * Constructeur avec fichier de règles Drools (TP3).
     * La logique d'exécution est définie dans un fichier .drl.
     */
    public DefinitionTacheImpl(String nom,
                               String description,
                               String id,
                               String nomFichier) {
        this(nom, id, description);
        this.nomFichierRegles = nomFichier;
    }

    /** @return nom de la tâche */
    @Override
    public String getNom() {
        return nom;
    }

    /** @return description de la tâche */
    @Override
    public String getDescription() {
        return description;
    }

    /** Met à jour la description de la tâche */
    @Override
    public void setDescription(String description) {
        this.description = description;
    }

    /**
     * @return traitement lambda associé à la tâche (si présent).
     * Utilisé uniquement en mode EXPRESSIONS_LAMBDA.
     */
    @Override
    public TraitementTache getTraitementTache() {
        return traitementTache;
    }

    /** Définit le traitement lambda de la tâche */
    @Override
    public void setTraitementTache(TraitementTache traitementTache) {
        this.traitementTache = traitementTache;
    }

    /**
     * @return nom du fichier de règles Drools associé à la tâche.
     * Si null, l'exécution ne se fait pas via Drools.
     */
    @Override
    public String getNomFichierRegles() {
        return nomFichierRegles;
    }

    /** Associe un fichier de règles Drools à la tâche */
    @Override
    public void setNomFichierRegles(String nomFichierDrools) {
        this.nomFichierRegles = nomFichierDrools;
    }
}
