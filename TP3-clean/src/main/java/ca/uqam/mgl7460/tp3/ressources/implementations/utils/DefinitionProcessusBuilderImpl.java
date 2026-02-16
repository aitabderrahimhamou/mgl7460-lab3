package ca.uqam.mgl7460.tp3.ressources.implementations.utils;

import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.utils.DefinitionProcessusBuilder;

/**
 * Implémentation concrète de l'interface DefinitionProcessusBuilder.
 * 
 * Cette classe permet de construire des définitions de processus en manipulant
 * uniquement des identificateurs (String) plutôt que des références d'objets.
 * Cela est essentiel pour l'architecture REST où le client ne peut pas
 * manipuler directement les objets qui vivent côté serveur.
 * 
 * Le builder utilise la Fabrique pour créer les objets concrets et
 * les associer entre eux.
 */
class DefinitionProcessusBuilderImpl implements DefinitionProcessusBuilder {

    private final FabriqueImpl fabrique;

    public DefinitionProcessusBuilderImpl(FabriqueImpl fabrique) {
        this.fabrique = fabrique;
    }

    @Override
    public String creerDefinitionTache(String nom, String description, String nomFichierRegles) {
        DefinitionTache t = fabrique.creerDefinitionTache(nom, description);

        if (nomFichierRegles != null) {
            try {
                t.getClass()
                        .getMethod("setNomFichierRegles", String.class)
                        .invoke(t, nomFichierRegles);
            } catch (Exception ignored) {
                // OK si la classe n'a pas ce setter
            }
        }
        return t.getID();
    }

    @Override
    public String creerDefinitionTransition(String idTacheSource, String idTacheDestination, String nomFichierRegles) {
        DefinitionTache src = fabrique.getDefinitionTacheByID(idTacheSource);
        DefinitionTache dst = fabrique.getDefinitionTacheByID(idTacheDestination);

        DefinitionTransition tr = fabrique.creerDefinitionTransition(src, dst);

        if (nomFichierRegles != null) {
            try {
                tr.getClass()
                        .getMethod("setNomFichierRegles", String.class)
                        .invoke(tr, nomFichierRegles);
            } catch (Exception ignored) {
                // OK si pas de setter
            }
        }
        return tr.getID();
    }

    @Override
    public String creerDefinitionProcessus(String nomProcessus, String descriptionProcessus) {
        DefinitionProcessus p = fabrique.creerDefinitionProcessus(nomProcessus, descriptionProcessus);
        return p.getID();
    }

    @Override
    public void ajouteTache(String idProcessus, String idDefinitionTache) {
        DefinitionProcessus p = fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache t = fabrique.getDefinitionTacheByID(idDefinitionTache);
        p.ajouteTache(t);
    }

    @Override
    public void ajouteTransition(String idProcessus, String idDefinitionTransition) {
        DefinitionProcessus p = fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTransition tr = fabrique.getDefinitionTransitionByID(idDefinitionTransition);
        p.ajouteTransition(tr);
    }

    @Override
    public String ajouteTransition(String idProcessus, String idTacheSource, String idTacheDestination, String nomFichierRegles) {
        String idTr = creerDefinitionTransition(idTacheSource, idTacheDestination, nomFichierRegles);
        ajouteTransition(idProcessus, idTr);
        return idTr;
    }

    @Override
    public String getIdPremiereTache(String idProcessus) {
        DefinitionProcessus p = fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache premiere = p.getPremiereTache();
        return (premiere == null) ? null : premiere.getID();
    }

    @Override
    public void setPremiereTache(String idProcessus, String idTache) {
        DefinitionProcessus p = fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache t = fabrique.getDefinitionTacheByID(idTache);
        p.setPremiereTache(t);
    }

    @Override
    public void ajoutePremiereTache(String idProcessus, String idTache) {
        ajouteTache(idProcessus, idTache);
        setPremiereTache(idProcessus, idTache);
    }

    @Override
    public boolean isTacheFinale(String idProcessus, String idTache) {
        DefinitionProcessus p = fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache t = fabrique.getDefinitionTacheByID(idTache);
        return p.isTacheFinale(t);
    }
}
