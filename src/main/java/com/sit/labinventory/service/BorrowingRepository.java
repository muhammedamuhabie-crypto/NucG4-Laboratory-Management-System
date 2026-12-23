package com.sit.labinventory.service;

import com.sit.labinventory.model.BorrowingRecord;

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
 *   Handles persistent storage of equipment borrowing transactions.
 */
public class BorrowingRepository {

    private final Path dataFile;
    
    /**
     * Creates a repository using the specified storage file.
     *
     * @param dataFile path to the borrowing records the file
     */
    
    public BorrowingRepository(Path dataFile) {
        if (dataFile == null) {
            throw new IllegalArgumentException(
                    "Borrowing data file path is required."
            );
        }
        
        this.dataFile = dataFile;
    }

    /**
     *  Saves all borrowing records to persistent storage.
     *
     * @param records borrowing records to save
     * @throws IOException if the records cannot be saved
     */
    
    public void save(List<BorrowingRecord> records) throws IOException {
        if (records == null) {
            throw new IllegalArgumentException(
                    "Borrowing records cannot be null."
            );
        }

        Path parent = dataFile.toAbsolutePath().getParent();
        Files.createDirectories(parent);

        Path temporaryFile = dataFile.resolveSibling(
                dataFile.getFileName() + ".tmp"
        );

        try {
            try (ObjectOutputStream output = new ObjectOutputStream(
                    Files.newOutputStream(temporaryFile))) {
                output.writeObject(new ArrayList<>(records));
            }

            try {
                Files.move(
                        temporaryFile,
                        dataFile,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );
            } catch (AtomicMoveNotSupportedException exception) {
                Files.move(
                        temporaryFile,
                        dataFile,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    /**
     * Loads borrowing records from persistent storage.
     *
     * @return stored borrowing records, or an empty list if no file exists
     * @throws IOException if the file cannot be read
     * @throws ClassNotFoundException if a stored class cannot be found
     */
    @SuppressWarnings("unchecked")
    public List<BorrowingRecord> load()
            throws IOException, ClassNotFoundException {

        if (!Files.exists(dataFile)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(dataFile))) {

            Object storedData = input.readObject();

            if (!(storedData instanceof List<?>)) {
                throw new IOException(
                        "Borrowing data file contains an invalid record list."
                );
            }

            List<?> storedRecords = (List<?>) storedData;

            for (Object record : storedRecords) {
                if (!(record instanceof BorrowingRecord)) {
                    throw new IOException(
                            "Borrowing data file contains an invalid record."
                    );
                }
            }

            return new ArrayList<>(
                    (List<BorrowingRecord>) storedRecords
            );
        }
    }
}


