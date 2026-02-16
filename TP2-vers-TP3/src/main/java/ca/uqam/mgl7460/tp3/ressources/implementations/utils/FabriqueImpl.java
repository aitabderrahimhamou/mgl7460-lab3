package ca.uqam.mgl7460.tp3.ressources.implementations.utils;

import ca.uqam.mgl7460.tp3.ressources.implementations.domaine.DemandePretImpl;
import ca.uqam.mgl7460.tp3.ressources.implementations.domaine.DemandeurPretImpl;
import ca.uqam.mgl7460.tp3.ressources.implementations.domaine.ProprieteImpl;
import ca.uqam.mgl7460.tp3.ressources.implementations.domaine.ResultatTraitementImpl;

import ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions.DefinitionProcessusImpl;
import ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions.DefinitionTacheImpl;
import ca.uqam.mgl7460.tp3.ressources.implementations.processus.definitions.DefinitionTransitionImpl;

import ca.uqam.mgl7460.tp3.ressources.implementations.processus.instances.InstanceProcessusImpl;
import ca.uqam.mgl7460.tp3.ressources.implementations.processus.instances.InstanceTacheImpl;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.Adresse;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandeurPret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Propriete;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.ResultatTraitement;

import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.ConditionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTransition;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.TraitementTache;

import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceTache;

import ca.uqam.mgl7460.tp3.ressources.types.utils.DefinitionProcessusBuilder;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Implémentation de la Fabrique (Factory + Singleton).
 *
 * Rôle :
 * - créer toutes les entités du domaine (DemandePret, DemandeurPret, Propriete, ResultatTraitement),
 * - créer les définitions de processus (DefinitionProcessus, DefinitionTache, DefinitionTransition),
 * - créer les instances exécutables (InstanceProcessus, InstanceTache),
 * - fournir des méthodes getByID pour simuler l'accès à une base de données.
 *
 * TP3 :
 * - la Fabrique sert aussi de point central pour la création des ressources "REST-ready"
 *   (IDs String, accès par ID, etc.).
 */
public class FabriqueImpl implements Fabrique {

    // =========================================================
    // ===================== SINGLETON =========================
    // =========================================================

    /** Instance unique (Singleton) de la Fabrique */
    private static Fabrique singleton = null;

    /**
     * Accès global à l'unique instance de Fabrique.
     * (Pattern Singleton)
     */
    public static Fabrique getSingleton() {
        if (singleton == null) singleton = new FabriqueImpl();
        return singleton;
    }

    // =========================================================
    // ===================== BUILDER TP3 =======================
    // =========================================================

    /**
     * Builder utilisé pour construire un processus à partir d'IDs (TP3),
     * typiquement dans un contexte REST / manipulation indirecte.
     */
    private DefinitionProcessusBuilder definitionProcessusBuilder;

    /**
     * Retourne le builder. Initialisation lazy (créé uniquement si nécessaire).
     */
    @Override
    public DefinitionProcessusBuilder getDefinitionProcessusBuilder() {
        if (definitionProcessusBuilder == null)
            this.definitionProcessusBuilder = new DefinitionProcessusBuilderImpl(this);
        return this.definitionProcessusBuilder;
    }

    // =========================================================
    // ===================== STOCKAGE ==========================
    // =========================================================

    /**
     * Stockage volatile simulant une base de données.
     * Les objets sont indexés par leur ID.
     */
    private final Map<String, Propriete> proprietes = new HashMap<>();
    private final Map<String, DemandeurPret> demandeurs = new HashMap<>();
    private final Map<String, DemandePret> demandes = new HashMap<>();

    private final Map<String, DefinitionTache> defTaches = new HashMap<>();
    private final Map<String, DefinitionTransition> defTransitions = new HashMap<>();
    private final Map<String, DefinitionProcessus> defProcessus = new HashMap<>();

    private final Map<String, InstanceProcessus> instProcessus = new HashMap<>();
    private final Map<String, InstanceTache> instTaches = new HashMap<>();

    // =========================================================
    // ===================== GENERATION IDs ====================
    // =========================================================

    /**
     * Compteurs d'IDs. Dans une vraie BDD, l'ID serait généré automatiquement.
     */
    private int cPROP = 0;
    private int cDEMD = 0;
    private int cDPR = 0;
    private int cDEFTAC = 0;
    private int cDEFTR = 0;
    private int cDEFPROC = 0;
    private int cINSTPROC = 0;
    private int cINSTTAC = 0;

    // Méthodes utilitaires pour produire des IDs lisibles
    private String nextPROP()    { return "PROP" + (++cPROP); }
    private String nextDEMD()    { return "DEMD" + (++cDEMD); }
    private String nextDPR()     { return "DPR" + (++cDPR); }

    private String nextDEFTAC()  { return "DEFTAC" + (++cDEFTAC); }
    private String nextDEFTR()   { return "DEFTR" + (++cDEFTR); }
    private String nextDEFPROC() { return "DEFPROC" + (++cDEFPROC); }

    private String nextINSTPROC(){ return "INSTPROC" + (++cINSTPROC); }
    private String nextINSTTAC() { return "INSTTAC" + (++cINSTTAC); }

    // =========================================================
    // ===================== GET BY ID =========================
    // =========================================================

    /** Accès aux entités stockées par ID */
    @Override public Propriete getProprieteByID(String id) { return proprietes.get(id); }
    @Override public DemandeurPret getDemandeurPretByID(String id) { return demandeurs.get(id); }
    @Override public DemandePret getDemandePretByID(String id) { return demandes.get(id); }
    @Override public DefinitionTache getDefinitionTacheByID(String id) { return defTaches.get(id); }
    @Override public DefinitionTransition getDefinitionTransitionByID(String id) { return defTransitions.get(id); }
    @Override public DefinitionProcessus getDefinitionProcessusByID(String id) { return defProcessus.get(id); }
    @Override public InstanceProcessus getInstanceProcessusByID(String id) { return instProcessus.get(id); }

    // =========================================================
    // ===================== DOMAINE ===========================
    // =========================================================

    /**
     * Crée une propriété (sans valeur marchande initiale).
     */
    @Override
    public Propriete creerPropriete(Adresse adresse) {
        String id = nextPROP();
        Propriete p = new ProprieteImpl(id, adresse);
        proprietes.put(id, p);
        return p;
    }

    /**
     * Crée une propriété avec valeur marchande initiale.
     */
    @Override
    public Propriete creerPropriete(Adresse adresse, float valeurMarche) {
        String id = nextPROP();
        Propriete p = new ProprieteImpl(id, adresse, valeurMarche);
        proprietes.put(id, p);
        return p;
    }

    /**
     * Crée un demandeur de prêt (infos de base).
     */
    @Override
    public DemandeurPret creerDemandeurPret(String prenom, String nom, String nas) {
        String id = nextDEMD();
        DemandeurPret d = new DemandeurPretImpl(id, prenom, nom, nas);
        demandeurs.put(id, d);
        return d;
    }

    /**
     * Crée un demandeur de prêt et initialise des attributs financiers.
     */
    @Override
    public DemandeurPret creerDemandeurPret(String prenom, String nom, String nas,
                                            float revenuAnnuel, float obligationsAnnuelles, int scoreCredit) {
        DemandeurPret demandeur = creerDemandeurPret(prenom, nom, nas);
        demandeur.setRevenuAnnuel(revenuAnnuel);
        demandeur.setObligationsAnnuelles(obligationsAnnuelles);
        demandeur.setScoreCredit(scoreCredit);
        return demandeur;
    }

    /**
     * Crée une demande de prêt (version simple).
     */
    @Override
    public DemandePret creerDemandePret(Propriete propriete, DemandeurPret demandeurPret) {
        String id = nextDPR();
        DemandePret dp = new DemandePretImpl(id, demandeurPret, propriete);
        demandes.put(id, dp);
        return dp;
    }

    /**
     * Crée une demande de prêt avec prix d'achat et mise de fonds.
     * (Méthode demandée dans certaines variantes de l'interface)
     */
    @Override
    public DemandePret creerDemandePret(Propriete propriete, DemandeurPret demandeurPret,
                                        float prixAchat, float miseDeFonds) {
        String id = nextDPR();
        DemandePret dp = new DemandePretImpl(demandeurPret, propriete, id, prixAchat, miseDeFonds);
        demandes.put(id, dp);
        return dp;
    }

    /**
     * Crée un résultat de traitement avec un état initial.
     */
    @Override
    public ResultatTraitement creerResultatTraitement(Resultat resultat) {
        return new ResultatTraitementImpl(resultat);
    }

    // =========================================================
    // ===================== DEFINITIONS =======================
    // =========================================================

    /**
     * Crée une définition de tâche (sans traitement).
     */
    @Override
    public DefinitionTache creerDefinitionTache(String nom, String description) {
        String id = nextDEFTAC();
        DefinitionTache t = new DefinitionTacheImpl(nom, id, description);
        defTaches.put(id, t);
        return t;
    }

    /**
     * Crée une définition de tâche avec un traitement lambda (TP2).
     */
    @Override
    public DefinitionTache creerDefinitionTache(String nom, String description, TraitementTache traitementTache) {
        String id = nextDEFTAC();
        DefinitionTache t = new DefinitionTacheImpl(nom, description, id, traitementTache);
        defTaches.put(id, t);
        return t;
    }

    /**
     * Crée une définition de processus (workflow).
     */
    @Override
    public DefinitionProcessus creerDefinitionProcessus(String nomProcessus, String descriptionProcessus) {
        String id = nextDEFPROC();
        DefinitionProcessus p = new DefinitionProcessusImpl(id, nomProcessus, descriptionProcessus);
        defProcessus.put(id, p);
        return p;
    }

    /**
     * Crée une transition avec condition explicite (lambda TP2 ou fallback).
     * En TP3, la condition peut être remplacée par un fichier Drools via setNomFichierRegles.
     */
    @Override
    public DefinitionTransition creerDefinitionTransition(DefinitionTache tacheSource,
                                                          DefinitionTache tacheDestination,
                                                          ConditionTransition conditionTransition) {
        String id = nextDEFTR();

        DefinitionTransitionImpl tr = new DefinitionTransitionImpl(
                tacheSource,
                tacheDestination,
                conditionTransition,
                id
        );

        defTransitions.put(id, tr);
        return tr;
    }

    /**
     * Crée une transition inconditionnelle (condition toujours vraie).
     */
    @Override
    public DefinitionTransition creerDefinitionTransition(DefinitionTache tacheSource,
                                                          DefinitionTache tacheDestination) {
        ConditionTransition alwaysTrue = (tache, demande) -> true;
        return creerDefinitionTransition(tacheSource, tacheDestination, alwaysTrue);
    }

    // =========================================================
    // ===================== INSTANCES =========================
    // =========================================================

    /**
     * Crée une instance de processus (exécution d'une définition).
     */
    @Override
    public InstanceProcessus creerInstanceProcessus(DefinitionProcessus definitionProcessus, DemandePret demandePret) {
        String id = nextINSTPROC();

        InstanceProcessus ip = new InstanceProcessusImpl(
                id,
                definitionProcessus,
                demandePret,
                Logger.getLogger(definitionProcessus.getNom())
        );

        instProcessus.put(id, ip);
        return ip;
    }

    /**
     * Crée une instance de tâche (exécution d'une définition de tâche dans un processus).
     */
    @Override
    public InstanceTache creerInstanceTache(InstanceProcessus instanceProcessus, DefinitionTache definitionTache) {
        String id = nextINSTTAC();
        InstanceTache it = new InstanceTacheImpl(id, definitionTache, instanceProcessus);
        instTaches.put(id, it);
        return it;
    }
}
