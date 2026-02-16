package ca.uqam.mgl7460.tp3.ressources.implementations.processus.instances;

import java.util.logging.Logger;

import org.kie.api.runtime.KieSession;

import ca.uqam.mgl7460.tp3.ressources.drools.UtilitaireRegles;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionTache;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.EtatTraitement;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceTache;

public class InstanceTacheImpl implements InstanceTache {

    private DefinitionTache definitionTache;
    private InstanceProcessus processusEnglobant;
    private EtatTraitement etat;
    private DemandePret demandePret;

    public InstanceTacheImpl(DefinitionTache definitionTache, InstanceProcessus processusEnglobant) {
        this.definitionTache = definitionTache;
        this.processusEnglobant = processusEnglobant;
        this.demandePret = processusEnglobant.getDemandePret();
        this.etat = EtatTraitement.PRET;
    }

    @Override
    public DefinitionTache getDefinitionTache() {
        return definitionTache;
    }

    @Override
    public EtatTraitement getEtatInstanceTache() {
        return etat;
    }

    @Override
    public void setEtatInstanceTache(EtatTraitement etat) {
        this.etat = etat;
    }

    @Override
    public InstanceProcessus getProcessusEnglobant() {
        return processusEnglobant;
    }

    @Override
    public DemandePret getDemandePret() {
        return demandePret;
    }

    @Override
    public void setDemandePret(DemandePret demande) {
        this.demandePret = demande;
    }

    @Override
    public void executer()
            throws ca.uqam.mgl7460.tp3.ressources.types.processus.instances.ExceptionDefinitionProcessus {
        this.etat = EtatTraitement.ENCOURS;

        String regles = definitionTache.getNomFichierRegles();
        if (regles != null && !regles.isEmpty()) {
            KieSession kSession = UtilitaireRegles.getKieSessionPourFichier(regles);
            if (kSession != null) {
                kSession.insert(demandePret);
                kSession.fireAllRules();
                kSession.dispose();
            }
        } else if (definitionTache.getTraitementTache() != null) {
            boolean succes = definitionTache.getTraitementTache().traiteDemandePret(demandePret,
                    Logger.getLogger(InstanceTacheImpl.class.getName()));
            if (!succes) {
                demandePret.getResultatTraitement()
                        .setResultat(ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat.REFUSEE);
                demandePret.getResultatTraitement().ajouteMessage("Echec de la tache: " + definitionTache.getNom());
            } else {
                if (demandePret.getResultatTraitement()
                        .getResultat() != ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat.REFUSEE) {
                    demandePret.getResultatTraitement()
                            .setResultat(ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat.ACCEPTEE);
                }
            }
        }

        this.etat = EtatTraitement.TERMINE;
        processusEnglobant.signalerFinTache(this);
    }
}
