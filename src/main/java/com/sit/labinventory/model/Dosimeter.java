package com.sit.labinventory.model;

import java.time.LocalDate;

/**
 * Represents a personal or area dosimeter used to monitor radiation exposure while keeping material change 
 * inconsiderable through the system.
 */

public class Dosimeter extends Equipment {

    private static final long serialVersionUID = 1L;

    private String dosimeterType;

    /**
     * Creates a dosimeter record.
     *
     * @param assetId unique asset identifier
     * @param name dosimeter name
     * @param location storage or assigned location
     * @param condition current condition
     * @param assignedUser responsible person
     * @param calibrationDate latest calibration date
     * @param nextMaintenanceDate planned maintenance date
     * @param description additional details
     * @param dosimeterType dosimeter type
     */
    public Dosimeter(String assetId, String name, String location,
                     EquipmentCondition condition, String assignedUser,
                     LocalDate calibrationDate, LocalDate nextMaintenanceDate,
                     String description, String dosimeterType) {
        super(assetId, name, location, condition, assignedUser,
                calibrationDate, nextMaintenanceDate, description);
        this.dosimeterType = dosimeterType == null ? "" : dosimeterType.trim();
    }

    /**
     * Returns the dosimeter type.
     *
     * @return dosimeter type
     */
    public String getDosimeterType() {
        return dosimeterType;
    }

    /**
     * Updates the dosimeter type.
     *
     * @param dosimeterType new dosimeter type
     */
    public void setDosimeterType(String dosimeterType) {
        this.dosimeterType = dosimeterType == null ? "" : dosimeterType.trim();
    }

    /**
     * Identifies this record as a dosimeter.
     *
     * @return equipment category
     */
    @Override
    public String getCategory() {
        return "Dosimeter";
    }
}
