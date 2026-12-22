package com.sit.labinventory.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 *
 * Stores a maintenance activity performed or planned for a piece of equipment.
 */

public class MaintenanceRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String recordId;
    private final String assetId;
    private final LocalDate maintenanceDate;
    private final String performedBy;
    private final String details;
    private final String status;

    /**
     * Creates a maintenance record.
     *
     * @param recordId unique maintenance record identifier
     * @param assetId identifier of the related equipment
     * @param maintenanceDate date of the maintenance activity
     * @param performedBy person who performed or will perform the work
     * @param details description of the work
     * @param status maintenance status
     */
    public MaintenanceRecord(String recordId, String assetId, LocalDate maintenanceDate,
                             String performedBy, String details, String status) {
        this.recordId = recordId;
        this.assetId = assetId;
        this.maintenanceDate = maintenanceDate;
        this.performedBy = performedBy;
        this.details = details;
        this.status = status;
    }

    /**
     * Returns the maintenance record identifier.
     *
     * @return record identifier
     */
    public String getRecordId() {
        return recordId;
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
     * Returns the maintenance date.
     *
     * @return maintenance date
     */
    public LocalDate getMaintenanceDate() {
        return maintenanceDate;
    }

    /**
     * Returns the person responsible for the work.
     *
     * @return responsible person
     */
    public String getPerformedBy() {
        return performedBy;
    }

    /**
     * Returns the maintenance details.
     *
     * @return maintenance description
     */
    public String getDetails() {
        return details;
    }

    /**
     * Returns the current maintenance status.
     *
     * @return maintenance status
     */
    public String getStatus() {
        return status;
    }
}
