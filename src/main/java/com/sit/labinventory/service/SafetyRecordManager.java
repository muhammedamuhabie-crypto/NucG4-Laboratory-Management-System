package com.sit.labinventory.service;

import com.sit.labinventory.model.EmergencyReport;
import com.sit.labinventory.model.UnrepairableDeclaration;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Coordinates emergency and unrepairable equipment records.
 */
public class SafetyRecordManager {

    private final SafetyRecordRepository repository;
    private final List<EmergencyReport> emergencyReports;
    private final List<UnrepairableDeclaration> declarations;

    public SafetyRecordManager(SafetyRecordRepository repository) {
        this.repository = repository;
        this.emergencyReports = new ArrayList<>();
        this.declarations = new ArrayList<>();
    }

    public void loadData() {
        try {
            SafetyRecordRepository.StoredSafetyRecords records = repository.load();
            emergencyReports.clear();
            emergencyReports.addAll(records.emergencyReports());
            declarations.clear();
            declarations.addAll(records.declarations());
        } catch (IOException | ClassNotFoundException exception) {
            throw new IllegalStateException(
                    "Safety records could not be loaded: " + exception.getMessage(),
                    exception
            );
        }
    }

    public void addEmergencyReport(String incidentType, LocalDate date,
                                   String location, String severity,
                                   String description, String immediateActions,
                                   String reportedBy) {
        requireText(incidentType, "Incident type");
        requireText(location, "Location");
        requireText(severity, "Severity");
        requireText(description, "Description");
        requireText(reportedBy, "Reporter");

        emergencyReports.add(new EmergencyReport(
                createId("EMG"), incidentType, date, location, severity,
                description, immediateActions == null ? "" : immediateActions,
                reportedBy, "REPORTED"
        ));

        saveData();
    }

    public void updateEmergencyStatus(String reportId, String status) {
        for (EmergencyReport report : emergencyReports) {
            if (report.getReportId().equals(reportId)) {
                report.setStatus(status);
                saveData();
                return;
            }
        }
        throw new IllegalArgumentException("Emergency report not found.");
    }

    public void addDeclaration(String assetId, String equipmentName,
                               LocalDate date, String reason, String declaredBy) {
        requireText(assetId, "Asset ID");
        requireText(equipmentName, "Equipment name");
        requireText(reason, "Reason");
        requireText(declaredBy, "Responsible staff member");

        boolean alreadyDeclared = declarations.stream()
                .anyMatch(item -> item.getAssetId().equalsIgnoreCase(assetId));

        if (alreadyDeclared) {
            throw new IllegalStateException(
                    "A declaration already exists for this equipment."
            );
        }

        declarations.add(new UnrepairableDeclaration(
                createId("UNR"), assetId, equipmentName, date,
                reason, declaredBy
        ));

        saveData();
    }

    public List<EmergencyReport> getEmergencyReports() {
        return new ArrayList<>(emergencyReports);
    }

    public List<UnrepairableDeclaration> getDeclarations() {
        return new ArrayList<>(declarations);
    }

    private void saveData() {
        try {
            repository.save(emergencyReports, declarations);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "Safety records could not be saved: " + exception.getMessage(),
                    exception
            );
        }
    }

    private String createId(String prefix) {
        return prefix + "-" + UUID.randomUUID()
                .toString().substring(0, 8).toUpperCase();
    }

    private void requireText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " is required.");
        }
    }
}
