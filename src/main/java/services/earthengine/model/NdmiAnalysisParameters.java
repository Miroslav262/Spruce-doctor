package services.earthengine.model;

import java.time.LocalDate;

public class NdmiAnalysisParameters {

    private final String geoJson;
    private final LocalDate dateStart;
    private final LocalDate dateEnd;
    private final double cloudMax;

    public NdmiAnalysisParameters(
            String geoJson,
            LocalDate dateStart,
            LocalDate dateEnd,
            double cloudMax
    ) {
        this.geoJson = geoJson;
        this.dateStart = dateStart;
        this.dateEnd = dateEnd;
        this.cloudMax = cloudMax;
    }

    public String getGeoJson() {
        return geoJson;
    }

    public LocalDate getDateStart() {
        return dateStart;
    }

    public LocalDate getDateEnd() {
        return dateEnd;
    }

    public double getCloudMax() {
        return cloudMax;
    }
}