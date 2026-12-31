package com.sit.labinventory.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Stores details of a laboratory emergency report.
 */
public class EmergencyReport implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String reportId;
    private final String incidentType;
    private final LocalDate reportDate;
    private final String location;
    private final String severity;
    private final String description;
    private final String immediateActions;
    private final String reportedBy;
    private String status;

    public EmergencyReport(String reportId, String incidentType,
                           LocalDate reportDate, String location,
                           String severity, String description,
                           String immediateActions, String reportedBy,
                           String status) {
        this.reportId = reportId;
        this.incidentType = incidentType;
        this.reportDate = reportDate;
        this.location = location;
        this.severity = severity;
        this.description = description;
        this.immediateActions = immediateActions;
        this.reportedBy = reportedBy;
        this.status = status;
    }

    public String getReportId() {
        return reportId;
    }

    public String getIncidentType() {
        return incidentType;
    }

    public LocalDate getReportDate() {
        return reportDate;
    }

    public String getLocation() {
        return location;
    }

    public String getSeverity() {
        return severity;
    }

    public String getDescription() {
        return description;
    }

    public String getImmediateActions() {
        return immediateActions;
    }

    public String getReportedBy() {
        return reportedBy;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}
