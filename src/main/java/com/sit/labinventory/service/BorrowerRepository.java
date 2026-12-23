package com.sit.labinventory.service;

import com.sit.labinventory.model.Borrower;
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
 * Stores the registered borrowers separately from staff and inventory data.
 *
 */

public class BorrowerRepository {

    private final Path dataFile;

    /**
     * Creates a borrower repository using the supplied file path of the borrower repository.
     *
     * @param dataFile location of the borrower data file.
     */
    public BorrowerRepository(Path dataFile) {
        this.dataFile = dataFile;
    }

    /**
     * saves borrower records using temporary-file replacement..
     *
     * @param borrowers borrower records to save.
     * @throws IOException if the records cannot be saved.
     */
    
    public void save(List<Borrower> borrowers) throws IOException {
        Path absoluteDataFile = dataFile.toAbsolutePath();
        Path parent = absoluteDataFile.getParent();

        Files.createDirectories(parent);

        Path temporaryFile = Files.createTempFile(
                parent, "borrowers-", ".tmp"
        );

        
        boolean saved = false;

        try {
            try (ObjectOutputStream output = new ObjectOutputStream(
                    Files.newOutputStream(temporaryFile))) {
                output.writeObject(new ArrayList<>(borrowers));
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
     * Loads saved borrower records.
     *
     * @return saved borrower records, or an empty list when no file exists.
     * @throws IOException if the data file cannot be read.
     * @throws ClassNotFoundException if a stored class is unavailable.
     */
    @SuppressWarnings("unchecked")
    public List<Borrower> load() throws IOException, ClassNotFoundException {
        if (Files.notExists(dataFile)) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(dataFile))) {
            return (List<Borrower>) input.readObject();
        }
    }
}


