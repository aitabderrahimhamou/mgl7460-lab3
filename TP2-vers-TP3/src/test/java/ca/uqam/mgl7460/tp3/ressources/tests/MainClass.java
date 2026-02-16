package ca.uqam.mgl7460.tp3.ressources.tests;

import java.util.logging.Level;
import java.util.logging.Logger;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.EtatTraitement;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.ExceptionDefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;

public class MainClass {

    public static void main(String[] args) {

        Logger logger = Logger.getLogger("Test Logger");
        Fabrique fabrique = Fabrique.getSingletonFabrique();
        
        // 2.   Création de définition de processus
        
        DefinitionProcessus processusLineaireAvecRegles = CreationDefinitionsProcessusAvecRegles.getProcessusLineaireAvecRegles();
        DemandePret demandePret = CreationDemandesPret.getDemandeRevenuTropFaible();
        // 3.   Création d'instance de processus
        InstanceProcessus instanceProcessusLineaire = fabrique.creerInstanceProcessus(processusLineaireAvecRegles, demandePret);
        instanceProcessusLineaire.setLogger(logger);

        try {
            instanceProcessusLineaire.demarrer();
            if (instanceProcessusLineaire.getTacheCourante().getDefinitionTache().equals(CreationDefinitionsTaches.getTacheEligibilitePret()))
                logger.log(Level.INFO,"Cool, je me suis rendu jusqu'à la fin");
            if (instanceProcessusLineaire.getEtatProcessus().etatTraitement() == EtatTraitement.TERMINE)
                logger.log(Level.INFO, "Cool, l'exécution à réussi");
        } catch (ExceptionDefinitionProcessus e) {
            e.printStackTrace();
        }
    }
    
}
