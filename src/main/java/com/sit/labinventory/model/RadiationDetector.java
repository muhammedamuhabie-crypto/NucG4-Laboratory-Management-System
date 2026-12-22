package com.sit.labinventory.model;

import java.time.LocalDate;

/**
 * Represents a radiation detector used in a nuclear engineering laboratories.
 */
public class RadiationDetector extends Equipment {

    private static final long serialVersionUID = 1L;

    private String detectorType;

    /**
     * Creates a radiation detector record.
     *
     * @param assetId unique asset identifier
     * @param name detector name
     * @param location laboratory location
     * @param condition current condition
     * @param assignedUser responsible person
     * @param calibrationDate latest calibration date
     * @param nextMaintenanceDate planned maintenance date
     * @param description additional details
     * @param detectorType detector technology or type
     */
    public RadiationDetector(String assetId, String name, String location,
                             EquipmentCondition condition, String assignedUser,
                             LocalDate calibrationDate, LocalDate nextMaintenanceDate,
                             String description, String detectorType) {
        super(assetId, name, location, condition, assignedUser,
                calibrationDate, nextMaintenanceDate, description);
        this.detectorType = detectorType == null ? "" : detectorType.trim();
    }

    /**
     * Returns the detector technology or type.
     *
     * @return detector type
     */
    public String getDetectorType() {
        return detectorType;
    }
    

    /**
     * Updates the detector technology or type.
     *
     * @param detectorType detector type
     */
    public void setDetectorType(String detectorType) {
        this.detectorType = detectorType == null ? "" : detectorType.trim();
    }

    /**
     * Identifies this record as a radiation detector.
     *
     * @return equipment category
     */
    @Override
    public String getCategory() {
        return "Radiation Detector";
    }
}
