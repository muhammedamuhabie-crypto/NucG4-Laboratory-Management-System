package com.sit.labinventory.model;

/**
 * Describes the current physical or operational condition of laboratory equipment.
 */
public enum EquipmentCondition {
    OPERATIONAL,
    NEEDS_INSPECTION,
    UNDER_REPAIR,
    OUT_OF_SERVICE,
    UNREPAIRABLE
}
