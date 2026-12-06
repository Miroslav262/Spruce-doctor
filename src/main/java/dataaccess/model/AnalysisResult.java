package dataaccess.model;

import java.time.OffsetDateTime;

public class AnalysisResult {

    private final long id;
    private final String indexName;
    private final String fileName;
    private final OffsetDateTime createdAt;

    public AnalysisResult(
            long id,
            String indexName,
            String fileName,
            OffsetDateTime createdAt
    ) {
        this.id = id;
        this.indexName = indexName;
        this.fileName = fileName;
        this.createdAt = createdAt;
    }

    public long getId() {
        return id;
    }

    public String getIndexName() {
        return indexName;
    }

    public String getFileName() {
        return fileName;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }
}