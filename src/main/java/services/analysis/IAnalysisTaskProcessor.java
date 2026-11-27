package services.analysis;

import java.util.UUID;

public interface IAnalysisTaskProcessor extends AutoCloseable{

    public void submit(UUID taskId);
}
