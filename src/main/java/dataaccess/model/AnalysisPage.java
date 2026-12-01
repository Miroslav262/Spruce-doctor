package dataaccess.model;

import java.util.List;

public record AnalysisPage(
        List<AnalysisTask> items,
        int page,
        int pageSize,
        long totalItems,
        long totalPages
) {
}