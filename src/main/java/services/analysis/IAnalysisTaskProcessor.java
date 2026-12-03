package services.analysis;

import java.util.UUID;

public interface IAnalysisTaskProcessor extends AutoCloseable{

    void submit(UUID taskId);
}
