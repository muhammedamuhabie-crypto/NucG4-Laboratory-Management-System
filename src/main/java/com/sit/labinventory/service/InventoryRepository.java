package com.sit.labinventory.service;

import com.sit.labinventory.model.Equipment;
import com.sit.labinventory.model.FaultReport;
import com.sit.labinventory.model.MaintenanceRecord;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;

/**
 * Reads and writes inventory information using a local serialized data file.
 */
public class InventoryRepository {

    private final Path dataFile;

    /**
     * Creates a repository that uses the supplied file path.
     *
     * @param dataFile location of the inventory data file
     */
    public InventoryRepository(Path dataFile) {
        this.dataFile = dataFile;
    }

    /**
     * Saves all equipment, maintenance, and fault records.
     *
     * @param equipment equipment records to save
     * @param maintenanceRecords maintenance records to save
     * @param faultReports fault reports to save
     *
     * @throws IOException if the data cannot be written
     */
    public void save(List<Equipment> equipment,
                     List<MaintenanceRecord> maintenanceRecords,
                     List<FaultReport> faultReports) throws IOException {

        Path absoluteDataFile = dataFile.toAbsolutePath();
        Path parent = absoluteDataFile.getParent();

        Files.createDirectories(parent);

        Path temporaryFile = Files.createTempFile(
                parent,
                "inventory-",
                ".tmp"
        );

        boolean saved = false;

        try {
            try (ObjectOutputStream output = new ObjectOutputStream(
                    Files.newOutputStream(temporaryFile))) {
                output.writeObject(new ArrayList<>(equipment));
                output.writeObject(new ArrayList<>(maintenanceRecords));
                output.writeObject(new ArrayList<>(faultReports));
            }

            try {
                Files.move(
                        temporaryFile,
                        absoluteDataFile,
                        StandardCopyOption.ATOMIC_MOVE,
                        StandardCopyOption.REPLACE_EXISTING
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporaryFile,
                        absoluteDataFile,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

            saved = true;

        } finally {
            if (!saved) {
                Files.deleteIfExists(temporaryFile);
            }
        }
    }

    /**
     * Loads saved records from disk.
     *
     * @return stored inventory data
     * @throws IOException if the file cannot be read
     * @throws ClassNotFoundException if a stored class is unavailable
     */
    @SuppressWarnings("unchecked")
    public StoredInventory load() throws IOException, ClassNotFoundException {
        if (Files.notExists(dataFile)) {
            return new StoredInventory(
                    new ArrayList<>(),
                    new ArrayList<>(),
                    new ArrayList<>()
            );
        }

        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(dataFile))) {
            List<Equipment> equipment = (List<Equipment>) input.readObject();
            List<MaintenanceRecord> maintenance =
                    (List<MaintenanceRecord>) input.readObject();
            List<FaultReport> faults = (List<FaultReport>) input.readObject();

            return new StoredInventory(equipment, maintenance, faults);
        }
    }

    /**
     * Holds the collections loaded from the inventory data file.
     *
     * @param equipment stored equipment records
     * @param maintenanceRecords stored maintenance records
     * @param faultReports stored fault reports
     */
    public record StoredInventory(
            List<Equipment> equipment,
            List<MaintenanceRecord> maintenanceRecords,
            List<FaultReport> faultReports) {
    }
}
