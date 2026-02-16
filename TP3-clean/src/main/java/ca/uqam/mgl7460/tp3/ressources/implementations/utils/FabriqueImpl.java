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
import ca.uqam.mgl7460.tp3.ressources.types.utils.DemandePretBuilder;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;
import ca.uqam.mgl7460.tp3.ressources.types.utils.InstanceProcessusLauncher;

import java.util.HashMap;
import java.util.Map;
import java.util.logging.Logger;

/**
 * Implémentation concrète de l'interface Fabrique.
 * 
 * Cette classe est une fabrique (Factory Pattern) responsable de la création
 * de tous les objets du domaine et du processus. Elle implémente également
 * le pattern Singleton pour garantir une instance unique.
 * 
 * La fabrique maintient des "data stores" en mémoire (HashMap) qui simulent
 * une base de données persistante, permettant de retrouver les objets par leur ID.
 * 
 * @TP3: Ajout de la gestion des IDs pour toutes les entités, permettant
 * de les référencer dans un contexte client-serveur REST.
 */
public class FabriqueImpl implements Fabrique {

    // Le Singleton Fabrique
    private static Fabrique singleton = null;

    public static Fabrique getSingleton() {
        if (singleton == null) singleton = new FabriqueImpl();
        return singleton;
    }

    // // Le Singleton DefinitionProcessusBuilder
    private DefinitionProcessusBuilder definitionProcessusBuilder;

    private DemandePretBuilder demandePretBuilder;

    private InstanceProcessusLauncher instanceProcessusLauncher;

    @Override
    public DefinitionProcessusBuilder getDefinitionProcessusBuilder() {
        if (this.definitionProcessusBuilder == null)
            this.definitionProcessusBuilder = new DefinitionProcessusBuilderImpl(this);
        return this.definitionProcessusBuilder;
    }

    @Override
    public DemandePretBuilder getDemandePretBuilder() {
        if (this.demandePretBuilder == null)
            this.demandePretBuilder = new DemandePretBuilderImpl();
        return this.demandePretBuilder;
    }

    @Override
    public InstanceProcessusLauncher getInstanceProcessusLauncher() {
        if (this.instanceProcessusLauncher == null)
            this.instanceProcessusLauncher = new InstanceProcessusLauncherImpl();
        return this.instanceProcessusLauncher;
    }

    // Data stores volatiles (Simuler une base de donnees persitante) pour les entites
    private final Map<String, Propriete> proprietes = new HashMap<>();
    private final Map<String, DemandeurPret> demandeurs = new HashMap<>();
    private final Map<String, DemandePret> demandes = new HashMap<>();

    private final Map<String, DefinitionTache> defTaches = new HashMap<>();
    private final Map<String, DefinitionTransition> defTransitions = new HashMap<>();
    private final Map<String, DefinitionProcessus> defProcessus = new HashMap<>();

    private final Map<String, InstanceProcessus> instProcessus = new HashMap<>();
    private final Map<String, InstanceTache> instTaches = new HashMap<>();

    // Utilise pour l'incrementation des IDs dans les data stores. Dans une BDD, cela se fait automatiquement
    private int cPROP = 0;
    private int cDEMD = 0;
    private int cDPR = 0;
    private int cDEFTAC = 0;
    private int cDEFTR = 0;
    private int cDEFPROC = 0;
    private int cINSTPROC = 0;
    private int cINSTTAC = 0;

    private String nextPROP()    { return "PROP" + (++cPROP); }
    private String nextDEMD()    { return "DEMD" + (++cDEMD); }
    private String nextDPR()     { return "DPH" + (++cDPR); }

    private String nextDEFTAC()  { return "DEFTAC" + (++cDEFTAC); }
    private String nextDEFTR()   { return "DEFTR" + (++cDEFTR); }
    private String nextDEFPROC() { return "DEFPROC" + (++cDEFPROC); }

    private String nextINSTPROC(){ return "INSTPROC" + (++cINSTPROC); }
    private String nextINSTTAC() { return "INSTTAC" + (++cINSTTAC); }


    @Override public Propriete getProprieteByID(String id) { return proprietes.get(id); }
    @Override public DemandeurPret getDemandeurPretByID(String id) { return demandeurs.get(id); }
    @Override public DemandePret getDemandePretByID(String id) { return demandes.get(id); }
    @Override public DefinitionTache getDefinitionTacheByID(String id) { return defTaches.get(id); }
    @Override public DefinitionTransition getDefinitionTransitionByID(String id) { return defTransitions.get(id); }
    @Override public DefinitionProcessus getDefinitionProcessusByID(String id) { return defProcessus.get(id); }
    @Override public InstanceProcessus getInstanceProcessusByID(String id) { return instProcessus.get(id); }


    @Override
    public Propriete creerPropriete(Adresse adresse) {
        String id = nextPROP();
        Propriete p = new ProprieteImpl(id, adresse);
        proprietes.put(id, p);
        return p;
    }

    @Override
    public Propriete creerPropriete(Adresse adresse, float valeurMarche) {
        String id = nextPROP();
        Propriete p = new ProprieteImpl(id, adresse, valeurMarche);
        proprietes.put(id, p);
        return p;
    }

    @Override
    public DemandeurPret creerDemandeurPret(String prenom, String nom, String nas) {
        String id = nextDEMD();
        DemandeurPret d = new DemandeurPretImpl(id, prenom, nom, nas);
        demandeurs.put(id, d);
        return d;
    }

    @Override
    public DemandeurPret creerDemandeurPret(String prenom, String nom, String nas,
                                            float revenuAnnuel, float obligationsAnnuelles, int scoreCredit) {
        DemandeurPret demandeur = creerDemandeurPret(prenom, nom, nas);
        demandeur.setRevenuAnnuel(revenuAnnuel);
        demandeur.setObligationsAnnuelles(obligationsAnnuelles);
        demandeur.setScoreCredit(scoreCredit);
        return demandeur;
    }

    @Override
    public DemandePret creerDemandePret(Propriete propriete, DemandeurPret demandeurPret) {
        String id = nextDPR();
        DemandePret dp = new DemandePretImpl(id, demandeurPret, propriete);
        demandes.put(id, dp);
        return dp;
    }

    @Override
    public DemandePret creerDemandePret(Propriete propriete, DemandeurPret demandeurPret,
                                        float prixAchat, float miseDeFonds) {
        String id = nextDPR();
        DemandePret dp = new DemandePretImpl(demandeurPret, propriete, id, prixAchat, miseDeFonds);
        demandes.put(id, dp);
        return dp;
    }

    @Override
    public ResultatTraitement creerResultatTraitement(Resultat resultat) {
        return new ResultatTraitementImpl(resultat);
    }


    @Override
    public DefinitionTache creerDefinitionTache(String nom, String description) {
        String id = nextDEFTAC();
        DefinitionTache t = new DefinitionTacheImpl(nom, id, description);
        defTaches.put(id, t);
        return t;
    }

    @Override
    public DefinitionTache creerDefinitionTache(String nom, String description, TraitementTache traitementTache) {
        String id = nextDEFTAC();
        DefinitionTache t = new DefinitionTacheImpl(nom, description, id, traitementTache);
        defTaches.put(id, t);
        return t;
    }

    @Override
    public DefinitionProcessus creerDefinitionProcessus(String nomProcessus, String descriptionProcessus) {
        String id = nextDEFPROC();
        DefinitionProcessus p = new DefinitionProcessusImpl(id, nomProcessus, descriptionProcessus);
        defProcessus.put(id, p);
        return p;
    }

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

    @Override
    public DefinitionTransition creerDefinitionTransition(DefinitionTache tacheSource, DefinitionTache tacheDestination) {
        ConditionTransition alwaysTrue = (tache, demande) -> true;
        return creerDefinitionTransition(tacheSource, tacheDestination, alwaysTrue);
    }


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

    @Override
    public InstanceTache creerInstanceTache(InstanceProcessus instanceProcessus, DefinitionTache definitionTache) {
        String id = nextINSTTAC();
        InstanceTache it = new InstanceTacheImpl(id, definitionTache, instanceProcessus);
        instTaches.put(id, it);
        return it;
    }
}
