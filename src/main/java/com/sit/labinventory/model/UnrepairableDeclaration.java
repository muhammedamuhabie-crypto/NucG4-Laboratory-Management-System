package com.sit.labinventory.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Stores the declaration of equipment that cannot be repaired.
 */
public class UnrepairableDeclaration implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String declarationId;
    private final String assetId;
    private final String equipmentName;
    private final LocalDate declarationDate;
    private final String reason;
    private final String declaredBy;

    public UnrepairableDeclaration(String declarationId, String assetId,
                                   String equipmentName, LocalDate declarationDate,
                                   String reason, String declaredBy) {
        this.declarationId = declarationId;
        this.assetId = assetId;
        this.equipmentName = equipmentName;
        this.declarationDate = declarationDate;
        this.reason = reason;
        this.declaredBy = declaredBy;
    }

    public String getDeclarationId() {
        return declarationId;
    }

    public String getAssetId() {
        return assetId;
    }

    public String getEquipmentName() {
        return equipmentName;
    }

    public LocalDate getDeclarationDate() {
        return declarationDate;
    }

    public String getReason() {
        return reason;
    }

    public String getDeclaredBy() {
        return declaredBy;
    }
}
