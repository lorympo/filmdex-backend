package lorenzomariapiscolla.filmdex.exceptions;

import java.util.List;

public class ValidationException extends RuntimeException {

    private final List<String> errorsList;

    public ValidationException(List<String> errorsList) {
        super("Ci sono stati errori di validazione nel payload");
        this.errorsList = errorsList;
    }

    public List<String> getErrorsList() {
        return errorsList;
    }
}
