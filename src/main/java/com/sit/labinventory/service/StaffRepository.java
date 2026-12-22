package com.sit.labinventory.service;

import com.sit.labinventory.model.Staff;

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
 * Stores Director and Faculty accounts separately from laboratory inventory data.
 */

public class StaffRepository {

    private final Path dataFile;

    /**
     * Creates a staff repository using the supplied file path of the repository.
     *
     * @param dataFile location of the staff account file
     */
    public StaffRepository(Path dataFile) {
        this.dataFile = dataFile;
    }

    /**
     * Saves the supplied staff accounts by using temporary-file replacement.
     *
     * @param staffAccounts staff accounts to save
     * @throws IOException if the accounts cannot be saved
     */
    public void save(List<Staff> staffAccounts) throws IOException {
        Path absoluteDataFile = dataFile.toAbsolutePath();
        Path parent = absoluteDataFile.getParent();

        Files.createDirectories(parent);

        Path temporaryFile = Files.createTempFile(
                parent, "staff-", ".tmp"
        );

        boolean saved = false;

        try {
            try (ObjectOutputStream output = new ObjectOutputStream(
                    Files.newOutputStream(temporaryFile))) {
                output.writeObject(new ArrayList<>(staffAccounts));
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
     * Loads saved staff accounts.
     *
     * @return saved staff accounts, or an empty list when no file exists
     * @throws IOException if the account file cannot be read
     * @throws ClassNotFoundException if a stored class is unavailable
     */
    @SuppressWarnings("unchecked")
    public List<Staff> load() throws IOException, ClassNotFoundException {
        if (Files.notExists(dataFile)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(dataFile))) {
            return (List<Staff>) input.readObject();
        }
    }
}
