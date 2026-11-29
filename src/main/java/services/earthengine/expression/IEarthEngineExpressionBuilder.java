package services.earthengine.expression;

import services.earthengine.model.NdmiAnalysisParameters;

public interface IEarthEngineExpressionBuilder {

    String buildNdmiExpression(NdmiAnalysisParameters parameters) throws Exception;
    String buildNdviExpression(NdmiAnalysisParameters parameters) throws Exception;
    String buildPriExpression(NdmiAnalysisParameters parameters) throws Exception;
    String buildCiRedEdgeExpression(NdmiAnalysisParameters parameters) throws Exception;
}