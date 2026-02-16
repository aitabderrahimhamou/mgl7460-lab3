package ca.uqam.mgl7460.tp3.ressources.types.processus.instances;

/**
 * Porte-résultat utilisé par Drools pour indiquer si une transition est autorisée.
 *
 * Principe :
 *  - caPasse(...) crée un ResultatTransition(ok=false) et l'insère dans la KieSession
 *  - une règle Drools met ok=true si la condition de transition est satisfaite
 *  - caPasse(...) retourne resultat.isOk()
 */
public class ResultatTransition {

    // false par défaut : si aucune règle ne l’active, la transition est refusée
    private boolean ok = false;

    /** Retourne true si la transition est autorisée par les règles. */
    public boolean isOk() {
        return ok;
    }

    /** Permet à une règle Drools d'autoriser/refuser la transition. */
    public void setOk(boolean ok) {
        this.ok = ok;
    }
}
