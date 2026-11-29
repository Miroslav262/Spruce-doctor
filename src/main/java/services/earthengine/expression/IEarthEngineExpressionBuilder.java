package services.earthengine.expression;

import services.earthengine.model.NdmiAnalysisParameters;

public interface IEarthEngineExpressionBuilder {

    String buildNdmiExpression(
            NdmiAnalysisParameters parameters
    ) throws Exception;
}