
package services.analysis;

import dataaccess.model.AnalysisPage;
import dataaccess.model.AnalysisTask;
import dataaccess.model.AnalysisResult;
import services.earthengine.model.AnalysisParameters;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface IAnalysisService {

    UUID createAnalysis(
            AnalysisParameters parameters
    ) throws Exception;

    Optional<AnalysisTask> getAnalysis(
            UUID id
    ) throws SQLException;

    List<AnalysisResult> getAnalysisResults(
            UUID taskId
    ) throws SQLException;

    Optional<InputStream> getAnalysisResult(
            UUID taskId,
            String indexName
    ) throws SQLException, IOException;

    void writeResultsArchive(
            UUID taskId,
            OutputStream outputStream
    ) throws Exception;

    void deleteAnalysis(
            UUID id
    ) throws SQLException, IOException;

    AnalysisPage getAnalyses(
            int page,
            int pageSize
    ) throws Exception;
}
