package ca.uqam.mgl7460.tp3.ressources.implementations.utils;

import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.utils.DefinitionProcessusBuilder;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;

public class DefinitionProcessusBuilderImpl implements DefinitionProcessusBuilder {

    private Fabrique fabrique = Fabrique.getSingletonFabrique();

    @Override
    public String creerDefinitionTache(String nom, String description, String nomFichierRegles) {
        DefinitionTache tache = fabrique.creerDefinitionTache(nom, description);
        tache.setNomFichierRegles(nomFichierRegles);
        return tache.getID();
    }

    @Override
    public String creerDefinitionTransition(String idTacheSource, String idTacheDestination, String nomFichierRegles) {
        DefinitionTache source = fabrique.getDefinitionTacheByID(idTacheSource);
        DefinitionTache dest = fabrique.getDefinitionTacheByID(idTacheDestination);
        if (source != null && dest != null) {
            DefinitionTransition transition = fabrique.creerDefinitionTransition(source, dest);
            transition.setNomFichierRegles(nomFichierRegles);
            return transition.getID();
        }
        return null;
    }

    @Override
    public String creerDefinitionProcessus(String nomProcessus, String descriptionProcessus) {
        DefinitionProcessus processus = fabrique.creerDefinitionProcessus(nomProcessus, descriptionProcessus);
        return processus.getID();
    }

    @Override
    public void ajouteTache(String idProcessus, String idDefinitionTache) {
        DefinitionProcessus processus = fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache tache = fabrique.getDefinitionTacheByID(idDefinitionTache);
        if (processus != null && tache != null) {
            processus.ajouteTache(tache);
        }
    }

    @Override
    public void ajouteTransition(String idProcessus, String idDefinitionTransition) {
        DefinitionProcessus processus = fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTransition transition = fabrique.getDefinitionTransitionByID(idDefinitionTransition);
        if (processus != null && transition != null) {
            processus.ajouteTransition(transition);
        }
    }

    @Override
    public String ajouteTransition(String idProcessus, String idTacheSource, String idTacheDestination,
            String nomsFichiersRegles) {
        String idTransition = creerDefinitionTransition(idTacheSource, idTacheDestination, nomsFichiersRegles);
        if (idTransition != null) {
            ajouteTransition(idProcessus, idTransition);
        }
        return idTransition;
    }

    @Override
    public String getIdPremiereTache(String idProcessus) {
        DefinitionProcessus processus = fabrique.getDefinitionProcessusByID(idProcessus);
        if (processus != null && processus.getPremiereTache() != null) {
            return processus.getPremiereTache().getID();
        }
        return null;
    }

    @Override
    public void setPremiereTache(String idProcessus, String idTache) {
        DefinitionProcessus processus = fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache tache = fabrique.getDefinitionTacheByID(idTache);
        if (processus != null && tache != null) {
            processus.setPremiereTache(tache);
        }
    }

    @Override
    public void ajoutePremiereTache(String idProcessus, String idTache) {
        ajouteTache(idProcessus, idTache);
        setPremiereTache(idProcessus, idTache);
    }

    @Override
    public boolean isTacheFinale(String idProcessus, String idTache) {
        DefinitionProcessus processus = fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache tache = fabrique.getDefinitionTacheByID(idTache);
        if (processus != null && tache != null) {
            return processus.isTacheFinale(tache);
        }
        return false;
    }
}
