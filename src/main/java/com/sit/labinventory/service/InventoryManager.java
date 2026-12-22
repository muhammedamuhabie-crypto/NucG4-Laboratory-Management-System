package com.sit.labinventory.service;

import com.sit.labinventory.model.Equipment;
import com.sit.labinventory.model.FaultReport;
import com.sit.labinventory.model.MaintenanceRecord;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Coordinates equipment, maintenance, fault reporting, and data persistence.
 */
public class InventoryManager {

    private final InventoryRepository repository;
    private final List<Equipment> equipment;
    private final List<MaintenanceRecord> maintenanceRecords;
    private final List<FaultReport> faultReports;

    /**
     * Creates an inventory manager backed by the supplied repository.
     *
     * @param repository repository used to save and load records
     */
    public InventoryManager(InventoryRepository repository) {
        this.repository = repository;
        this.equipment = new ArrayList<>();
        this.maintenanceRecords = new ArrayList<>();
        this.faultReports = new ArrayList<>();
    }

    /**
     * Adds equipment when its asset identifier is not already in use.
     *
     * @param item equipment to add
     */
    public void addEquipment(Equipment item) {
        if (findEquipment(item.getAssetId()) != null) {
            throw new IllegalArgumentException("An equipment record with this asset ID already exists.");
        }
        equipment.add(item);
        saveData();
    }

    /**
     * Replaces the information for an existing equipment record.
     *
     * @param updatedItem equipment containing the updated information
     */
    public void updateEquipment(Equipment updatedItem) {
        for (int index = 0; index < equipment.size(); index++) {
            if (equipment.get(index).getAssetId().equalsIgnoreCase(updatedItem.getAssetId())) {
                equipment.set(index, updatedItem);
                saveData();
                return;
            }
        }
        throw new IllegalArgumentException("The equipment record could not be found.");
    }

    /**
     * Removes an equipment record by its asset identifier.
     *
     * @param assetId identifier of the equipment to remove
     */
    public void deleteEquipment(String assetId) {
        boolean removed = equipment.removeIf(
                item -> item.getAssetId().equalsIgnoreCase(assetId)
        );
        if (!removed) {
            throw new IllegalArgumentException("The equipment record could not be found.");
        }
        saveData();
    }

    /**
     * Finds equipment using its asset identifier.
     *
     * @param assetId identifier to search for
     * @return matching equipment, or null when no match exists
     */
    public Equipment findEquipment(String assetId) {
        return equipment.stream()
                .filter(item -> item.getAssetId().equalsIgnoreCase(assetId))
                .findFirst()
                .orElse(null);
    }

    /**
     * Searches equipment by asset ID, name, category, location, or assigned user.
     *
     * @param searchText text entered by the user
     * @return matching equipment records
     */
    public List<Equipment> searchEquipment(String searchText) {
        String query = searchText == null ? "" : searchText.trim().toLowerCase();

        return equipment.stream()
                .filter(item -> item.getAssetId().toLowerCase().contains(query)
                        || item.getName().toLowerCase().contains(query)
                        || item.getCategory().toLowerCase().contains(query)
                        || item.getLocation().toLowerCase().contains(query)
                        || item.getAssignedUser().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }

    /**
     * Returns a copy of all equipment records.
     *
     * @return equipment records
     */
    public List<Equipment> getEquipment() {
        return new ArrayList<>(equipment);
    }

    /**
     * Adds a maintenance record for an existing equipment item.
     *
     * @param assetId related equipment identifier
     * @param date maintenance date
     * @param performedBy responsible person
     * @param details work description
     * @param status maintenance status
     */
    
    public void addMaintenanceRecord(String assetId, LocalDate date,
                                     String performedBy, String details, String status) {
        requireEquipment(assetId);
        maintenanceRecords.add(new MaintenanceRecord(
                createId("MNT"), assetId, date, performedBy, details, status
        ));
        saveData();
    }

    /**
     * Replaces an existing maintenance record while preserving its identifier.
     *
     * @param recordId identifier of the record to update
     * @param assetId related equipment identifier
     * @param date updated maintenance date
     * @param performedBy updated responsible person
     * @param details updated work description
     * @param status updated maintenance status
     */
    public void updateMaintenanceRecord(String recordId, String assetId,
                                        LocalDate date, String performedBy,
                                        String details, String status) {
        requireEquipment(assetId);

        for (int index = 0; index < maintenanceRecords.size(); index++) {
            if (maintenanceRecords.get(index).getRecordId().equalsIgnoreCase(recordId)) {
                maintenanceRecords.set(index, new MaintenanceRecord(
                        recordId, assetId, date, performedBy, details, status
                ));
                saveData();
                return;
            }
        }

        throw new IllegalArgumentException("The maintenance record could not be found.");
    }

    /**
     * Removes a maintenance record using its identifier.
     *
     * @param recordId identifier of the record to remove
     */
    public void deleteMaintenanceRecord(String recordId) {
        boolean removed = maintenanceRecords.removeIf(
                record -> record.getRecordId().equalsIgnoreCase(recordId)
        );

        if (!removed) {
            throw new IllegalArgumentException("The maintenance record could not be found.");
        }

        saveData();
    }
    /**
     * Returns a copy of all maintenance records.
     *
     * @return maintenance records
     */
    public List<MaintenanceRecord> getMaintenanceRecords() {
        return new ArrayList<>(maintenanceRecords);
    }

    /**
     * Adds a fault report for an existing equipment item.
     *
     * @param assetId related equipment identifier
     * @param date date of the report
     * @param reportedBy person reporting the fault
     * @param description fault description
     */
    public void addFaultReport(String assetId, LocalDate date,
                               String reportedBy, String description) {
        requireEquipment(assetId);
        faultReports.add(new FaultReport(
                createId("FLT"), assetId, date, reportedBy, description, "Reported"
        ));
        saveData();
    }

    /**
     * Updates an existing fault report while preserving its identifier and report date.
     *
     * @param reportId identifier of the report to update
     * @param assetId updated equipment identifier
     * @param reportedBy updated reporting person
     * @param description updated fault description
     * @param repairStatus updated repair status
     */
    public void updateFaultReport(String reportId, String assetId,
                                  String reportedBy, String description,
                                  String repairStatus) {
        requireEquipment(assetId);

        for (int index = 0; index < faultReports.size(); index++) {
            FaultReport existing = faultReports.get(index);

            if (existing.getReportId().equalsIgnoreCase(reportId)) {
                faultReports.set(index, new FaultReport(
                        reportId,
                        assetId,
                        existing.getReportDate(),
                        reportedBy,
                        description,
                        repairStatus
                ));
                saveData();
                return;
            }
        }

        throw new IllegalArgumentException("The fault report could not be found.");
    }

    /**
     * Removes a fault report using its identifier.
     *
     * @param reportId identifier of the report to remove
     */
    public void deleteFaultReport(String reportId) {
        boolean removed = faultReports.removeIf(
                report -> report.getReportId().equalsIgnoreCase(reportId)
        );

        if (!removed) {
            throw new IllegalArgumentException("The fault report could not be found.");
        }

        saveData();
    }
    /**
     * Returns a copy of all fault reports.
     *
     * @return fault reports
     */
    public List<FaultReport> getFaultReports() {
        return new ArrayList<>(faultReports);
    }

    /**
     * Returns equipment whose next maintenance date is today or earlier.
     *
     * @return equipment requiring maintenance attention
     */
    public List<Equipment> getMaintenanceDueEquipment() {
        LocalDate today = LocalDate.now();
        return equipment.stream()
                .filter(item -> item.getNextMaintenanceDate() != null)
                .filter(item -> !item.getNextMaintenanceDate().isAfter(today))
                .collect(Collectors.toList());
    }

    /**
     * Saves the current application records.
     */
    public void saveData() {
        try {
            repository.save(equipment, maintenanceRecords, faultReports);
        } catch (IOException exception) {
            throw new IllegalStateException("The inventory data could not be saved.", exception);
        }
    }

    /**
     * Loads application records from the repository.
     */
    public void loadData() {
        try {
            InventoryRepository.StoredInventory stored = repository.load();
            equipment.clear();
            equipment.addAll(stored.equipment());
            maintenanceRecords.clear();
            maintenanceRecords.addAll(stored.maintenanceRecords());
            faultReports.clear();
            faultReports.addAll(stored.faultReports());
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException("The inventory data could not be loaded.", exception);
        }
    }

    /**
     * Confirms that an equipment identifier exists before creating a related record.
     *
     * @param assetId equipment identifier
     */
    private void requireEquipment(String assetId) {
        if (findEquipment(assetId) == null) {
            throw new IllegalArgumentException("Enter an asset ID that exists in the inventory.");
        }
    }

    /**
     * Creates a short identifier for a new record.
     *
     * @param prefix record type prefix
     * @return generated identifier
     */
    private String createId(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
