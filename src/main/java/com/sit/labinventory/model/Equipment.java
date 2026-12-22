package com.sit.labinventory.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents common information shared by laboratory equipment to handle repitition.
 */
public abstract class Equipment implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String assetId;
    private String name;
    private String location;
    private EquipmentCondition condition;
    private String assignedUser;
    private LocalDate calibrationDate;
    private LocalDate nextMaintenanceDate;
    private String description;

    /**
     * Creates an equipment record with its main identifying information.
     *
     * @param assetId unique asset identifier
     * @param name equipment name
     * @param location laboratory or storage location
     * @param condition current equipment condition
     * @param assignedUser person responsible for the equipment
     * @param calibrationDate most recent calibration date
     * @param nextMaintenanceDate planned maintenance date
     * @param description additional equipment details
     */
    
    protected Equipment(String assetId, String name, String location,
                        EquipmentCondition condition, String assignedUser,
                        LocalDate calibrationDate, LocalDate nextMaintenanceDate,
                        String description) {
        this.assetId = requireText(assetId, "Asset ID");
        this.name = requireText(name, "Equipment name");
        this.location = requireText(location, "Location");
        this.condition = Objects.requireNonNull(condition, "Condition is required.");
        this.assignedUser = assignedUser == null ? "" : assignedUser.trim();
        this.calibrationDate = calibrationDate;
        this.nextMaintenanceDate = nextMaintenanceDate;
        this.description = description == null ? "" : description.trim();
    }

    /**
     * Returns the unique asset identifier.
     *
     * @return asset identifier
     */
    public String getAssetId() {
        return assetId;
    }

    
    /**
     * Returns the equipment name.
     *
     * @return equipment name
     */
    public String getName() {
        return name;
    }

    /**
     * Updates the equipment name.
     *
     * @param name new equipment name
     */
    public void setName(String name) {
        this.name = requireText(name, "Equipment name");
    }

    /**
     * Returns the equipment location.
     *
     * @return equipment location
     */
    public String getLocation() {
        return location;
    }

    /**
     * Updates the equipment location.
     *
     * @param location new location
     */
    public void setLocation(String location) {
        this.location = requireText(location, "Location");
    }

    /**
     * Returns the current condition.
     *
     * @return equipment condition
     */
    public EquipmentCondition getCondition() {
        return condition;
    }

    /**
     * Updates the equipment condition.
     *
     * @param condition new condition
     */
    public void setCondition(EquipmentCondition condition) {
        this.condition = Objects.requireNonNull(condition, "Condition is required.");
    }

    /**
     * Returns the person assigned to the equipment.
     *
     * @return assigned user
     */
    public String getAssignedUser() {
        return assignedUser;
    }

    /**
     * Updates the assigned user.
     *
     * @param assignedUser responsible person's name
     */
    public void setAssignedUser(String assignedUser) {
        this.assignedUser = assignedUser == null ? "" : assignedUser.trim();
    }

    /**
     * Returns the most recent calibration date.
     *
     * @return calibration date, or null when it has not been recorded
     */
    public LocalDate getCalibrationDate() {
        return calibrationDate;
    }

    /**
     * Updates the most recent calibration date.
     *
     * @param calibrationDate date of the latest calibration
     */
    public void setCalibrationDate(LocalDate calibrationDate) {
        this.calibrationDate = calibrationDate;
    }

    /**
     * Returns the planned maintenance date.
     *
     * @return next maintenance date, or null when it has not been scheduled
     */
    public LocalDate getNextMaintenanceDate() {
        return nextMaintenanceDate;
    }

    /**
     * Updates the planned maintenance date.
     *
     * @param nextMaintenanceDate planned maintenance date
     */
    public void setNextMaintenanceDate(LocalDate nextMaintenanceDate) {
        this.nextMaintenanceDate = nextMaintenanceDate;
    }

    /**
     * Returns the additional equipment description.
     *
     * @return equipment description
     */
    public String getDescription() {
        return description;
    }

    /**
     * Updates the additional equipment description.
     *
     * @param description new description
     */
    public void setDescription(String description) {
        this.description = description == null ? "" : description.trim();
    }

    /**
     * Returns the equipment category supplied by a concrete subclass.
     *
     * @return category name
     */
    public abstract String getCategory();

    /**
     * Checks that a required text value is present.
     *
     * @param value value to validate
     * @param fieldName field name used in the validation message
     * @return trimmed value
     */
    private String requireText(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }
}
