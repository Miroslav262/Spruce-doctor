package dataaccess.model;

public class EarthEngineOperationStatus {

    private final boolean done;
    private final String errorMessage;

    public EarthEngineOperationStatus(
            boolean done,
            String errorMessage) {

        this.done = done;
        this.errorMessage = errorMessage;
    }

    public boolean isDone() {
        return done;
    }

    public boolean hasError() {
        return errorMessage != null;
    }

    public String getErrorMessage() {
        return errorMessage;
    }
}