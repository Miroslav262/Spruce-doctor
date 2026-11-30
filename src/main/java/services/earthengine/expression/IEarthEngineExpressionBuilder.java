package services.earthengine.expression;

import services.earthengine.model.AnalysisParameters;

public interface IEarthEngineExpressionBuilder {

    String buildNdmiExpression(AnalysisParameters parameters) throws Exception;
    String buildNdviExpression(AnalysisParameters parameters) throws Exception;
    String buildPriExpression(AnalysisParameters parameters) throws Exception;
    String buildCiRedEdgeExpression(AnalysisParameters parameters) throws Exception;
}