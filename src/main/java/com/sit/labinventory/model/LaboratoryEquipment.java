package com.sit.labinventory.model;

import java.time.LocalDate;

/**
 * Represents laboratory equipment that is not classified as a detector or/and dosimeter.
 */
public class LaboratoryEquipment extends Equipment {

    private static final long serialVersionUID = 1L;

    private String equipmentType;

    /**
     *
     * Creates a general laboratory equipment record.
     *
     * @param assetId unique asset identifier
     * @param name equipment name
     * @param location laboratory location
     * @param condition current condition
     * @param assignedUser responsible person
     * @param calibrationDate latest calibration date
     * @param nextMaintenanceDate planned maintenance date
     * @param description additional details
     * @param equipmentType equipment classification
     */
    public LaboratoryEquipment(String assetId, String name, String location,
                               EquipmentCondition condition, String assignedUser,
                               LocalDate calibrationDate, LocalDate nextMaintenanceDate,
                               String description, String equipmentType) {
        super(assetId, name, location, condition, assignedUser,
                calibrationDate, nextMaintenanceDate, description);
        this.equipmentType = equipmentType == null ? "" : equipmentType.trim();
    }

    /**
     * Returns the general equipment classification.
     *
     * @return equipment type
     */
    public String getEquipmentType() {
        return equipmentType;
    }

    /**
     * Updates the general equipment classification.
     *
     * @param equipmentType new equipment type
     */
    public void setEquipmentType(String equipmentType) {
        this.equipmentType = equipmentType == null ? "" : equipmentType.trim();
    }

    /**
     * Identifies this record as general laboratory equipment.
     *
     * @return equipment category
     */
    @Override
    public String getCategory() {
        return equipmentType.isBlank() ? "Laboratory Equipment" : equipmentType;
    }
}
