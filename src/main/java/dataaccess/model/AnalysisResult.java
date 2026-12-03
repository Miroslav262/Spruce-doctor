package dataaccess.model;

import java.time.OffsetDateTime;

public record AnalysisResult(long id, String indexName, String fileName, OffsetDateTime createdAt) {

}