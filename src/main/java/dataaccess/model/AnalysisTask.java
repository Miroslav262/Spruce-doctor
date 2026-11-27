package dataaccess.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class AnalysisTask {

    private final UUID id;
    private AnalysisStatus status;

    private String geoJson;
    private String earthEngineOperation;
    private String resultPath;
    private String errorMessage;

    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    public AnalysisTask(String geoJson) {
        this.id = UUID.randomUUID();
        this.geoJson = geoJson;

        this.status = AnalysisStatus.PENDING;

        this.createdAt = LocalDateTime.now();
        this.updatedAt = createdAt;
    }

    public UUID getId() {
        return id;
    }

    public AnalysisStatus getStatus() {
        return status;
    }

    public void setStatus(AnalysisStatus status) {
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }

    public String getGeoJson() {
        return geoJson;
    }

    public String getEarthEngineOperation() {
        return earthEngineOperation;
    }

    public void setEarthEngineOperation(String operation) {
        this.earthEngineOperation = operation;
        this.updatedAt = LocalDateTime.now();
    }

    public String getResultPath() {
        return resultPath;
    }

    public void setResultPath(String resultPath) {
        this.resultPath = resultPath;
        this.updatedAt = LocalDateTime.now();
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
        this.updatedAt = LocalDateTime.now();
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}