package dataaccess.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class Analysis {

    private UUID id;

    private String earthEngineOperation;

    private AnalysisStatus status;

    private String inputFilePath;

    private String resultFilePath;

    private String errorMessage;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    public Analysis(UUID id, String earthEngineOperation, AnalysisStatus status, String inputFilePath, String resultFilePath, String errorMessage, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.earthEngineOperation = earthEngineOperation;
        this.status = status;
        this.inputFilePath = inputFilePath;
        this.resultFilePath = resultFilePath;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    public Analysis(){}

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getEarthEngineOperation() {
        return earthEngineOperation;
    }

    public void setEarthEngineOperation(String earthEngineOperation) {
        this.earthEngineOperation = earthEngineOperation;
    }

    public AnalysisStatus getStatus() {
        return status;
    }

    public void setStatus(AnalysisStatus status) {
        this.status = status;
    }

    public String getInputFilePath() {
        return inputFilePath;
    }

    public void setInputFilePath(String inputFilePath) {
        this.inputFilePath = inputFilePath;
    }

    public String getResultFilePath() {
        return resultFilePath;
    }

    public void setResultFilePath(String resultFilePath) {
        this.resultFilePath = resultFilePath;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}