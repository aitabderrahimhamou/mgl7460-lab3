package ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions;

import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.TraitementTache;

/**
 * Implémentation concrète de l'interface DefinitionTache.
 * 
 * Cette classe représente la définition d'une tâche dans un processus de traitement.
 * Une tâche est caractérisée par:
 * - un nom et une description
 * - un traitement à exécuter (TraitementTache) pour le mode EXPRESSIONS_LAMBDA
 * - un fichier de règles Drools pour le mode REGLES_DROOLS
 */
public class DefinitionTacheImpl implements DefinitionTache {

    private String nom;
    private final String id;
    private String description;

    private TraitementTache traitementTache;

    private String nomFichierRegles;

    public DefinitionTacheImpl(String nom, String id, String description) {
        this.nom = nom;
        this.id = id;
        this.description = description;
    }
    @Override
    public String getID() {
        return id;
    }
    public DefinitionTacheImpl(String nom, String description, String id, TraitementTache traitementTache){
        this(nom, id, description);
        this.traitementTache = traitementTache;
    }

    public DefinitionTacheImpl(String nom, String description, String id, String nomFichier){
        this(nom, id, description);
        this.nomFichierRegles = nomFichier;
    }

    @Override
    public String getNom() {
        return nom;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public TraitementTache getTraitementTache() {
        return traitementTache;
    }

    @Override
    public void setTraitementTache(TraitementTache traitementTache) {
        this.traitementTache = traitementTache;
    }

    @Override
    public String getNomFichierRegles() {
        return nomFichierRegles;
    }

    @Override
    public void setNomFichierRegles(String nomFichierDrools) {
        this.nomFichierRegles = nomFichierDrools;
    }

}
