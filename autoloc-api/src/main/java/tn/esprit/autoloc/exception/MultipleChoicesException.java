package tn.esprit.autoloc.exception;

/**
 * Levée lorsqu'une recherche censée retourner un seul résultat en trouve plusieurs.
 */
public class MultipleChoicesException extends RuntimeException {

    public MultipleChoicesException(String ressource, String attribut, Object valeur) {
        super("Plusieurs " + ressource + " trouvés avec " + attribut + " = " + valeur);
    }

    public MultipleChoicesException(String message) {
        super(message);
    }
}
