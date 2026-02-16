package ca.uqam.mgl7460.tp3.ressources.implementations.utils;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.Adresse;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandeurPret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.Propriete;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.ProvinceOuTerritoire;
import ca.uqam.mgl7460.tp3.ressources.types.utils.DemandePretBuilder;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;

/**
 * Implémentation concrète de l'interface DemandePretBuilder.
 * 
 * Cette classe permet de construire des demandes de prêt et leurs composants
 * (demandeurs, propriétés) en manipulant uniquement des identificateurs (String).
 * Elle facilite la création d'objets complexes dans un contexte REST
 * où les données arrivent sous forme de paramètres simples.
 * 
 * Le builder convertit automatiquement les chaînes de caractères en types
 * appropriés (ex: "QUEBEC" -> ProvinceOuTerritoire.QUEBEC).
 */
public class DemandePretBuilderImpl implements DemandePretBuilder {

    private static DemandePretBuilder singleton = null;
    private Fabrique fabrique = Fabrique.getSingletonFabrique();

    public DemandePretBuilderImpl() {
    }


    @Override
    public String creerProprieteAvecAdresse(String numeroPorte, String numeroRue, String nomRue, String ville,
            String codeProvince, String codePostal) {
        ProvinceOuTerritoire province = ProvinceOuTerritoire.valueOf(codeProvince);
        Adresse adresse = new Adresse(numeroPorte, numeroRue, nomRue, ville, province, codePostal);
        Propriete propriete = fabrique.creerPropriete(adresse);
        return propriete.getID();
    }

    @Override
    public float setValeurMarcheProprieteWithId(String idPropriete, float valeurMarche) {
        Propriete propriete = fabrique.getProprieteByID(idPropriete);
        if (propriete != null) {
            propriete.setValeurDeMarche(valeurMarche);
            return propriete.getValeurDeMarche();
        }
        return -1;
    }

    @Override
    public String creerDemandeurPret(String nom, String prenom, String NAS) {
        DemandeurPret demandeur = fabrique.creerDemandeurPret(prenom, nom, NAS);
        return demandeur.getID();
    }

    @Override
    public String creerDemandeurPret(String nom, String prenom, String NAS, float revenuAnnuel, int coteCredit,
            float obligationsAnnuelles) {
        DemandeurPret demandeur = fabrique.creerDemandeurPret(prenom, nom, NAS, revenuAnnuel, obligationsAnnuelles,
                coteCredit);
        return demandeur.getID();
    }

    @Override
    public String creerDemandePret(String idDemandeurPret, String idPropriete, float miseDeFonds, float prixAchat) {
        Propriete propriete = fabrique.getProprieteByID(idPropriete);
        DemandeurPret demandeur = fabrique.getDemandeurPretByID(idDemandeurPret);
        if (propriete != null && demandeur != null) {
            DemandePret demande = fabrique.creerDemandePret(propriete, demandeur, prixAchat, miseDeFonds);
            return demande.getID();
        }
        return null;
    }

    @Override
    public int setCoteCreditDemandeurWithId(String idDemamdeur, int coteCredit) {
        DemandeurPret demandeur = fabrique.getDemandeurPretByID(idDemamdeur);
        if (demandeur != null) {
            demandeur.setScoreCredit(coteCredit);
            return demandeur.getScoreCredit();
        }
        return -100;
    }

    @Override
    public float setRevenuAnnuelDemandeurWithId(String idDemandeur, float revenuAnnuel) {
        DemandeurPret demandeur = fabrique.getDemandeurPretByID(idDemandeur);
        if (demandeur != null) {
            demandeur.setRevenuAnnuel(revenuAnnuel);
            return demandeur.getRevenuAnnuel();
        }
        return -1;
    }

    @Override
    public float setObligationsAnnuellesWithId(String idDemandeur, float obligationsAnnuelle) {
        DemandeurPret demandeur = fabrique.getDemandeurPretByID(idDemandeur);
        if (demandeur != null) {
            demandeur.setObligationsAnnuelles(obligationsAnnuelle);
            return demandeur.getObligationsAnnuelles();
        }
        return -1;
    }

    @Override
    public float setMiseDeFondsDemandePretWithId(String idDemandePret, float miseDeFonds) {
        DemandePret demande = fabrique.getDemandePretByID(idDemandePret);
        if (demande != null) {
            demande.setMontantMiseDeFonds(miseDeFonds);
            return demande.getMontantMiseDeFonds();
        }
        return -1;
    }

    @Override
    public float setPrixAchatDemandePretWithId(String idDemandePret, float prixAchat) {
        DemandePret demande = fabrique.getDemandePretByID(idDemandePret);
        if (demande != null) {
            demande.setPrixAchat(prixAchat);
            return demande.getPrixAchat();
        }
        return -1;
    }
}
