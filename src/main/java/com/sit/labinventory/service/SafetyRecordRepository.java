package com.sit.labinventory.service;

import com.sit.labinventory.model.EmergencyReport;
import com.sit.labinventory.model.UnrepairableDeclaration;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Saves and loads emergency and unrepairable equipment records.
 */
public class SafetyRecordRepository {

    private final Path dataFile;

    public SafetyRecordRepository(Path dataFile) {
        this.dataFile = dataFile;
    }

    public void save(List<EmergencyReport> emergencyReports,
                     List<UnrepairableDeclaration> declarations) throws IOException {
        Path absolutePath = dataFile.toAbsolutePath();
        Files.createDirectories(absolutePath.getParent());

        Path temporaryFile = Files.createTempFile(
                absolutePath.getParent(), "safety-records-", ".tmp"
        );

        boolean saved = false;

        try {
            try (ObjectOutputStream output = new ObjectOutputStream(
                    Files.newOutputStream(temporaryFile))) {
                output.writeObject(new ArrayList<>(emergencyReports));
                output.writeObject(new ArrayList<>(declarations));
            }

            try {
                Files.move(
                        temporaryFile,
                        absolutePath,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING,
                        java.nio.file.StandardCopyOption.ATOMIC_MOVE
                );
            } catch (java.nio.file.AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporaryFile,
                        absolutePath,
                        java.nio.file.StandardCopyOption.REPLACE_EXISTING
                );
            }

            saved = true;
        } finally {
            if (!saved) {
                Files.deleteIfExists(temporaryFile);
            }
        }
    }

    @SuppressWarnings("unchecked")
    public StoredSafetyRecords load() throws IOException, ClassNotFoundException {
        if (Files.notExists(dataFile)) {
            return new StoredSafetyRecords(
                    new ArrayList<>(), new ArrayList<>()
            );
        }

        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(dataFile))) {
            List<EmergencyReport> emergencies =
                    (List<EmergencyReport>) input.readObject();

            List<UnrepairableDeclaration> declarations =
                    (List<UnrepairableDeclaration>) input.readObject();

            return new StoredSafetyRecords(emergencies, declarations);
        }
    }

    public record StoredSafetyRecords(
            List<EmergencyReport> emergencyReports,
            List<UnrepairableDeclaration> declarations) {
    }
}
