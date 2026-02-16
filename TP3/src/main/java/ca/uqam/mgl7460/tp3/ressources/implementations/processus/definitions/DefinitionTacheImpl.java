package ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions;

import java.util.UUID;

import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.TraitementTache;

public class DefinitionTacheImpl implements DefinitionTache {

    private String id;
    private String nom;
    private String description;
    private TraitementTache traitementTache;
    private String nomFichierRegles;

    public DefinitionTacheImpl(String nom, String description) {
        this.id = "DEFTAC-" + UUID.randomUUID().toString();
        this.nom = nom;
        this.description = description;
    }

    public DefinitionTacheImpl(String nom, String description, TraitementTache traitementTache) {
        this(nom, description);
        this.traitementTache = traitementTache;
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
