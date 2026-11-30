package dataaccess.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public class AnalysisTask {

    private final UUID id;
    private final String geoJson;
    private final LocalDate dateStart;
    private final LocalDate dateEnd;
    private final double cloudMax;

    private AnalysisStatus status;
    private String errorMessage;

    private final OffsetDateTime createdAt;
    private OffsetDateTime updatedAt;

    public AnalysisTask(
            UUID id,
            String geoJson,
            LocalDate dateStart,
            LocalDate dateEnd,
            double cloudMax,
            AnalysisStatus status,
            String errorMessage,
            OffsetDateTime createdAt,
            OffsetDateTime updatedAt
    ) {
        this.id = id;
        this.geoJson = geoJson;
        this.dateStart = dateStart;
        this.dateEnd = dateEnd;
        this.cloudMax = cloudMax;
        this.status = status;
        this.errorMessage = errorMessage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }

    public UUID getId() {
        return id;
    }

    public String getGeoJson() {
        return geoJson;
    }

    public LocalDate getDateStart() {
        return dateStart;
    }

    public LocalDate getDateEnd() {
        return dateEnd;
    }

    public double getCloudMax() {
        return cloudMax;
    }

    public AnalysisStatus getStatus() {
        return status;
    }

    public String getErrorMessage() {
        return errorMessage;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}