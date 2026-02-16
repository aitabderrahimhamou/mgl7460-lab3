package ca.uqam.mgl7460.tp3.ressources.tests;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.ConditionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceTache;
import ca.uqam.mgl7460.tp3.ressources.types.utils.DefinitionProcessusBuilder;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;


public class CreationDefinitionsProcessusBuilderAvecRegles {

    private static DefinitionProcessus processusComplexe;

    private static DefinitionProcessus processusLineaire;

    private static final Fabrique fabrique = Fabrique.getSingletonFabrique();

    private static final DefinitionProcessusBuilder builder = fabrique.getDefinitionProcessusBuilder();

    private static final String nomFichierReglesEmprunteur = "src/main/resources/ca/uqam/mgl7460/tp3/ressources/drools/regles_emprunteur.drl";

    private static final String nomFichierReglesPropriete = "src/main/resources/ca/uqam/mgl7460/tp3/ressources/drools/regles_propriete.drl";

    private static final String nomFichierReglesPret = "src/main/resources/ca/uqam/mgl7460/tp3/ressources/drools/regles_pret.drl";

    private static final String nomFichierReglesTransitionSiAcceptee = "src/main/resources/ca/uqam/mgl7460/tp3/ressources/drools/regles_trans_si_acceptee.drl";

    private static final String nomFichierReglesTransitionSiRefusee = "src/main/resources/ca/uqam/mgl7460/tp3/ressources/drools/regles_trans_si_refusee.drl";

    private static final String nomFichierReglesTransitionTrue = "src/main/resources/ca/uqam/mgl7460/tp3/ressources/drools/regles_trans_true.drl";

    private static final String nomFichierReglesAffichageErreur = "src/main/resources/ca/uqam/mgl7460/tp3/ressources/drools/regles_affichage_erreurs.drl";

    private static final String nomFichierReglesAffichageAcceptation = "src/main/resources/ca/uqam/mgl7460/tp3/ressources/drools/regles_affichage_acceptation.drl";


    private CreationDefinitionsProcessusBuilderAvecRegles() {}


    public static DefinitionProcessus getProcessusComplexeAvecRegles() {
        // 0.   Il a déjà été. initialisé, retourne le
        if (processusComplexe != null) return processusComplexe;

        // 1.   Création de coquille
        String idProcessusComplexe = builder.creerDefinitionProcessus("Processus éligibilité complexe avec règles", "Processus d'éeligibilité qui sort dès que la demande échoue un critère");
        processusComplexe = fabrique.getDefinitionProcessusByID(idProcessusComplexe);

        // 2.   Creation et ajout de la tache de vérification de l'éligibilité de l'emprunteur
        // 2.a  Création de la tâche
        DefinitionTache eligibiliteEmprunteur = CreationDefinitionsTachesAvecRegles.getTacheEligibiliteEmprunteur(nomFichierReglesEmprunteur);
        String idTacheEligibiliteEmprunteur = eligibiliteEmprunteur.getID();

        // 2.b  Ajout de la tâche
        builder.ajoutePremiereTache(idProcessusComplexe,idTacheEligibiliteEmprunteur);


        // 3.   Création et ajout de la tâche de vérification de propriété
        // 3.a  Création de la tâche
        DefinitionTache eligibilitePropriete = CreationDefinitionsTachesAvecRegles.getTacheEligibilitePropriete(nomFichierReglesPropriete);
        String idTachePropriete = eligibilitePropriete.getID();

        // 3.b  Ajout de la tache a processus complexe
        builder.ajouteTache(idProcessusComplexe,idTachePropriete);
        //processusComplexe.ajouteTache(eligibilitePropriete);
        
        // 4.   Creation et ajout de la tâche de vérification de prêt
        // 4.a création
        DefinitionTache eligibilitePret = CreationDefinitionsTachesAvecRegles.getTacheEligibilitePret(nomFichierReglesPret);
        String idTachePret = eligibilitePret.getID();

        // 4.b ajout de la tâche
        builder.ajouteTache(idProcessusComplexe,idTachePret);
        //processusComplexe.ajouteTache(eligibilitePret);

        // 5.   Création et ajout de la tâche d'affichage du messages d'erreur
        // 5.q  Creation
        DefinitionTache affichageErreurs = CreationDefinitionsTachesAvecRegles.getTacheAffichageErreur(nomFichierReglesAffichageErreur);
        String idTacheErreurs = affichageErreurs.getID();

        // 5.b  Ajout de la tâche
        builder.ajouteTache(idProcessusComplexe,idTacheErreurs);
        //processusComplexe.ajouteTache(affichageErreurs);

        // 6.   Creation et ajout de la tache acceptation
        // 6.a  Création
        DefinitionTache tacheAcceptation = CreationDefinitionsTachesAvecRegles.getTacheAcceptation(nomFichierReglesAffichageAcceptation);
        String idTacheAcceptation = tacheAcceptation.getID();
        // 6.b  Ajout
        builder.ajouteTache(idProcessusComplexe,idTacheAcceptation);
        // processusComplexe.ajouteTache(tacheAcceptation);


        // 7.   Ajouter les transitions

        // 7.a  Les transitions du happy path
        ConditionTransition happyCondition = (InstanceTache tacheSource, DemandePret demandePret) -> demandePret.getResultatTraitement().getResultat() == Resultat.ACCEPTEE;
        
        // 7.a.1    Transition eligibiliteEmprunteur -> eligibilitePropriete
        String idHappy_1 = builder.ajouteTransition(idProcessusComplexe,idTacheEligibiliteEmprunteur,idTachePropriete,nomFichierReglesTransitionSiAcceptee );

        //DefinitionTransition happy_1 = processusComplexe.ajouteTransition(eligibiliteEmprunteur, eligibilitePropriete, happyCondition);
        //happy_1.setNomFichierRegles(nomFichierReglesTransitionSiAcceptee);

        // 7.a.2    Transition eligibilitePropriete -> eligibilitePret
        String idHappy_2 = builder.ajouteTransition(idProcessusComplexe,idTachePropriete,idTachePret,nomFichierReglesTransitionSiAcceptee );

        // DefinitionTransition happy_2 = processusComplexe.ajouteTransition(eligibilitePropriete, eligibilitePret, happyCondition);
        // happy_2.setNomFichierRegles(nomFichierReglesTransitionSiAcceptee);

        // 7.a.3    Transition eligibilitePret -> tacheAcceptation
        String idHappy_3 = builder.ajouteTransition(idProcessusComplexe,idTachePret,idTacheAcceptation,nomFichierReglesTransitionSiAcceptee );
        // DefinitionTransition happy_3 = processusComplexe.ajouteTransition(eligibilitePret,tacheAcceptation, happyCondition);
        // happy_3.setNomFichierRegles(nomFichierReglesTransitionSiAcceptee);

        // 7.b  Les transitions du unhappy path
        ConditionTransition unhappyCondition = (InstanceTache tacheSource, DemandePret demandePret) -> demandePret.getResultatTraitement().getResultat() != Resultat.ACCEPTEE;

        // 7.b.1    Transition eligibiliteEmprunteur -> affichageErreurs
        String idUnhappy_1 = builder.ajouteTransition(idProcessusComplexe,idTacheEligibiliteEmprunteur,idTacheErreurs,nomFichierReglesTransitionSiRefusee );
        //DefinitionTransition unhappy_1 = processusComplexe.ajouteTransition(eligibiliteEmprunteur,affichageErreurs,unhappyCondition);
        //unhappy_1.setNomFichierRegles(nomFichierReglesTransitionSiRefusee);

        // 7.b.2    Transition eligibilitePropriété -> affichageErreurs
        String idUnhappy_2 = builder.ajouteTransition(idProcessusComplexe,idTachePropriete,idTacheErreurs,nomFichierReglesTransitionSiRefusee );
        // DefinitionTransition unhappy_2 = processusComplexe.ajouteTransition(eligibilitePropriete,  affichageErreurs,unhappyCondition);
        // unhappy_2.setNomFichierRegles(nomFichierReglesTransitionSiRefusee);

        // 7.b.3    Transition eligibilitePret -> affichageErreurs
        String idUnhappy_3 = builder.ajouteTransition(idProcessusComplexe,idTachePret,idTacheErreurs,nomFichierReglesTransitionSiRefusee );
        // DefinitionTransition unhappy_3 = processusComplexe.ajouteTransition(eligibilitePret,  affichageErreurs,unhappyCondition);
        // unhappy_3.setNomFichierRegles(nomFichierReglesTransitionSiRefusee);

        return processusComplexe;
    }

    public static DefinitionProcessus getProcessusLineaireAvecRegles() {
        // 0.   Il a déjà été. initialisé, retourne le
        if (processusLineaire != null) return processusLineaire;

        // 1.   Création de coquille
        processusLineaire = fabrique.creerDefinitionProcessus("Processus éligibilité simple avec règles", "Processus d'éeligibilité qui évalue les trois critères avec des règles, l'un à la suite de l'autre même si le premier échoue");
        String idProcessusLineaire = processusLineaire.getID();

        // 2.   Création et ajout de la tache qui est la vérification de l'éligibilité de l'emprunteur
        // 2.a  Création
        DefinitionTache eligibiliteEmprunteur = CreationDefinitionsTachesAvecRegles.getTacheEligibiliteEmprunteur(nomFichierReglesEmprunteur);
        String idTacheEmprunteur = eligibiliteEmprunteur.getID();
        // 2.b  Ajout
        builder.ajoutePremiereTache(idProcessusLineaire,idTacheEmprunteur);
        //processusLineaire.ajoutePremiereTache(eligibiliteEmprunteur);

        // 3.   Creation et ajouter de la tâche de vérification de propriété, et de la transition entre emprunteur et propriété
        // 3.a.     Création de la tache
        DefinitionTache eligibilitePropriete = CreationDefinitionsTachesAvecRegles.getTacheEligibilitePropriete(nomFichierReglesPropriete);
        String idTachePropriete = eligibilitePropriete.getID();
        // 3.b  ajout de la tâche
        builder.ajouteTache(idProcessusLineaire,idTachePropriete);
        // processusLineaire.ajouteTache(eligibilitePropriete);
        // 3.c  Ajouter la transition entre eligibiliteEmprunteur et eligibilitePropriete
        builder.ajouteTransition(idProcessusLineaire,idTacheEmprunteur,idTachePropriete,nomFichierReglesTransitionTrue);
        //ConditionTransition conditionTransition = (InstanceTache tacheSource, DemandePret demandePret) -> true;
        //DefinitionTransition goThrough= processusLineaire.ajouteTransition(eligibiliteEmprunteur, eligibilitePropriete, conditionTransition);
        //goThrough.setNomFichierRegles(nomFichierReglesTransitionTrue);

        // 4.   Création et ajout de la tâche de vérification de prêt et de la transition propriete --> pret
        // 4.a.     creation  de la tâche
        String idTachePret = builder.creerDefinitionTache("Tâche eligibilité du pret","Tâche qui vérifie les paramètres financiers du prêt",nomFichierReglesPret);
        // 4.b .    Ajout de la tâche
        builder.ajouteTache(idProcessusLineaire,idTachePret);
        //DefinitionTache eligibilitePret = CreationDefinitionsTachesAvecRegles.getTacheEligibilitePret(nomFichierReglesPret);
        //processusLineaire.ajouteTache(eligibilitePret);

        // 4.c.     Ajouter la transition entre eligibilitePropriete et eligibilitePret
        builder.ajouteTransition(idProcessusLineaire,idTachePropriete, idTachePret,nomFichierReglesTransitionTrue);
            // on va utiliser la même condition, qui n'en est pas une
        //DefinitionTransition anotherGoThrough= processusLineaire.ajouteTransition(eligibilitePropriete, eligibilitePret, conditionTransition);
        //anotherGoThrough.setNomFichierRegles(nomFichierReglesTransitionTrue);

        return processusLineaire;
    }


}
