package ca.uqam.mgl7460.tp3.ressources.implementations.utils;

import ca.uqam.mgl7460.tp3.ressources.types.domaine.DemandePret;
import ca.uqam.mgl7460.tp3.ressources.types.domaine.ResultatTraitement;
import ca.uqam.mgl7460.tp3.ressources.types.processus.definitions.DefinitionProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.processus.instances.InstanceProcessus;
import ca.uqam.mgl7460.tp3.ressources.types.utils.Fabrique;
import ca.uqam.mgl7460.tp3.ressources.types.utils.InstanceProcessusLauncher;

public class InstanceProcessusLauncherImpl implements InstanceProcessusLauncher {

    private static InstanceProcessusLauncher singleton = null;
    private Fabrique fabrique = Fabrique.getSingletonFabrique();

    private InstanceProcessusLauncherImpl() {
    }

    public static InstanceProcessusLauncher getSingleton() {
        if (singleton == null) {
            singleton = new InstanceProcessusLauncherImpl();
        }
        return singleton;
    }

    @Override
    public String creerInstanceProcessus(String idDefinitionProcessus, String idDemandePret) {
        DefinitionProcessus def = fabrique.getDefinitionProcessusByID(idDefinitionProcessus);
        DemandePret demande = fabrique.getDemandePretByID(idDemandePret);
        if (def != null && demande != null) {
            InstanceProcessus instance = fabrique.creerInstanceProcessus(def, demande);
            return instance.getID();
        }
        return null;
    }

    @Override
    public String lancerInstanceProcessusAvecId(String idInstanceProcessus) {
        InstanceProcessus instance = fabrique.getInstanceProcessusByID(idInstanceProcessus);
        if (instance != null) {
            try {
                instance.demarrer();

                // Construct JSON response
                String etat = instance.getEtatProcessus().etatTraitement().toString();
                ResultatTraitement res = instance.getDemandePret().getResultatTraitement();
                String resultat = (res != null && res.getResultat() != null) ? res.getResultat().toString()
                        : "NONDETERMINE";

                StringBuilder messages = new StringBuilder("[");
                if (res != null && res.getMessages() != null) {
                    java.util.Iterator<String> it = res.getMessages();
                    while (it.hasNext()) {
                        messages.append("\"").append(it.next()).append("\",");
                    }
                    if (messages.length() > 1) {
                        messages.setLength(messages.length() - 1); // remove last comma
                    }
                }
                messages.append("]");

                return String.format(
                        "{ \"etatProcessus\" : \"%s\", \"resultatTraitement\" : { \"resultat\" : \"%s\", \"messages\" : %s } }",
                        etat, resultat, messages.toString());

            } catch (Exception e) {
                e.printStackTrace();
                return "{ \"error\": \"" + e.getMessage() + "\" }";
            }
        }
        return null;
    }
}
