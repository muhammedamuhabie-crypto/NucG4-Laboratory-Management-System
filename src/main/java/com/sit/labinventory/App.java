package com.sit.labinventory;

import com.sit.labinventory.model.Staff;
import com.sit.labinventory.service.InventoryManager;
import com.sit.labinventory.service.InventoryRepository;
import com.sit.labinventory.service.BorrowerManager;
import com.sit.labinventory.service.BorrowerRepository;
import com.sit.labinventory.service.BorrowingManager;
import com.sit.labinventory.service.BorrowingRepository;
import com.sit.labinventory.service.PasswordService;
import com.sit.labinventory.service.SafetyRecordManager;
import com.sit.labinventory.service.SafetyRecordRepository;
import com.sit.labinventory.service.StaffManager;
import com.sit.labinventory.service.StaffRepository;
import com.sit.labinventory.ui.AuthFrame;
import com.sit.labinventory.ui.MainFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.nio.file.Path;

/**
 * Starts the NucG4 Laboratory Management System.
 */
public class App {

    /**
     * Creates application services and opens the staff access screen.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            setApplicationLookAndFeel();

            InventoryRepository inventoryRepository =
                    new InventoryRepository(
                            Path.of("data", "inventory.dat")
                    );

            InventoryManager inventoryManager =
                    new InventoryManager(inventoryRepository);

            inventoryManager.loadData();

            StaffRepository staffRepository =
                    new StaffRepository(
                            Path.of("data", "staff.dat")
                    );

            PasswordService passwordService =
                    new PasswordService();

            StaffManager staffManager =
                    new StaffManager(
                            staffRepository,
                            passwordService
                    );

            BorrowerRepository borrowerRepository =
                    new BorrowerRepository(
                            Path.of("data", "borrowers.dat")
                    );

            BorrowerManager borrowerManager =
                    new BorrowerManager(borrowerRepository);

            borrowerManager.loadData();

            BorrowingRepository borrowingRepository =
                    new BorrowingRepository(
                            Path.of("data", "borrowings.dat")
                    );

            BorrowingManager borrowingManager =
                    new BorrowingManager(
                            borrowingRepository,
                            inventoryManager,
                            borrowerManager
                    );

            borrowingManager.loadData();

            SafetyRecordRepository safetyRecordRepository =
                    new SafetyRecordRepository(
                            Path.of("data", "safety-records.dat")
                    );

            SafetyRecordManager safetyRecordManager =
                    new SafetyRecordManager(safetyRecordRepository);

            safetyRecordManager.loadData();

            showLoginScreen(
                    staffManager,
                    inventoryManager,
                    borrowerManager,
                    borrowingManager,
                    safetyRecordManager
            );
        });
    }

    /**
     * Opens the login screen and connects authentication to the dashboard.
     *
     * @param staffManager service responsible for staff accounts
     * @param inventoryManager service responsible for equipment
     * @param borrowerManager service responsible for borrowers
     * @param borrowingManager service responsible for borrowing transactions
     * @param safetyRecordManager service responsible for safety records
     */
    private static void showLoginScreen(
            StaffManager staffManager,
            InventoryManager inventoryManager,
            BorrowerManager borrowerManager,
            BorrowingManager borrowingManager,
            SafetyRecordManager safetyRecordManager) {

        AuthFrame authFrame = new AuthFrame(
                staffManager,
                (Staff authenticatedStaff) -> {
                    MainFrame mainFrame = new MainFrame(
                            inventoryManager,
                            staffManager,
                            borrowerManager,
                            borrowingManager,
                            safetyRecordManager,
                            authenticatedStaff,
                            () -> showLoginScreen(
                                    staffManager,
                                    inventoryManager,
                                    borrowerManager,
                                    borrowingManager,
                                    safetyRecordManager
                            )
                    );

                    mainFrame.setVisible(true);
                }
        );

        authFrame.setVisible(true);
    }

    /**
     * Applies the operating system's default Swing appearance when available.
     */
    private static void setApplicationLookAndFeel() {
        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception exception) {
            System.err.println(
                    "The default appearance could not be loaded."
            );
        }
    }
}