package services.earthengine;

public record EarthEngineOperation(
        boolean done,
        String errorMessage
) {
    public boolean hasError() {
        return errorMessage != null;
    }
}
