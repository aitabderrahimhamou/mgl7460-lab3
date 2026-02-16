package ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.ConditionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;

public class DefinitionProcessusImpl implements DefinitionProcessus {

    private String id;
    private String nom;
    private String description;
    private List<DefinitionTache> taches;
    private List<DefinitionTransition> transitions;
    private DefinitionTache premiereTache;

    public DefinitionProcessusImpl(String nom, String description) {
        this.id = "DEFPROC-" + UUID.randomUUID().toString();
        this.nom = nom;
        this.description = description;
        this.taches = new ArrayList<>();
        this.transitions = new ArrayList<>();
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
    public Iterator<DefinitionTache> getTaches() {
        return taches.iterator();
    }

    @Override
    public void ajouteTache(DefinitionTache definitionTache) {
        taches.add(definitionTache);
    }

    @Override
    public void ajouteTransition(DefinitionTransition definitionTransition) {
        transitions.add(definitionTransition);
    }

    @Override
    public DefinitionTransition ajouteTransition(DefinitionTache tacheSource, DefinitionTache tacheDestination,
            ConditionTransition... conditions) {
        ConditionTransition condition = (conditions.length > 0) ? conditions[0] : null;
        DefinitionTransition dt = Fabrique.getSingletonFabrique().creerDefinitionTransition(tacheSource,
                tacheDestination, condition);
        ajouteTransition(dt);
        return dt;
    }

    @Override
    public Iterator<DefinitionTransition> getTransitionsSortantesDe(DefinitionTache tache) {
        return transitions.stream()
                .filter(t -> t.getTachesource().getID().equals(tache.getID()))
                .collect(Collectors.toList())
                .iterator();
    }

    @Override
    public DefinitionTache getPremiereTache() {
        return premiereTache;
    }

    @Override
    public void setPremiereTache(DefinitionTache tache) {
        this.premiereTache = tache;
    }

    @Override
    public void ajoutePremiereTache(DefinitionTache tache) {
        ajouteTache(tache);
        setPremiereTache(tache);
    }

    @Override
    public boolean isTacheFinale(DefinitionTache tache) {
        Iterator<DefinitionTransition> it = getTransitionsSortantesDe(tache);
        return !it.hasNext();
    }
}
