package ca.uqam.mgl7460.tp3.ressources.implementations.utils;

import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.utils.DefinitionProcessusBuilder;

/**
 * Implémentation du DefinitionProcessusBuilder.
 *
 * Rôle :
 * - construire un processus métier en manipulant uniquement des identifiants (String),
 * - servir d'intermédiaire entre une couche externe (ex. REST, scripts, tests)
 *   et la Fabrique réelle,
 * - éviter de manipuler directement les objets internes (encapsulation).
 *
 * TP3 :
 * - ce builder est requis pour permettre la création incrémentale
 *   d’un processus à partir d’IDs,
 * - il supporte l'association optionnelle de fichiers de règles Drools
 *   aux tâches et aux transitions.
 */
class DefinitionProcessusBuilderImpl implements DefinitionProcessusBuilder {

    /** Référence vers la Fabrique concrète utilisée pour créer/récupérer les objets */
    private final FabriqueImpl fabrique;

    /**
     * Constructeur du builder.
     *
     * @param fabrique fabrique utilisée pour créer et retrouver les définitions
     */
    public DefinitionProcessusBuilderImpl(FabriqueImpl fabrique) {
        this.fabrique = fabrique;
    }

    /**
     * Crée une définition de tâche.
     *
     * @param nom nom fonctionnel de la tâche
     * @param description description de la tâche
     * @param nomFichierRegles nom optionnel du fichier Drools (.drl)
     * @return identifiant de la tâche créée
     */
    @Override
    public String creerDefinitionTache(String nom,
                                       String description,
                                       String nomFichierRegles) {

        // Création de la tâche via la Fabrique
        DefinitionTache t = fabrique.creerDefinitionTache(nom, description);

        // Association optionnelle d'un fichier de règles Drools (TP3)
        if (nomFichierRegles != null) {
            try {
                t.getClass()
                        .getMethod("setNomFichierRegles", String.class)
                        .invoke(t, nomFichierRegles);
            } catch (Exception ignored) {
                // Tolérance : certaines implémentations peuvent ne pas supporter Drools
            }
        }

        return t.getID();
    }

    /**
     * Crée une définition de transition entre deux tâches.
     *
     * @param idTacheSource ID de la tâche source
     * @param idTacheDestination ID de la tâche destination
     * @param nomFichierRegles nom optionnel du fichier Drools
     * @return identifiant de la transition créée
     */
    @Override
    public String creerDefinitionTransition(String idTacheSource,
                                            String idTacheDestination,
                                            String nomFichierRegles) {

        // Récupération des tâches source et destination
        DefinitionTache src = fabrique.getDefinitionTacheByID(idTacheSource);
        DefinitionTache dst = fabrique.getDefinitionTacheByID(idTacheDestination);

        // Création de la transition (par défaut inconditionnelle)
        DefinitionTransition tr = fabrique.creerDefinitionTransition(src, dst);

        // Association optionnelle d'un fichier Drools
        if (nomFichierRegles != null) {
            try {
                tr.getClass()
                        .getMethod("setNomFichierRegles", String.class)
                        .invoke(tr, nomFichierRegles);
            } catch (Exception ignored) {
                // OK si l’implémentation ne supporte pas les règles
            }
        }

        return tr.getID();
    }

    /**
     * Crée une définition de processus (workflow).
     *
     * @return identifiant du processus créé
     */
    @Override
    public String creerDefinitionProcessus(String nomProcessus,
                                           String descriptionProcessus) {
        DefinitionProcessus p =
                fabrique.creerDefinitionProcessus(nomProcessus, descriptionProcessus);
        return p.getID();
    }

    /**
     * Ajoute une tâche existante à un processus existant.
     */
    @Override
    public void ajouteTache(String idProcessus,
                            String idDefinitionTache) {

        DefinitionProcessus p =
                fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache t =
                fabrique.getDefinitionTacheByID(idDefinitionTache);

        p.ajouteTache(t);
    }

    /**
     * Ajoute une transition existante à un processus.
     */
    @Override
    public void ajouteTransition(String idProcessus,
                                 String idDefinitionTransition) {

        DefinitionProcessus p =
                fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTransition tr =
                fabrique.getDefinitionTransitionByID(idDefinitionTransition);

        p.ajouteTransition(tr);
    }

    /**
     * Méthode de confort :
     * - crée une transition,
     * - puis l'ajoute immédiatement au processus.
     *
     * @return identifiant de la transition créée
     */
    @Override
    public String ajouteTransition(String idProcessus,
                                   String idTacheSource,
                                   String idTacheDestination,
                                   String nomFichierRegles) {

        String idTr =
                creerDefinitionTransition(
                        idTacheSource,
                        idTacheDestination,
                        nomFichierRegles
                );

        ajouteTransition(idProcessus, idTr);
        return idTr;
    }

    /**
     * @return identifiant de la première tâche du processus,
     *         ou null si elle n'est pas définie.
     */
    @Override
    public String getIdPremiereTache(String idProcessus) {

        DefinitionProcessus p =
                fabrique.getDefinitionProcessusByID(idProcessus);

        DefinitionTache premiere = p.getPremiereTache();
        return (premiere == null) ? null : premiere.getID();
    }

    /**
     * Définit la tâche initiale du processus.
     */
    @Override
    public void setPremiereTache(String idProcessus,
                                 String idTache) {

        DefinitionProcessus p =
                fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache t =
                fabrique.getDefinitionTacheByID(idTache);

        p.setPremiereTache(t);
    }

    /**
     * Ajoute une tâche au processus et la définit
     * simultanément comme première tâche.
     */
    @Override
    public void ajoutePremiereTache(String idProcessus,
                                    String idTache) {

        ajouteTache(idProcessus, idTache);
        setPremiereTache(idProcessus, idTache);
    }

    /**
     * Indique si une tâche est finale dans un processus.
     * Une tâche est finale si aucune transition ne sort d'elle.
     */
    @Override
    public boolean isTacheFinale(String idProcessus,
                                 String idTache) {

        DefinitionProcessus p =
                fabrique.getDefinitionProcessusByID(idProcessus);
        DefinitionTache t =
                fabrique.getDefinitionTacheByID(idTache);

        return p.isTacheFinale(t);
    }
}
