package com.sit.labinventory.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
*
 * Records a fault reported for laboratory equipment and its repair progress.
 */

public class FaultReport implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String reportId;
    private final String assetId;
    private final LocalDate reportDate;
    private final String reportedBy;
    private final String description;
    private String repairStatus;

    /**
     * Creates a fault report.
     *
     * @param reportId unique fault report identifier
     * @param assetId related equipment identifier
     * @param reportDate date the fault was reported
     * @param reportedBy person reporting the fault
     * @param description description of the fault
     * @param repairStatus current repair status
     */
    public FaultReport(String reportId, String assetId, LocalDate reportDate,
                       String reportedBy, String description, String repairStatus) {
        this.reportId = reportId;
        this.assetId = assetId;
        this.reportDate = reportDate;
        this.reportedBy = reportedBy;
        this.description = description;
        this.repairStatus = repairStatus;
    }

    /**
     * Returns the fault report identifier.
     *
     * @return report identifier
     */
    public String getReportId() {
        return reportId;
    }

    /**
     * Returns the related equipment identifier.
     *
     * @return equipment asset identifier
     */
    public String getAssetId() {
        return assetId;
    }

    /**
     * Returns the date the fault was reported.
     *
     * @return report date
     */
    public LocalDate getReportDate() {
        return reportDate;
    }

    /**
     * Returns the person who reported the fault.
     *
     * @return reporting person
     */
    public String getReportedBy() {
        return reportedBy;
    }

    /**
     * Returns the fault description.
     *
     * @return fault description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Returns the current repair status.
     *
     * @return repair status
     */
    public String getRepairStatus() {
        return repairStatus;
    }

    /**
     * Updates the repair status.
     *
     * @param repairStatus new repair status
     */
    public void setRepairStatus(String repairStatus) {
        this.repairStatus = repairStatus;
    }
}
