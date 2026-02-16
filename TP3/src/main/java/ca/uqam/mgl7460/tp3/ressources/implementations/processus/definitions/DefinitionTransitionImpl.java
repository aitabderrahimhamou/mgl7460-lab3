package ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions;

import java.util.UUID;

import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.ConditionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;

public class DefinitionTransitionImpl implements DefinitionTransition {

    private String id;
    private DefinitionTache tacheSource;
    private DefinitionTache tacheDestination;
    private ConditionTransition conditionTransition;
    private String nomFichierRegles;

    public DefinitionTransitionImpl(DefinitionTache tacheSource, DefinitionTache tacheDestination,
            ConditionTransition conditionTransition) {
        this.id = UUID.randomUUID().toString();
        this.tacheSource = tacheSource;
        this.tacheDestination = tacheDestination;
        this.conditionTransition = conditionTransition;
    }

    @Override
    public String getID() {
        return id;
    }

    @Override
    public DefinitionTache getTachesource() {
        return tacheSource;
    }

    @Override
    public DefinitionTache getTacheDestination() {
        return tacheDestination;
    }

    @Override
    public ConditionTransition getConditionTransition() {
        return conditionTransition;
    }

    @Override
    public void setNomFichierRegles(String nomFichierDrools) {
        this.nomFichierRegles = nomFichierDrools;
    }

    @Override
    public String getNomFichierRegles() {
        return nomFichierRegles;
    }

    @Override
    public boolean caPasse(InstanceProcessus instanceProcessus) {
        if (conditionTransition != null) {
            return conditionTransition.isTransitionOK(instanceProcessus.getTacheCourante(),
                    instanceProcessus.getDemandePret());
        }
        return true;
    }
}
