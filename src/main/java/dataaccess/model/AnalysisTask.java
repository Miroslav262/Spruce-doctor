package dataaccess.model;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.UUID;

public record AnalysisTask(UUID id, String geoJson, LocalDate dateStart, LocalDate dateEnd, double cloudMax,
                           AnalysisStatus status, String errorMessage, OffsetDateTime createdAt,
                           OffsetDateTime updatedAt) {

}