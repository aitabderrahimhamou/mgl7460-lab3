package ca.uqam.mgl7460.tp3.ressources.implementations.domaine;

import java.time.Instant;
import java.util.UUID;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandeurPret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Propriete;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Resultat;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.ResultatTraitement;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.TermesPret;

public class DemandePretImpl implements DemandePret {

    private String id;
    private Instant dateDemande;
    private DemandeurPret demandeurPret;
    private Propriete propriete;
    private float montantPret;
    private float miseDeFonds;
    private ResultatTraitement resultatTraitement;
    private float prixAchat;
    private TermesPret termesPret;

    public DemandePretImpl(Propriete propriete, DemandeurPret demandeur) {
        this(propriete, demandeur, 0, 0);
    }

    public DemandePretImpl(Propriete propriete, DemandeurPret demandeur, float prixAchat, float miseDeFonds) {
        this.id = "DPH-" + UUID.randomUUID().toString();
        this.dateDemande = Instant.now();
        this.propriete = propriete;
        this.demandeurPret = demandeur;
        this.prixAchat = prixAchat;
        this.miseDeFonds = miseDeFonds;
        this.montantPret = prixAchat - miseDeFonds;
        this.resultatTraitement = new ResultatTraitementImpl(Resultat.NONDETERMINE);
    }

    @Override
    public String getID() {
        return id;
    }

    @Override
    public String getNumeroDemande() {
        return id;
    }

    @Override
    public Instant getDateDemande() {
        return dateDemande;
    }

    @Override
    public DemandeurPret getDemandeurPret() {
        return demandeurPret;
    }

    @Override
    public Propriete getPropriete() {
        return propriete;
    }

    @Override
    public float getMontantPret() {
        return montantPret;
    }

    public float getMiseDeFonds() {
        return miseDeFonds;
    }

    @Override
    public float getMontantMiseDeFonds() {
        return miseDeFonds;
    }

    @Override
    public void setMontantMiseDeFonds(float montant) {
        this.miseDeFonds = montant;
    }

    @Override
    public ResultatTraitement getResultatTraitement() {
        return resultatTraitement;
    }

    @Override
    public void setResultatTraitement(ResultatTraitement etat) {
        this.resultatTraitement = etat;
    }

    @Override
    public float getRatioEmpruntValeur() {
        if (propriete != null && propriete.getValeurDeMarche() > 0) {
            return montantPret / propriete.getValeurDeMarche();
        }
        return 0;
    }

    @Override
    public float getPrixAchat() {
        return prixAchat;
    }

    @Override
    public void setPrixAchat(float prixAchat) {
        this.prixAchat = prixAchat;
    }

    @Override
    public TermesPret getTermesPret() {
        return termesPret;
    }

    @Override
    public void setTermesPret(TermesPret terms) {
        this.termesPret = terms;
    }
}
