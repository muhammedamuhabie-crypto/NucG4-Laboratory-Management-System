package com.sit.labinventory.ui;

import com.sit.labinventory.model.Equipment;
import com.sit.labinventory.model.Borrower;
import com.sit.labinventory.model.BorrowingRecord;
import com.sit.labinventory.model.EquipmentCondition;
import com.sit.labinventory.model.FaultReport;
import com.sit.labinventory.model.MaintenanceRecord;
import com.sit.labinventory.model.Staff;
import com.sit.labinventory.model.StaffRole;
import com.sit.labinventory.service.StaffManager;
import com.sit.labinventory.service.InventoryManager;
import com.sit.labinventory.service.BorrowerManager;
import com.sit.labinventory.service.BorrowingManager;

import com.sit.labinventory.model.EmergencyReport;
import com.sit.labinventory.model.UnrepairableDeclaration;
import com.sit.labinventory.service.SafetyRecordManager;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Comparator;

/**
 * Main application window for managing laboratory inventory and maintenance records.
 */
public class MainFrame extends JFrame {

    private final InventoryManager manager;
    private final StaffManager staffManager;
    private final BorrowerManager borrowerManager;
    private final BorrowingManager borrowingManager;
    private final SafetyRecordManager safetyRecordManager;
    private final DefaultTableModel emergencyModel;
    private final JTable emergencyTable;
    private final DefaultTableModel unrepairableModel;
    private final JTable unrepairableTable;
    private final Staff authenticatedStaff;
    private final Runnable logoutHandler;
    private final DefaultTableModel equipmentModel;
    private final DefaultTableModel maintenanceModel;
    private final DefaultTableModel faultModel;
    private final JTable equipmentTable;
    private final JTable maintenanceTable;
    private final JTable faultTable;
    private final JTextField searchField;
    private final DefaultTableModel recentMaintenanceModel;
    private final JTable recentMaintenanceTable;
    private final DefaultTableModel facultyModel = createTableModel(
            "Staff ID", "Full Name", "Username", "Email", "Age", "Status"
    );
    private final JTable facultyTable = new JTable(facultyModel);
    private final DefaultTableModel borrowerModel = createTableModel(
            "Borrower ID", "Full Name", "Type", "Department / Class",
            "Phone", "Registration Date"
    );
    private final JTable borrowerTable = new JTable(borrowerModel);
    private final JTextField borrowerSearchField = new JTextField(22);

    private final DefaultTableModel borrowingModel = createTableModel(
            "Transaction ID", "Borrower ID", "Borrower Name", "Asset ID",
            "Equipment", "Borrowed Date", "Expected Return",
            "Actual Return", "Status", "Issued By", "Returned By"
    );
    private final JTable borrowingTable = new JTable(borrowingModel);

    private final JLabel totalEquipmentValue = new JLabel("0");
    private final JLabel availableEquipmentValue = new JLabel("0");
    private final JLabel maintenanceDueValue = new JLabel("0");
    private final JLabel maintenanceRecordsValue = new JLabel("0");
    private final JLabel totalFaultsValue = new JLabel("0");
    private final JLabel unresolvedFaultsValue = new JLabel("0");

    private final JLabel operationalCount = new JLabel("0 units");
    private final JLabel inspectionCount = new JLabel("0 units");
    private final JLabel repairCount = new JLabel("0 units");
    private final JLabel outOfServiceCount = new JLabel("0 units");

    private final JLabel reportedFaultCount = new JLabel("0 reports");
    private final JLabel repairingFaultCount = new JLabel("0 reports");
    private final JLabel resolvedFaultCount = new JLabel("0 reports");

    private final JProgressBar reportedFaultBar = new JProgressBar(0, 100);
    private final JProgressBar repairingFaultBar = new JProgressBar(0, 100);
    private final JProgressBar resolvedFaultBar = new JProgressBar(0, 100);

    private final JProgressBar operationalBar = new JProgressBar(0, 100);
    private final JProgressBar inspectionBar = new JProgressBar(0, 100);
    private final JProgressBar repairBar = new JProgressBar(0, 100);
    private final JProgressBar outOfServiceBar = new JProgressBar(0, 100);

    /**
     * Creates the main application window and its management tabs.
     *
     * @param manager application inventory manager
     */
    public MainFrame(InventoryManager manager, StaffManager staffManager,
                     BorrowerManager borrowerManager, BorrowingManager borrowingManager, SafetyRecordManager safetyRecordManager,
                     Staff authenticatedStaff, Runnable logoutHandler) {
        this.manager = manager;
        this.staffManager = staffManager;
        this.borrowerManager = borrowerManager;
        this.borrowingManager = borrowingManager;
        this.safetyRecordManager = safetyRecordManager;
        this.authenticatedStaff = authenticatedStaff;
        this.logoutHandler = logoutHandler;
        this.equipmentModel = createTableModel(
                "Asset ID", "Name", "Category", "Location", "Condition",
                "Assigned User", "Calibration", "Next Maintenance"
        );
        this.maintenanceModel = createTableModel(
                "Record ID", "Asset ID", "Date", "Performed By", "Details", "Status"
        );
        this.faultModel = createTableModel(
                "Report ID", "Asset ID", "Date", "Reported By", "Description", "Repair Status"
        );
        this.equipmentTable = new JTable(equipmentModel);
        this.maintenanceTable = new JTable(maintenanceModel);
        this.faultTable = new JTable(faultModel);
        this.searchField = new JTextField(22);
        this.recentMaintenanceModel = createTableModel(
                "Date", "Asset ID", "Performed By", "Details", "Status"
        );
        this.recentMaintenanceTable = new JTable(recentMaintenanceModel);
        this.emergencyModel = createTableModel(
                "Report ID", "Incident Type", "Date", "Location",
                "Severity", "Description", "Immediate Actions", "Reported By", "Status"
        );
        this.emergencyTable = new JTable(emergencyModel);
        this.unrepairableModel = createTableModel(
                "Declaration ID", "Asset ID", "Equipment", "Date", "Reason", "Declared By"
        );
        this.unrepairableTable = new JTable(unrepairableModel);

        buildWindow();
        refreshTables();
    }

    /**
     * Builds the window layout and its navigation tabs.
     */
    private void buildWindow() {
        setTitle("NucG4 | Nuclear Laboratory Management System");

        Font normalFont = new Font("SansSerif", Font.PLAIN, 15);
        Font buttonFont = new Font("SansSerif", Font.PLAIN, 14);
        Font tableHeaderFont = new Font("SansSerif", Font.BOLD, 14);

        UIManager.put("Label.font", normalFont);
        UIManager.put("Button.font", buttonFont);
        UIManager.put("TextField.font", normalFont);
        UIManager.put("ComboBox.font", normalFont);
        UIManager.put("Table.font", normalFont);
        UIManager.put("TableHeader.font", tableHeaderFont);
        UIManager.put("TabbedPane.font", new Font("SansSerif", Font.BOLD, 16));
        UIManager.put("OptionPane.messageFont", normalFont);
        UIManager.put("OptionPane.buttonFont", buttonFont);
        UIManager.put("Button.margin", new Insets(8, 14, 8, 14));

        java.net.URL iconUrl = getClass().getResource("/images/nucg4-icon.png");

        if (iconUrl != null) {
            setIconImage(new ImageIcon(iconUrl).getImage());
        }

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1050, 650));
        setSize(1180, 720);
        setLocationRelativeTo(null);

        Color deepTeal = new Color(2, 39, 47);
        Color vibrantOrange = new Color(241, 90, 36);
        Color paleSage = new Color(207, 223, 220);
        Color softAqua = new Color(138, 196, 199);
        Color mustardYellow = new Color(238, 190, 65);
        Color warmCream = new Color(234, 228, 210);

        Color headerColor = new Color(2, 39, 47);
        Color pageColor = warmCream;
        Color accentColor = vibrantOrange;

        UIManager.put("TabbedPane.background", paleSage);
        UIManager.put("TabbedPane.foreground", deepTeal);
        UIManager.put("TabbedPane.selected", paleSage);
        UIManager.put("TabbedPane.contentAreaColor", warmCream);
        UIManager.put("TabbedPane.focus", vibrantOrange);

        JPanel header = new JPanel(new BorderLayout(20, 0));
        header.setBorder(BorderFactory.createEmptyBorder(12, 22, 12, 22));
        header.setBackground(headerColor);

        JLabel title = new JLabel("NucG4 Laboratory Management");
        title.setForeground(Color.WHITE);
        title.setFont(new Font("SansSerif", Font.BOLD, 19));

        JLabel subtitle = new JLabel(
                "Nuclear Engineering Department  |  Shaggar Institute of Technology"
        );
        subtitle.setForeground(Color.WHITE);
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 12));

        JPanel heading = new JPanel(new GridLayout(2, 1, 0, 4));
        heading.setOpaque(false);
        heading.add(title);
        heading.add(subtitle);
        header.add(heading, BorderLayout.WEST);

        JPanel headerActions = new JPanel(
                new FlowLayout(FlowLayout.RIGHT, 16, 0)
        );
        headerActions.setOpaque(false);

        java.net.URL logoUrl = getClass().getResource("/images/nucg4-logo.png");

        if (logoUrl != null) {
            ImageIcon logoIcon = new ImageIcon(logoUrl);

            int logoWidth = 125;
            int logoHeight = Math.max(1, (int) (
                    (double) logoIcon.getIconHeight()
                    / logoIcon.getIconWidth() * logoWidth
            ));

            Image scaledLogo = logoIcon.getImage().getScaledInstance(
                    logoWidth, logoHeight, Image.SCALE_SMOOTH
            );

            JLabel logoLabel = new JLabel(new ImageIcon(scaledLogo));
            headerActions.add(logoLabel);
        }

        JButton logoutButton = new JButton("Log Out");
        styleButton(logoutButton, vibrantOrange, Color.WHITE);
        logoutButton.addActionListener(event -> {
            int choice = MessageService.showConfirmationDialog(
                    this,
                    "Are you sure you want to log out?",
                    "Confirm Log Out",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
            );

            if (choice == JOptionPane.YES_OPTION) {
                dispose();
                logoutHandler.run();
            }
        });

        headerActions.add(logoutButton);
        header.add(headerActions, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane(JTabbedPane.TOP);
        tabs.setTabLayoutPolicy(JTabbedPane.SCROLL_TAB_LAYOUT);

        tabs.setUI(new javax.swing.plaf.basic.BasicTabbedPaneUI() {

            @Override
            protected int calculateTabWidth(
                    int tabPlacement, int tabIndex, FontMetrics metrics) {
                return super.calculateTabWidth(
                        tabPlacement, tabIndex, metrics) + 18;
            }

            @Override
            protected void paintTabBorder(
                    Graphics g, int tabPlacement, int tabIndex,
                    int x, int y, int w, int h,
                    boolean isSelected) {

                Graphics2D graphics = (Graphics2D) g.create();
                graphics.setColor(isSelected
                        ? new Color(2, 39, 47)
                        : new Color(105, 126, 122));
                graphics.setStroke(new BasicStroke(
                        isSelected ? 2.5f : 2.0f
                ));
                graphics.drawRect(x + 7, y + 1, w - 15, h - 3);
                graphics.dispose();
            }
        });
        tabs.setFont(new Font("SansSerif", Font.BOLD, 20));
        tabs.setBackground(pageColor);
        tabs.setForeground(new Color(45, 52, 58));
        tabs.setBorder(BorderFactory.createEmptyBorder(4, 12, 0, 12));

        tabs.addTab("Dashboard", buildDashboardPanel());
        tabs.addTab("Equipment", buildEquipmentPanel());
        tabs.addTab("Maintenance", buildMaintenancePanel());
        tabs.addTab("Fault Reports", buildFaultPanel());
        tabs.addTab("Borrowers", buildBorrowersPanel());
        tabs.addTab("Emergency Reporting", buildEmergencyPanel());
        tabs.addTab("Unrepairable Equipment", buildUnrepairablePanel());

        if (authenticatedStaff.getRole() == StaffRole.DIRECTOR) {
            tabs.addTab("Faculty Management", buildFacultyManagementPanel());
        }

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(pageColor);
        mainPanel.add(tabs, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }

/**
 * Creates the Director-only faculty management panel.
 *
 * @return faculty management panel
 */
/**
 * Creates the Director-only faculty management panel.
 *
 * @return faculty management panel
 */
private JPanel buildFacultyManagementPanel() {
    Color deepTeal = new Color(2, 39, 47);
    Color warmCream = new Color(234, 228, 210);
    Color mutedColor = new Color(75, 88, 91);

    JPanel panel = new JPanel(new BorderLayout(18, 18));
    panel.setBackground(warmCream);
    panel.setBorder(BorderFactory.createEmptyBorder(24, 26, 24, 26));

    JLabel heading = new JLabel("Faculty Management");
    heading.setFont(new Font("SansSerif", Font.BOLD, 25));
    heading.setForeground(deepTeal);

    JLabel description = new JLabel(
            "Register faculty members and manage their laboratory accounts."
    );
    description.setFont(new Font("SansSerif", Font.PLAIN, 15));
    description.setForeground(mutedColor);

    JPanel introduction = new JPanel();
    introduction.setOpaque(false);
    introduction.setLayout(new BoxLayout(introduction, BoxLayout.Y_AXIS));
    introduction.add(heading);
    introduction.add(Box.createVerticalStrut(8));
    introduction.add(description);

    JPanel formCard = new JPanel(new BorderLayout(12, 16));
    formCard.setBackground(Color.WHITE);
    formCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(215, 218, 211)),
            BorderFactory.createEmptyBorder(22, 24, 22, 24)
    ));

    JLabel formHeading = new JLabel("Register a Faculty Member");
    formHeading.setFont(new Font("SansSerif", Font.BOLD, 19));
    formHeading.setForeground(deepTeal);

    JPanel fields = new JPanel(new GridLayout(0, 2, 18, 14));
    fields.setOpaque(false);

    JTextField facultyNameField = new JTextField();
    JTextField facultyDateOfBirthField = new JTextField();
    JTextField facultyAgeField = new JTextField();
    JTextField facultyEmailField = new JTextField();
    JTextField facultyUsernameField = new JTextField();
    JPasswordField facultyPasswordField = new JPasswordField();
    JPasswordField facultyConfirmPasswordField = new JPasswordField();

    setFacultyPlaceholder(facultyNameField, "Enter full name");
    setFacultyPlaceholder(facultyDateOfBirthField, "YYYY-MM-DD");
    setFacultyPlaceholder(facultyEmailField, "name@institution.edu");
    setFacultyPlaceholder(facultyUsernameField, "Create a username");

    facultyPasswordField.setToolTipText(
            "Use at least 10 characters."
    );
    facultyConfirmPasswordField.setToolTipText(
            "Enter the same password again."
    );

    facultyAgeField.setEditable(false);
    facultyAgeField.setBackground(new Color(244, 246, 243));

    fields.add(createFacultyField("Full Name", facultyNameField));
    fields.add(createFacultyField("Date of Birth (YYYY-MM-DD)",
            facultyDateOfBirthField));
    fields.add(createFacultyField("Age", facultyAgeField));
    fields.add(createFacultyField("Email Address", facultyEmailField));
    fields.add(createFacultyField("Username", facultyUsernameField));
    fields.add(createFacultyField("Password", facultyPasswordField));
    fields.add(createFacultyField("Confirm Password",
            facultyConfirmPasswordField));

    JButton registerButton = new JButton("Register Faculty");
    styleButton(registerButton, new Color(241, 90, 36), deepTeal);

    JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
    actions.setOpaque(false);
    actions.add(registerButton);
    Runnable updateFacultyAge = () -> {
        String dateText = getFacultyFieldValue(facultyDateOfBirthField);

        try {
            LocalDate birthDate = LocalDate.parse(dateText);

            if (birthDate.isAfter(LocalDate.now())) {
                facultyAgeField.setText("");
                return;
            }

            int age = java.time.Period.between(
                    birthDate,
                    LocalDate.now()
            ).getYears();

            facultyAgeField.setText(String.valueOf(age));

        } catch (DateTimeParseException exception) {
            facultyAgeField.setText("");
        }
    };

    facultyDateOfBirthField.getDocument().addDocumentListener(
            new javax.swing.event.DocumentListener() {
                @Override
                public void insertUpdate(
                        javax.swing.event.DocumentEvent event) {
                    updateFacultyAge.run();
                }

                @Override
                public void removeUpdate(
                        javax.swing.event.DocumentEvent event) {
                    updateFacultyAge.run();
                }

                @Override
                public void changedUpdate(
                        javax.swing.event.DocumentEvent event) {
                    updateFacultyAge.run();
                }
            }
    );

    facultyDateOfBirthField.addFocusListener(
            new java.awt.event.FocusAdapter() {
                @Override
                public void focusLost(java.awt.event.FocusEvent event) {
                    updateFacultyAge.run();
                }
            }
    );
    registerButton.addActionListener(event -> {
        if (authenticatedStaff.getRole() != StaffRole.DIRECTOR) {
            showError("Only the Director can register faculty accounts.");
            return;
        }

        char[] password = facultyPasswordField.getPassword();
        char[] confirmation = facultyConfirmPasswordField.getPassword();

        try {
            if (getFacultyFieldValue(facultyNameField).isEmpty()
                    || getFacultyFieldValue(facultyDateOfBirthField).isEmpty()
                    || getFacultyFieldValue(facultyEmailField).isEmpty()
                    || getFacultyFieldValue(facultyUsernameField).isEmpty()
                    || password.length == 0
                    || confirmation.length == 0) {
                showError("Please complete all required fields.");
                return;
            }

            if (!java.util.Arrays.equals(password, confirmation)) {
                showError("The passwords do not match.");
                return;
            }

            LocalDate dateOfBirth = LocalDate.parse(
                    getFacultyFieldValue(facultyDateOfBirthField)
            );

            Staff faculty = staffManager.registerFaculty(
                    authenticatedStaff.getStaffId(),
                    getFacultyFieldValue(facultyNameField),
                    dateOfBirth,
                    getFacultyFieldValue(facultyEmailField),
                    getFacultyFieldValue(facultyUsernameField),
                    password,
                    ""
            );

            refreshFacultyTable();

            MessageService.showSuccess(
                    this,
                    "Faculty account created successfully.\n\n"
                    + "Name: " + faculty.getFullName()
                    + "\nUsername: " + faculty.getUsername()
                    + "\nStaff ID: " + faculty.getStaffId(),
                    "Faculty Account Created"
            );

            facultyNameField.setText("");
            facultyDateOfBirthField.setText("");
            facultyAgeField.setText("");
            facultyEmailField.setText("");
            facultyUsernameField.setText("");
            facultyPasswordField.setText("");
            facultyConfirmPasswordField.setText("");

        } catch (DateTimeParseException exception) {
            showError("Enter the date of birth in YYYY-MM-DD format.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showError(exception.getMessage());
        } finally {
            java.util.Arrays.fill(password, '\0');
            java.util.Arrays.fill(confirmation, '\0');
            facultyPasswordField.setText("");
            facultyConfirmPasswordField.setText("");
        }
    });

    JPanel formContent = new JPanel(new BorderLayout(0, 18));
    formContent.setOpaque(false);
    formContent.add(formHeading, BorderLayout.NORTH);
    formContent.add(fields, BorderLayout.CENTER);
    formContent.add(actions, BorderLayout.SOUTH);

    formCard.add(formContent, BorderLayout.NORTH);

    JPanel directoryCard = new JPanel(new BorderLayout(12, 14));
    directoryCard.setBackground(Color.WHITE);
    directoryCard.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(215, 218, 211)),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
    ));

    JLabel directoryHeading = new JLabel("Registered Faculty");
    directoryHeading.setFont(new Font("SansSerif", Font.BOLD, 19));
    directoryHeading.setForeground(deepTeal);

    JButton refreshButton = new JButton("Refresh");
    styleButton(refreshButton, new Color(207, 223, 220), deepTeal);

    JPanel directoryHeader = new JPanel(new BorderLayout());
    directoryHeader.setOpaque(false);
    directoryHeader.add(directoryHeading, BorderLayout.WEST);
    directoryHeader.add(refreshButton, BorderLayout.EAST);

    configureTable(facultyTable);
    facultyTable.setFillsViewportHeight(true);
    facultyTable.setPreferredScrollableViewportSize(
            new Dimension(800, 190)
    );

    JScrollPane facultyScrollPane = new JScrollPane(facultyTable);
    facultyScrollPane.setBorder(
            BorderFactory.createLineBorder(new Color(225, 228, 222))
    );

    directoryCard.add(directoryHeader, BorderLayout.NORTH);
    directoryCard.add(facultyScrollPane, BorderLayout.CENTER);

    refreshButton.addActionListener(event -> refreshFacultyTable());

    JPanel body = new JPanel();
    body.setOpaque(false);
    body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
    body.add(formCard);
    body.add(Box.createVerticalStrut(20));
    body.add(directoryCard);

    JScrollPane bodyScrollPane = new JScrollPane(body);
    bodyScrollPane.setBorder(null);
    bodyScrollPane.getVerticalScrollBar().setUnitIncrement(16);
    bodyScrollPane.getViewport().setBackground(warmCream);

    panel.add(introduction, BorderLayout.NORTH);
    panel.add(bodyScrollPane, BorderLayout.CENTER);

    refreshFacultyTable();

    return panel;
}

/**
 * Creates a labeled faculty registration field.
 *
 * @param labelText field label
 * @param field input component
 * @return labeled field panel
 */
private void setFacultyPlaceholder(JTextField field, String placeholder) {
    field.setText(placeholder);
    field.setForeground(new Color(130, 140, 142));
    field.putClientProperty("placeholderActive", Boolean.TRUE);

    field.addFocusListener(new java.awt.event.FocusAdapter() {
        @Override
        public void focusGained(java.awt.event.FocusEvent event) {
            if (Boolean.TRUE.equals(
                    field.getClientProperty("placeholderActive"))) {
                field.setText("");
                field.setForeground(new Color(39, 49, 54));
                field.putClientProperty("placeholderActive", Boolean.FALSE);
            }
        }

        @Override
        public void focusLost(java.awt.event.FocusEvent event) {
            if (field.getText().trim().isEmpty()) {
                field.setText(placeholder);
                field.setForeground(new Color(130, 140, 142));
                field.putClientProperty("placeholderActive", Boolean.TRUE);
            }
        }
    });
}

/**
 * Returns the entered faculty field value without its placeholder.
 *
 * @param field faculty input field
 * @return entered value
 */
private String getFacultyFieldValue(JTextField field) {
    if (Boolean.TRUE.equals(field.getClientProperty("placeholderActive"))) {
        return "";
    }

    return field.getText().trim();
}

/**
 * Refreshes the Director's faculty directory.
 */
private void refreshFacultyTable() {
    facultyModel.setRowCount(0);

    List<Staff> facultyMembers = staffManager.getFacultyMembers(
            authenticatedStaff.getStaffId()
    );

    for (Staff faculty : facultyMembers) {
        facultyModel.addRow(new Object[]{
                faculty.getStaffId(),
                faculty.getFullName(),
                faculty.getUsername(),
                faculty.getEmail(),
                faculty.getAge(),
                faculty.isActive() ? "Active" : "Inactive"
        });
    }
}

/**
 * Creates a labeled faculty registration field.
 *
 * @param labelText field label
 * @param field input component
 * @return labeled field panel
 */
private JPanel createFacultyField(String labelText, JComponent field) {
    JPanel container = new JPanel(new BorderLayout(0, 6));
    container.setOpaque(false);

    JLabel label = new JLabel(labelText);
    label.setFont(new Font("SansSerif", Font.BOLD, 13));
    label.setForeground(new Color(45, 52, 58));

    field.setFont(new Font("SansSerif", Font.PLAIN, 15));
    field.setPreferredSize(new Dimension(100, 38));

    container.add(label, BorderLayout.NORTH);
    container.add(field, BorderLayout.CENTER);

    return container;
}
    /**
     * Creates the equipment tab with search and record management controls.
     *
     * @return equipment panel
     */
    private JPanel buildEmergencyPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JLabel notice = new JLabel(
                "For immediate danger, contact emergency responders. This form records incidents only."
        );

        JButton addButton = new JButton("Record Emergency");
        styleButton(addButton, new Color(241, 90, 36), Color.WHITE);
        addButton.addActionListener(event -> addEmergencyReport());

        JButton statusButton = new JButton("Update Status");
        styleButton(statusButton, new Color(2, 39, 47), Color.WHITE);
        statusButton.addActionListener(event -> updateEmergencyStatus());

        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton, new Color(138, 196, 199), new Color(2, 39, 47));
        refreshButton.addActionListener(event -> refreshTables());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(addButton);
        toolbar.add(statusButton);
        toolbar.add(refreshButton);

        JPanel top = new JPanel(new BorderLayout());
        top.add(notice, BorderLayout.NORTH);
        top.add(toolbar, BorderLayout.SOUTH);

        configureTable(emergencyTable);
        panel.add(top, BorderLayout.NORTH);
        panel.add(new JScrollPane(emergencyTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildUnrepairablePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JButton declareButton = new JButton("Declare Equipment Unrepairable");
        styleButton(declareButton, new Color(241, 90, 36), Color.WHITE);
        declareButton.addActionListener(event -> declareUnrepairableEquipment());

        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton, new Color(138, 196, 199), new Color(2, 39, 47));
        refreshButton.addActionListener(event -> refreshTables());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(declareButton);
        toolbar.add(refreshButton);

        configureTable(unrepairableTable);
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(unrepairableTable), BorderLayout.CENTER);
        return panel;
    }

    private void addEmergencyReport() {
        JComboBox<String> incidentType = new JComboBox<>(new String[]{
                "EXPLOSION", "FIRE", "CHEMICAL SPILL",
                "RADIATION INCIDENT", "INJURY", "OTHER"
        });

        JComboBox<String> severity = new JComboBox<>(new String[]{
                "LOW", "MODERATE", "HIGH", "CRITICAL"
        });

        JTextField dateField = new JTextField(LocalDate.now().toString(), 15);
        JTextField locationField = new JTextField(20);
        JTextArea descriptionArea = new JTextArea(4, 25);
        JTextArea actionsArea = new JTextArea(3, 25);

        descriptionArea.setLineWrap(true);
        descriptionArea.setWrapStyleWord(true);
        actionsArea.setLineWrap(true);
        actionsArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Incident Type"));
        form.add(incidentType);
        form.add(new JLabel("Date (YYYY-MM-DD)"));
        form.add(dateField);
        form.add(new JLabel("Location"));
        form.add(locationField);
        form.add(new JLabel("Severity"));
        form.add(severity);
        form.add(new JLabel("Incident Description"));
        form.add(new JScrollPane(descriptionArea));
        form.add(new JLabel("Immediate Actions Taken"));
        form.add(new JScrollPane(actionsArea));

        int result = JOptionPane.showConfirmDialog(
                this, form, "Record Laboratory Emergency",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            LocalDate reportDate = LocalDate.parse(dateField.getText().trim());

            safetyRecordManager.addEmergencyReport(
                    incidentType.getSelectedItem().toString(),
                    reportDate,
                    locationField.getText().trim(),
                    severity.getSelectedItem().toString(),
                    descriptionArea.getText().trim(),
                    actionsArea.getText().trim(),
                    authenticatedStaff.getFullName()
            );

            refreshTables();
            showInformation("Emergency report saved successfully.");
        } catch (java.time.format.DateTimeParseException exception) {
            showError("Enter a valid date in YYYY-MM-DD format.");
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void updateEmergencyStatus() {
        int selectedRow = emergencyTable.getSelectedRow();

        if (selectedRow < 0) {
            showError("Select an emergency report first.");
            return;
        }

        int modelRow = emergencyTable.convertRowIndexToModel(selectedRow);
        String reportId = emergencyModel.getValueAt(modelRow, 0).toString();

        JComboBox<String> statusBox = new JComboBox<>(new String[]{
                "REPORTED", "UNDER CONTROL", "RESOLVED"
        });

        Object currentStatus = emergencyModel.getValueAt(modelRow, 8);
        statusBox.setSelectedItem(currentStatus.toString());

        int result = JOptionPane.showConfirmDialog(
                this, statusBox, "Update Emergency Status",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.QUESTION_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            safetyRecordManager.updateEmergencyStatus(
                    reportId, statusBox.getSelectedItem().toString()
            );
            refreshTables();
            showInformation("Emergency status updated successfully.");
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }

    private void declareUnrepairableEquipment() {
        List<Equipment> availableEquipment = manager.getEquipment().stream()
                .filter(item -> item.getCondition() != EquipmentCondition.UNREPAIRABLE)
                .toList();

        if (availableEquipment.isEmpty()) {
            showInformation("There is no equipment available for declaration.");
            return;
        }

        JComboBox<String> equipmentBox = new JComboBox<>();
        for (Equipment item : availableEquipment) {
            equipmentBox.addItem(item.getAssetId() + " - " + item.getName());
        }

        JTextField dateField = new JTextField(LocalDate.now().toString(), 15);
        JTextArea reasonArea = new JTextArea(4, 25);
        reasonArea.setLineWrap(true);
        reasonArea.setWrapStyleWord(true);

        JPanel form = new JPanel(new GridLayout(0, 2, 8, 8));
        form.add(new JLabel("Equipment"));
        form.add(equipmentBox);
        form.add(new JLabel("Declaration Date (YYYY-MM-DD)"));
        form.add(dateField);
        form.add(new JLabel("Reason"));
        form.add(new JScrollPane(reasonArea));

        int result = JOptionPane.showConfirmDialog(
                this, form, "Declare Unrepairable Equipment",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.WARNING_MESSAGE
        );

        if (result != JOptionPane.OK_OPTION) {
            return;
        }

        Equipment selectedEquipment =
                availableEquipment.get(equipmentBox.getSelectedIndex());

        EquipmentCondition previousCondition = selectedEquipment.getCondition();

        try {
            LocalDate declarationDate = LocalDate.parse(dateField.getText().trim());
            String reason = reasonArea.getText().trim();

            if (reason.isBlank()) {
                showError("Enter the reason for declaring this equipment unrepairable.");
                return;
            }

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "This will mark " + selectedEquipment.getName()
                            + " as UNREPAIRABLE in the inventory. Continue?",
                    "Confirm Declaration",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE
            );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            selectedEquipment.setCondition(EquipmentCondition.UNREPAIRABLE);
            manager.updateEquipment(selectedEquipment);

            try {
                safetyRecordManager.addDeclaration(
                        selectedEquipment.getAssetId(),
                        selectedEquipment.getName(),
                        declarationDate,
                        reason,
                        authenticatedStaff.getFullName()
                );
            } catch (RuntimeException exception) {
                selectedEquipment.setCondition(previousCondition);
                manager.updateEquipment(selectedEquipment);
                throw exception;
            }

            refreshTables();
            showInformation("Equipment declared unrepairable successfully.");
        } catch (java.time.format.DateTimeParseException exception) {
            showError("Enter a valid date in YYYY-MM-DD format.");
        } catch (RuntimeException exception) {
            showError(exception.getMessage());
        }
    }
    private JPanel buildEquipmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton addButton = new JButton("Add Equipment");
        styleButton(addButton, new Color(241, 90, 36), new Color(2, 39, 47));
        JButton editButton = new JButton("Edit Selected");
        styleButton(editButton, new Color(138, 196, 199), new Color(2, 39, 47));
        JButton deleteButton = new JButton("Delete Selected");
        styleButton(deleteButton, new Color(207, 223, 220), new Color(2, 39, 47));
        JButton refreshButton = new JButton("Refresh");
        styleButton(refreshButton, new Color(138, 196, 199), new Color(2, 39, 47));

        toolbar.add(new JLabel("Search"));
        toolbar.add(searchField);
        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);
        toolbar.add(refreshButton);

        addButton.addActionListener(event -> addEquipment());
        editButton.addActionListener(event -> editSelectedEquipment());
        deleteButton.addActionListener(event -> deleteSelectedEquipment());
        refreshButton.addActionListener(event -> refreshTables());
        searchField.addActionListener(event -> searchEquipment());

        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(equipmentTable), BorderLayout.CENTER);
        panel.add(createStatusBar(), BorderLayout.SOUTH);
        configureTable(equipmentTable);
        return panel;
    }

    /**
     * Creates the maintenance tab and its record-entry control.
     *
     * @return maintenance panel
     */
    private JPanel buildMaintenancePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JButton addButton = new JButton("Record Maintenance");
        styleButton(addButton, new Color(241, 90, 36), Color.WHITE);
        addButton.addActionListener(event -> addMaintenanceRecord());

        JButton editButton = new JButton("Edit Selected");
        styleButton(editButton, new Color(2, 39, 47), Color.WHITE);
        editButton.addActionListener(event -> editSelectedMaintenanceRecord());

        JButton deleteButton = new JButton("Delete Selected");
        styleButton(deleteButton, new Color(207, 223, 220), new Color(2, 39, 47));
        deleteButton.addActionListener(event -> deleteSelectedMaintenanceRecord());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(addButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);

        configureTable(maintenanceTable);
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(maintenanceTable), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Creates the fault reporting tab and its report-entry control.
     *
     * @return fault report panel
     */
    private JPanel buildFaultPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JButton reportButton = new JButton("Report Equipment Fault");
        styleButton(reportButton, new Color(241, 90, 36), Color.WHITE);
        reportButton.addActionListener(event -> addFaultReport());

        JButton editButton = new JButton("Edit Selected");
        styleButton(editButton, new Color(2, 39, 47), Color.WHITE);
        editButton.addActionListener(event -> editSelectedFaultReport());

        JButton deleteButton = new JButton("Delete Selected");
        styleButton(deleteButton, new Color(207, 223, 220), new Color(2, 39, 47));
        deleteButton.addActionListener(event -> deleteSelectedFaultReport());

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));
        toolbar.add(reportButton);
        toolbar.add(editButton);
        toolbar.add(deleteButton);

        configureTable(faultTable);
        panel.add(toolbar, BorderLayout.NORTH);
        panel.add(new JScrollPane(faultTable), BorderLayout.CENTER);
        return panel;
    }

    /**
     * Creates a small status bar showing inventory totals.
     *
     * @return status panel
     */
    /**
     * Creates the borrower directory and borrowing records sections.
     *
     * @return borrowers panel
     */
    private JPanel buildBorrowersPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(14, 16, 16, 16));

        JTabbedPane sections = new JTabbedPane();

        JPanel directoryPanel = new JPanel(new BorderLayout(10, 10));
        directoryPanel.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));

        JPanel directoryToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton registerButton = new JButton("Register Borrower");
        styleButton(registerButton, new Color(241, 90, 36), Color.WHITE);

        JButton searchButton = new JButton("Search");
        styleButton(searchButton, new Color(138, 196, 199), new Color(2, 39, 47));

        JButton refreshDirectoryButton = new JButton("Refresh");
        styleButton(refreshDirectoryButton, new Color(207, 223, 220), new Color(2, 39, 47));

        JButton editBorrowerButton = new JButton("Edit Borrower");
        styleButton(editBorrowerButton, new Color(207, 223, 220), new Color(2, 39, 47));

        borrowerSearchField.setFont(new Font("SansSerif", Font.PLAIN, 14));
        borrowerSearchField.setPreferredSize(new Dimension(230, 36));

        directoryToolbar.add(new JLabel("Borrower ID or Full Name:"));
        directoryToolbar.add(borrowerSearchField);
        directoryToolbar.add(searchButton);
        directoryToolbar.add(registerButton);
        directoryToolbar.add(editBorrowerButton);
        directoryToolbar.add(refreshDirectoryButton);

        configureTable(borrowerTable);

        directoryPanel.add(directoryToolbar, BorderLayout.NORTH);
        directoryPanel.add(new JScrollPane(borrowerTable), BorderLayout.CENTER);

        JPanel recordsPanel = new JPanel(new BorderLayout(10, 10));
        recordsPanel.setBorder(BorderFactory.createEmptyBorder(12, 8, 8, 8));

        JPanel recordsToolbar = new JPanel(new FlowLayout(FlowLayout.LEFT));

        JButton issueButton = new JButton("Issue Equipment");
        styleButton(issueButton, new Color(241, 90, 36), Color.WHITE);

        JButton returnButton = new JButton("Mark as Returned");
        styleButton(returnButton, new Color(138, 196, 199), new Color(2, 39, 47));

        JButton refreshRecordsButton = new JButton("Refresh");
        styleButton(refreshRecordsButton, new Color(207, 223, 220), new Color(2, 39, 47));

        recordsToolbar.add(issueButton);
        recordsToolbar.add(returnButton);
        recordsToolbar.add(refreshRecordsButton);

        configureTable(borrowingTable);

        int[] borrowingColumnWidths = {
                145, 115, 145, 100, 150, 120,
                135, 120, 90, 100, 110
        };

        borrowingTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        for (int i = 0; i < borrowingColumnWidths.length; i++) {
            javax.swing.table.TableColumn column =
                    borrowingTable.getColumnModel().getColumn(i);

            column.setPreferredWidth(borrowingColumnWidths[i]);
        }

        borrowingTable.getTableHeader().setDefaultRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {
                    @Override
                    public java.awt.Component getTableCellRendererComponent(
                            JTable table, Object value, boolean isSelected,
                            boolean hasFocus, int row, int column) {

                        JLabel label = (JLabel) super.getTableCellRendererComponent(
                                table, value, isSelected, hasFocus, row, column
                        );

                        String[] headings = {
                                "<html><center>Transaction<br>ID</center></html>",
                                "<html><center>Borrower<br>ID</center></html>",
                                "<html><center>Borrower<br>Name</center></html>",
                                "<html><center>Asset<br>ID</center></html>",
                                "Equipment",
                                "<html><center>Borrowed<br>Date</center></html>",
                                "<html><center>Expected<br>Return</center></html>",
                                "<html><center>Actual<br>Return</center></html>",
                                "Status",
                                "<html><center>Issued<br>By</center></html>",
                                "<html><center>Returned<br>By</center></html>"
                        };

                        label.setText(headings[column]);
                        label.setHorizontalAlignment(JLabel.CENTER);
                        label.setVerticalAlignment(JLabel.CENTER);
                        label.setOpaque(true);
                        label.setBackground(new Color(2, 39, 47));
                        label.setForeground(Color.WHITE);
                        label.setFont(new Font("SansSerif", Font.BOLD, 14));
                        label.setBorder(
                                BorderFactory.createEmptyBorder(4, 5, 4, 5)
                        );

                        return label;
                    }
                }
        );

        borrowingTable.getTableHeader().setPreferredSize(
                new Dimension(0, 64)
        );

        recordsPanel.add(recordsToolbar, BorderLayout.NORTH);
        recordsPanel.add(new JScrollPane(borrowingTable), BorderLayout.CENTER);

        registerButton.addActionListener(event -> registerBorrower());
        searchButton.addActionListener(event -> searchBorrowers());
        borrowerSearchField.addActionListener(event -> searchBorrowers());
        refreshDirectoryButton.addActionListener(event -> refreshTables());
        editBorrowerButton.addActionListener(event -> editSelectedBorrower());

        issueButton.addActionListener(event -> issueEquipment());
        returnButton.addActionListener(event -> markSelectedBorrowingReturned());
        refreshRecordsButton.addActionListener(event -> refreshTables());

        sections.addTab("Borrower Directory", directoryPanel);
        sections.addTab("Borrowing Records", recordsPanel);

        panel.add(sections, BorderLayout.CENTER);

        return panel;
    }
    private JPanel createStatusBar() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JLabel status = new JLabel("Records are saved locally in the project data folder.");
        status.setForeground(new Color(85, 95, 105));
        panel.add(status);
        return panel;
    }

    /**
     * Creates a non-editable table model with the supplied column headings.
     *
     * @param columns table column headings
     * @return table model
     */
    private DefaultTableModel createTableModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            /**
             * Keeps table cells read-only because changes are made through the forms.
             *
             * @param row row index
             * @param column column index
             * @return false because direct table editing is disabled
             */
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
    }

    /**
     * Applies consistent table presentation.
     *
     * @param table table to configure
     */

    /**
     * Applies the standard NucG4 appearance to an action button.
     *
     * @param button button to style
     * @param background button background color
     * @param foreground button text color
     */
    private void styleButton(JButton button, Color background, Color foreground) {
        button.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        button.setFont(new Font("SansSerif", Font.BOLD, 13));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(2, 39, 47), 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }
    private void configureTable(JTable table) {
        table.setFont(new Font("SansSerif", Font.PLAIN, 14));
        table.setRowHeight(36);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);

        table.setBackground(Color.WHITE);
        table.setForeground(new Color(2, 39, 47));
        table.setOpaque(true);
        table.setFillsViewportHeight(true);
        table.setShowGrid(true);
        table.setGridColor(new Color(207, 223, 220));
        table.setIntercellSpacing(new Dimension(8, 2));
        table.setSelectionBackground(new Color(138, 196, 199));
        table.setSelectionForeground(new Color(2, 39, 47));

        table.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 14)
        );
        table.getTableHeader().setBackground(new Color(2, 39, 47));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setDefaultRenderer(
                new javax.swing.table.DefaultTableCellRenderer() {
                    @Override
                    public java.awt.Component getTableCellRendererComponent(
                            JTable table, Object value, boolean isSelected,
                            boolean hasFocus, int row, int column) {
                        JLabel label = (JLabel) super.getTableCellRendererComponent(
                                table, value, isSelected, hasFocus, row, column
                        );
                        label.setOpaque(true);
                        label.setBackground(new Color(2, 39, 47));
                        label.setForeground(Color.WHITE);
                        label.setFont(new Font("SansSerif", Font.BOLD, 14));
                        label.setBorder(
                                BorderFactory.createEmptyBorder(0, 10, 0, 10)
                        );
                        return label;
                    }
                }
        );
        table.getTableHeader().setPreferredSize(new Dimension(0, 42));
        table.getTableHeader().setReorderingAllowed(false);
    }

    /**
     * Opens the equipment form and adds the resulting record.
     */
    private void addEquipment() {
        EquipmentDialog dialog = new EquipmentDialog(this, null);
        dialog.setVisible(true);

        if (dialog.getResult() != null) {
            try {
                manager.addEquipment(dialog.getResult());
                refreshTables();
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }

    /**
     * Opens the equipment form for the selected record.
     */
    private void editSelectedEquipment() {
        Equipment selected = getSelectedEquipment();
        if (selected == null) {
            MessageService.showWarning(this, "Select an equipment record first.", "Equipment Selection Required");
            return;
        }

        EquipmentDialog dialog = new EquipmentDialog(this, selected);
        dialog.setVisible(true);

        if (dialog.getResult() != null) {
            try {
                manager.updateEquipment(dialog.getResult());
                refreshTables();
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }

    /**
     * Deletes the selected equipment record after confirmation.
     */
    private void deleteSelectedEquipment() {
        Equipment selected = getSelectedEquipment();
        if (selected == null) {
            MessageService.showWarning(this, "Select an equipment record first.", "Equipment Selection Required");
            return;
        }

        int choice = MessageService.showConfirmationDialog(this,
                "Delete " + selected.getName() + " (" + selected.getAssetId() + ")?",
                "Confirm deletion", JOptionPane.YES_NO_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                manager.deleteEquipment(selected.getAssetId());
                refreshTables();
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }

    /**
     * Searches the inventory using the text in the search field.
     */
    private void searchEquipment() {
        equipmentModel.setRowCount(0);
        populateEquipmentRows(manager.searchEquipment(searchField.getText()));
    }

    /**
     * Opens a small form for recording a maintenance activity.
     */
    private void addMaintenanceRecord() {
        JTextField assetId = new JTextField();
        JTextField date = new JTextField(LocalDate.now().toString());
        JTextField performedBy = new JTextField();
        JTextField details = new JTextField();
        JComboBox<String> status = new JComboBox<>(
                new String[]{"Scheduled", "In Progress", "Completed"}
        );

        Object[] fields = {
                "Equipment asset ID", assetId,
                "Maintenance date (YYYY-MM-DD)", date,
                "Performed by", performedBy,
                "Work details", details,
                "Status", status
        };

        int choice = MessageService.showConfirmationDialog(this, fields,
                "Record Maintenance", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (choice == JOptionPane.OK_OPTION) {
            try {
                manager.addMaintenanceRecord(assetId.getText().trim(),
                        LocalDate.parse(date.getText().trim()),
                        performedBy.getText().trim(),
                        details.getText().trim(),
                        (String) status.getSelectedItem());
                refreshTables();
            } catch (DateTimeParseException exception) {
                showError("Enter a valid maintenance date in YYYY-MM-DD format.");
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }

    /**
     * Opens a small form for reporting an equipment fault.
     */
    /**
     * Opens a form for editing the selected maintenance record.
     */
    private void editSelectedMaintenanceRecord() {
        int selectedRow = maintenanceTable.getSelectedRow();

        if (selectedRow < 0) {
            showError("Select a maintenance record first.");
            return;
        }

        int modelRow = maintenanceTable.convertRowIndexToModel(selectedRow);
        String recordId = maintenanceModel.getValueAt(modelRow, 0).toString();

        com.sit.labinventory.model.MaintenanceRecord record =
                manager.getMaintenanceRecords().stream()
                        .filter(item -> item.getRecordId().equals(recordId))
                        .findFirst()
                        .orElse(null);

        if (record == null) {
            showError("The selected maintenance record could not be found.");
            return;
        }

        JTextField assetId = new JTextField(record.getAssetId());
        JTextField date = new JTextField(record.getMaintenanceDate().toString());
        JTextField performedBy = new JTextField(record.getPerformedBy());
        JTextField details = new JTextField(record.getDetails());
        JComboBox<String> status = new JComboBox<>(
                new String[]{"Scheduled", "In Progress", "Completed"}
        );
        status.setSelectedItem(record.getStatus());

        Object[] fields = {
                "Equipment asset ID", assetId,
                "Maintenance date (YYYY-MM-DD)", date,
                "Performed by", performedBy,
                "Work details", details,
                "Status", status
        };

        int choice = MessageService.showConfirmationDialog(this, fields,
                "Edit Maintenance Record", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (choice == JOptionPane.OK_OPTION) {
            try {
                manager.updateMaintenanceRecord(
                        recordId,
                        assetId.getText().trim(),
                        LocalDate.parse(date.getText().trim()),
                        performedBy.getText().trim(),
                        details.getText().trim(),
                        (String) status.getSelectedItem()
                );
                refreshTables();
            } catch (DateTimeParseException exception) {
                showError("Enter a valid maintenance date in YYYY-MM-DD format.");
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }

    /**
     * Deletes the selected maintenance record after confirmation.
     */
    private void deleteSelectedMaintenanceRecord() {
        int selectedRow = maintenanceTable.getSelectedRow();

        if (selectedRow < 0) {
            showError("Select a maintenance record first.");
            return;
        }

        int modelRow = maintenanceTable.convertRowIndexToModel(selectedRow);
        String recordId = maintenanceModel.getValueAt(modelRow, 0).toString();

        int choice = MessageService.showConfirmationDialog(
                this,
                "Are you sure you want to delete maintenance record " + recordId + "?",
                "Confirm Maintenance Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (choice == JOptionPane.YES_OPTION) {
            try {
                manager.deleteMaintenanceRecord(recordId);
                refreshTables();
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }
    /**
     * Opens a form for editing the selected fault report.
     */
    private void editSelectedFaultReport() {
        int selectedRow = faultTable.getSelectedRow();

        if (selectedRow < 0) {
            showError("Select a fault report first.");
            return;
        }

        int modelRow = faultTable.convertRowIndexToModel(selectedRow);
        String reportId = String.valueOf(faultModel.getValueAt(modelRow, 0));

        FaultReport report = manager.getFaultReports().stream()
                .filter(item -> item.getReportId().equalsIgnoreCase(reportId))
                .findFirst()
                .orElse(null);

        if (report == null) {
            showError("The selected fault report could not be found.");
            return;
        }

        JTextField assetId = new JTextField(report.getAssetId());
        JTextField reportedBy = new JTextField(report.getReportedBy());
        JTextField description = new JTextField(report.getDescription());

        JComboBox<String> status = new JComboBox<>(
                new String[]{"Reported", "Under Repair", "Resolved"}
        );
        status.setSelectedItem(report.getRepairStatus());

        Object[] fields = {
            "Equipment asset ID", assetId,
            "Reported by", reportedBy,
            "Fault description", description,
            "Repair status", status
        };

        int choice = MessageService.showConfirmationDialog(this, fields,
                "Edit Fault Report", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (choice == JOptionPane.OK_OPTION) {
            try {
                manager.updateFaultReport(
                        reportId,
                        assetId.getText().trim(),
                        reportedBy.getText().trim(),
                        description.getText().trim(),
                        (String) status.getSelectedItem()
                );
                refreshTables();
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }

    /**
     * Deletes the selected fault report after confirmation.
     */
    private void deleteSelectedFaultReport() {
        int selectedRow = faultTable.getSelectedRow();

        if (selectedRow < 0) {
            showError("Select a fault report first.");
            return;
        }

        int modelRow = faultTable.convertRowIndexToModel(selectedRow);
        String reportId = String.valueOf(faultModel.getValueAt(modelRow, 0));

        int choice = MessageService.showConfirmationDialog(this,
                "Are you sure you want to delete fault report " + reportId + "?",
                "Confirm Fault Report Deletion",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (choice == JOptionPane.YES_OPTION) {
            try {
                manager.deleteFaultReport(reportId);
                refreshTables();
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }
    private void addFaultReport() {
        JTextField assetId = new JTextField();
        JTextField reportedBy = new JTextField();
        JTextField description = new JTextField();

        Object[] fields = {
                "Equipment asset ID", assetId,
                "Reported by", reportedBy,
                "Fault description", description
        };

        int choice = MessageService.showConfirmationDialog(this, fields,
                "Report Equipment Fault", JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE);

        if (choice == JOptionPane.OK_OPTION) {
            try {
                manager.addFaultReport(assetId.getText().trim(), LocalDate.now(),
                        reportedBy.getText().trim(), description.getText().trim());
                refreshTables();
            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }

    /**
     * Finds the equipment record selected in the equipment table.
     *
     * @return selected equipment, or null when no row is selected
     */
    private Equipment getSelectedEquipment() {
        int selectedRow = equipmentTable.getSelectedRow();
        if (selectedRow < 0) {
            return null;
        }

        int modelRow = equipmentTable.convertRowIndexToModel(selectedRow);
        String assetId = String.valueOf(equipmentModel.getValueAt(modelRow, 0));
        return manager.findEquipment(assetId);
    }

    /**
     * Reloads all table contents from the inventory manager.
     */
    /**
     * Opens the form used to register a student or staff borrower.
     */
    /**
     * Opens a form for editing the selected borrower.
     */
    private void editSelectedBorrower() {
        int selectedRow = borrowerTable.getSelectedRow();

        if (selectedRow < 0) {
            showError("Select a borrower record first.");
            return;
        }

        int modelRow = borrowerTable.convertRowIndexToModel(selectedRow);
        String borrowerId = borrowerModel.getValueAt(modelRow, 0).toString();

        Borrower borrower = borrowerManager.findById(borrowerId);

        if (borrower == null) {
            showError("The selected borrower could not be found.");
            return;
        }

        JTextField fullName = new JTextField(borrower.getFullName());
        JComboBox<String> borrowerType = new JComboBox<>(
                new String[]{"Student", "Staff"}
        );
        borrowerType.setSelectedItem(borrower.getBorrowerType());

        JTextField department = new JTextField(borrower.getDepartment());
        JTextField email = new JTextField(borrower.getEmail());
        JTextField phone = new JTextField(borrower.getPhone());

        Object[] fields = {
                "Full Name", fullName,
                "Borrower Type", borrowerType,
                "Department / Class", department,
                "Email", email,
                "Phone", phone
        };

        int choice = MessageService.showConfirmationDialog(
                this,
                fields,
                "Edit Borrower",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice == JOptionPane.OK_OPTION) {
            try {
                borrowerManager.updateBorrower(
                        borrowerId,
                        fullName.getText(),
                        (String) borrowerType.getSelectedItem(),
                        department.getText(),
                        email.getText(),
                        phone.getText()
                );

                refreshBorrowerTable(borrowerManager.getAllBorrowers());
                MessageService.showSuccess(this, "Borrower details updated successfully.",
                        "Borrower Updated");

            } catch (IllegalArgumentException | IllegalStateException exception) {
                showError(exception.getMessage());
            }
        }
    }
    private void registerBorrower() {
        JTextField fullName = new JTextField(22);
        JComboBox<String> borrowerType = new JComboBox<>(
                new String[]{"Student", "Staff"}
        );
        JTextField department = new JTextField(22);
        JTextField email = new JTextField(22);
        JTextField phone = new JTextField(22);

        JPanel fields = new JPanel(new GridLayout(5, 2, 8, 8));
        fields.add(new JLabel("Full Name:"));
        fields.add(fullName);
        fields.add(new JLabel("Borrower Type:"));
        fields.add(borrowerType);
        fields.add(new JLabel("Department / Class:"));
        fields.add(department);
        fields.add(new JLabel("Email:"));
        fields.add(email);
        fields.add(new JLabel("Phone:"));
        fields.add(phone);

        int choice = MessageService.showConfirmationDialog(
                this,
                fields,
                "Register Borrower",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            Borrower borrower = borrowerManager.registerBorrower(
                    fullName.getText(),
                    (String) borrowerType.getSelectedItem(),
                    department.getText(),
                    email.getText(),
                    phone.getText()
            );

            refreshBorrowerTable(borrowerManager.getAllBorrowers());

            MessageService.showSuccess(
                    this,
                    "Borrower registered successfully.\nBorrower ID: "
                            + borrower.getBorrowerId(),
                    "Borrower Registered"
            );
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showError(exception.getMessage());
        }
    }

    /**
     * Searches borrowers by borrower ID or full name.
     */
    private void searchBorrowers() {
        List<Borrower> results = borrowerManager.searchBorrowers(
                borrowerSearchField.getText()
        );

        refreshBorrowerTable(results);
    }

    /**
     * Displays the supplied borrower records in the directory table.
     *
     * @param borrowers borrower records to display
     */
    private void refreshBorrowerTable(List<Borrower> borrowers) {
        borrowerModel.setRowCount(0);

        for (Borrower borrower : borrowers) {
            borrowerModel.addRow(new Object[]{
                    borrower.getBorrowerId(),
                    borrower.getFullName(),
                    borrower.getBorrowerType(),
                    borrower.getDepartment(),
                    borrower.getPhone(),
                    borrower.getRegistrationDate()
            });
        }
    }
    /**
     * Opens the equipment issue form for a registered borrower.
     */
    private void issueEquipment() {
        List<Borrower> borrowers = borrowerManager.getAllBorrowers();

        if (borrowers.isEmpty()) {
            showError("Register a borrower before issuing equipment.");
            return;
        }

        List<Equipment> availableEquipment = manager.getEquipment()
                .stream()
                .filter(equipment ->
                        equipment.getCondition() == EquipmentCondition.OPERATIONAL
                                && !borrowingManager.isCurrentlyBorrowed(
                                        equipment.getAssetId()
                                ))
                .toList();

        if (availableEquipment.isEmpty()) {
            showError("There is no operational equipment available for borrowing.");
            return;
        }

        JComboBox<String> borrowerSelection = new JComboBox<>();
        for (Borrower borrower : borrowers) {
            borrowerSelection.addItem(
                    borrower.getBorrowerId() + " | " + borrower.getFullName()
            );
        }

        JComboBox<String> equipmentSelection = new JComboBox<>();
        for (Equipment equipment : availableEquipment) {
            equipmentSelection.addItem(
                    equipment.getAssetId() + " | " + equipment.getName()
            );
        }

        JTextField borrowedDate = new JTextField(LocalDate.now().toString());
        JTextField expectedReturnDate = new JTextField(
                LocalDate.now().plusDays(7).toString()
        );

        JPanel fields = new JPanel(new GridLayout(4, 2, 8, 8));
        fields.add(new JLabel("Borrower:"));
        fields.add(borrowerSelection);
        fields.add(new JLabel("Equipment:"));
        fields.add(equipmentSelection);
        fields.add(new JLabel("Borrowing Date (YYYY-MM-DD):"));
        fields.add(borrowedDate);
        fields.add(new JLabel("Expected Return (YYYY-MM-DD):"));
        fields.add(expectedReturnDate);

        int choice = MessageService.showConfirmationDialog(
                this,
                fields,
                "Issue Equipment",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) {
            return;
        }

        try {
            String selectedBorrower = (String) borrowerSelection.getSelectedItem();
            String selectedEquipment = (String) equipmentSelection.getSelectedItem();

            String borrowerId = selectedBorrower.split(" \\| ", 2)[0];
            String assetId = selectedEquipment.split(" \\| ", 2)[0];

            BorrowingRecord record = borrowingManager.issueEquipment(
                    borrowerId,
                    assetId,
                    LocalDate.parse(borrowedDate.getText().trim()),
                    LocalDate.parse(expectedReturnDate.getText().trim()),
                    authenticatedStaff.getFullName()
            );

            refreshTables();

            MessageService.showSuccess(
                    this,
                    "Equipment issued successfully.\nTransaction ID: "
                            + record.getTransactionId(),
                    "Equipment Issued"
            );
        } catch (DateTimeParseException | IllegalArgumentException
                 | IllegalStateException exception) {
            showError("Unable to issue equipment: " + exception.getMessage());
        }
    }

    /**
     * Records the return of the selected borrowing transaction.
     */
    private void markSelectedBorrowingReturned() {
        int selectedRow = borrowingTable.getSelectedRow();

        if (selectedRow < 0) {
            showError("Select a borrowing record first.");
            return;
        }

        int modelRow = borrowingTable.convertRowIndexToModel(selectedRow);

        String transactionId = borrowingModel.getValueAt(modelRow, 0).toString();
        String status = borrowingModel.getValueAt(modelRow, 8).toString();

        if ("RETURNED".equalsIgnoreCase(status)) {
            showError("This equipment has already been returned.");
            return;
        }

        int choice = MessageService.showConfirmationDialog(
                this,
                "Record this equipment as returned today?\nTransaction: "
                        + transactionId,
                "Confirm Equipment Return",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            borrowingManager.markAsReturned(
                    transactionId,
                    LocalDate.now(),
                    authenticatedStaff.getFullName()
            );

            refreshTables();
            MessageService.showSuccess(this, "Equipment return recorded successfully.",
                    "Equipment Returned");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showError("Unable to record the return: " + exception.getMessage());
        }
    }

    /**
     * Refreshes the borrowing history table without removing past transactions.
     */
    private void refreshBorrowingTable() {
        borrowingModel.setRowCount(0);

        for (BorrowingRecord record : borrowingManager.getAllBorrowings()) {
            Borrower borrower = borrowerManager.findById(record.getBorrowerId());
            Equipment equipment = manager.findEquipment(record.getAssetId());

            String borrowerName = borrower == null
                    ? "Unknown borrower" : borrower.getFullName();

            String equipmentName = equipment == null
                    ? "Unknown equipment" : equipment.getName();

            borrowingModel.addRow(new Object[]{
                    record.getTransactionId(),
                    record.getBorrowerId(),
                    borrowerName,
                    record.getAssetId(),
                    equipmentName,
                    record.getBorrowedDate(),
                    record.getExpectedReturnDate(),
                    record.getActualReturnDate() == null
                            ? "" : record.getActualReturnDate(),
                    record.getStatus(),
                    record.getIssuedBy(),
                    record.getReturnedBy() == null
                            ? "" : record.getReturnedBy()
            });
        }
    }
    private void refreshTables() {
        equipmentModel.setRowCount(0);
        maintenanceModel.setRowCount(0);
        faultModel.setRowCount(0);
        emergencyModel.setRowCount(0);
        unrepairableModel.setRowCount(0);

        populateEquipmentRows(manager.getEquipment());

        for (MaintenanceRecord record : manager.getMaintenanceRecords()) {
            maintenanceModel.addRow(new Object[]{
                    record.getRecordId(), record.getAssetId(), record.getMaintenanceDate(),
                    record.getPerformedBy(), record.getDetails(), record.getStatus()
            });
        }

        for (FaultReport report : manager.getFaultReports()) {
            faultModel.addRow(new Object[]{
                    report.getReportId(), report.getAssetId(), report.getReportDate(),
                    report.getReportedBy(), report.getDescription(), report.getRepairStatus()
            });
        }

        for (EmergencyReport report : safetyRecordManager.getEmergencyReports()) {
            emergencyModel.addRow(new Object[]{
                    report.getReportId(), report.getIncidentType(), report.getReportDate(),
                    report.getLocation(), report.getSeverity(), report.getDescription(),
                    report.getImmediateActions(), report.getReportedBy(), report.getStatus()
            });
        }

        for (UnrepairableDeclaration declaration : safetyRecordManager.getDeclarations()) {
            unrepairableModel.addRow(new Object[]{
                    declaration.getDeclarationId(), declaration.getAssetId(),
                    declaration.getEquipmentName(), declaration.getDeclarationDate(),
                    declaration.getReason(), declaration.getDeclaredBy()
            });
        }
        refreshBorrowerTable(borrowerManager.getAllBorrowers());
        refreshBorrowingTable();
        refreshDashboard();
    }

    /**
     * Adds the supplied equipment records to the equipment table.
     *
     * @param records records to display
     */
    /**
     * Creates the dashboard with inventory summary cards and recent activity.
     *
     * @return dashboard panel
     */
    private JPanel buildDashboardPanel() {
        Color deepTeal = new Color(2, 39, 47);
        Color vibrantOrange = new Color(241, 90, 36);
        Color softAqua = new Color(138, 196, 199);
        Color mustardYellow = new Color(238, 190, 65);
        Color warmCream = new Color(234, 228, 210);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(warmCream);

        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBackground(warmCream);
        content.setBorder(BorderFactory.createEmptyBorder(20, 22, 24, 22));

        JLabel heading = new JLabel("Inventory Overview");
        heading.setFont(new Font("SansSerif", Font.BOLD, 25));
        heading.setForeground(deepTeal);

        JLabel subtitle = new JLabel(
                "A live summary of laboratory equipment and maintenance activities."
        );
        subtitle.setFont(new Font("SansSerif", Font.PLAIN, 14));
        subtitle.setForeground(new Color(75, 88, 91));

        JPanel titlePanel = new JPanel();
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));
        titlePanel.setOpaque(false);
        titlePanel.setAlignmentX(Component.LEFT_ALIGNMENT);
        titlePanel.add(heading);
        titlePanel.add(Box.createVerticalStrut(5));
        titlePanel.add(subtitle);
        titlePanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 65));

        JPanel cards = new JPanel(new GridLayout(2, 3, 14, 14));
        cards.setOpaque(false);
        cards.setAlignmentX(Component.LEFT_ALIGNMENT);

        cards.add(createDashboardCard(
                "TOTAL EQUIPMENT", totalEquipmentValue, deepTeal
        ));
        cards.add(createDashboardCard(
                "AVAILABLE EQUIPMENT", availableEquipmentValue, softAqua
        ));
        cards.add(createDashboardCard(
                "MAINTENANCE DUE", maintenanceDueValue, vibrantOrange
        ));
        cards.add(createDashboardCard(
                "MAINTENANCE RECORDS", maintenanceRecordsValue, mustardYellow
        ));
        cards.add(createDashboardCard(
                "TOTAL FAULT REPORTS", totalFaultsValue, deepTeal
        ));
        cards.add(createDashboardCard(
                "UNRESOLVED FAULTS", unresolvedFaultsValue, vibrantOrange
        ));

        cards.setPreferredSize(new Dimension(1000, 200));
        cards.setMinimumSize(new Dimension(700, 200));
        cards.setMaximumSize(new Dimension(Integer.MAX_VALUE, 200));

        JLabel recentHeading = new JLabel("Recent Maintenance Activity");
        recentHeading.setFont(new Font("SansSerif", Font.BOLD, 18));
        recentHeading.setForeground(deepTeal);

        JPanel recentPanel = new JPanel(new BorderLayout(0, 12));
        recentPanel.setBackground(Color.WHITE);
        recentPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(207, 223, 220), 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));
        recentPanel.setAlignmentX(Component.LEFT_ALIGNMENT);

        configureTable(recentMaintenanceTable);
        recentMaintenanceTable.setRowHeight(40);
        recentMaintenanceTable.getTableHeader().setFont(
                new Font("SansSerif", Font.BOLD, 15)
        );
        recentMaintenanceTable.getTableHeader().setPreferredSize(
                new Dimension(0, 44)
        );

        recentMaintenanceTable.getColumnModel().getColumn(0).setPreferredWidth(110);
        recentMaintenanceTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        recentMaintenanceTable.getColumnModel().getColumn(2).setPreferredWidth(180);
        recentMaintenanceTable.getColumnModel().getColumn(3).setPreferredWidth(390);
        recentMaintenanceTable.getColumnModel().getColumn(4).setPreferredWidth(130);

        recentPanel.add(recentHeading, BorderLayout.NORTH);
        recentPanel.add(new JScrollPane(recentMaintenanceTable), BorderLayout.CENTER);

        recentPanel.setPreferredSize(new Dimension(1000, 270));
        recentPanel.setMinimumSize(new Dimension(700, 240));
        recentPanel.setMaximumSize(new Dimension(Integer.MAX_VALUE, 270));

        JPanel analytics = new JPanel(new GridLayout(1, 2, 14, 0));
        analytics.setOpaque(false);
        analytics.setAlignmentX(Component.LEFT_ALIGNMENT);
        analytics.add(createConditionPanel());
        analytics.add(createFaultStatusPanel());

        analytics.setPreferredSize(new Dimension(1000, 310));
        analytics.setMinimumSize(new Dimension(700, 310));
        analytics.setMaximumSize(new Dimension(Integer.MAX_VALUE, 310));

        content.add(titlePanel);
        content.add(Box.createVerticalStrut(18));
        content.add(cards);
        content.add(Box.createVerticalStrut(18));
        content.add(analytics);
        content.add(Box.createVerticalStrut(18));
        content.add(recentPanel);

        JScrollPane dashboardScroll = new JScrollPane(content);
        dashboardScroll.setBorder(BorderFactory.createEmptyBorder());
        dashboardScroll.setHorizontalScrollBarPolicy(
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER
        );
        dashboardScroll.getVerticalScrollBar().setUnitIncrement(18);
        dashboardScroll.getViewport().setBackground(warmCream);

        panel.add(dashboardScroll, BorderLayout.CENTER);

        return panel;
    }
    /**
     * Creates an individual dashboard summary card.
     *
     * @param heading card heading
     * @param value label displaying the current total
     * @param accent card accent color
     * @return styled dashboard card
     */
    private JPanel createDashboardCard(String heading, JLabel value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 14));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(222, 228, 226), 1, true),
                BorderFactory.createEmptyBorder(18, 20, 18, 20)
        ));

        JLabel title = new JLabel(heading);
        title.setFont(new Font("SansSerif", Font.BOLD, 13));
        title.setForeground(new Color(75, 88, 91));

        value.setFont(new Font("SansSerif", Font.BOLD, 34));
        value.setForeground(new Color(2, 39, 47));

        card.add(title, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);

        return card;
    }

    /**
     * Updates dashboard totals and the five most recent maintenance activities.
     */
    private void refreshDashboard() {
        List<Equipment> equipment = manager.getEquipment();
        List<MaintenanceRecord> maintenance = manager.getMaintenanceRecords();
        List<FaultReport> faults = manager.getFaultReports();

        long available = equipment.stream()
                .filter(item -> item.getCondition() == EquipmentCondition.OPERATIONAL)
                .count();

        long unresolved = faults.stream()
                .filter(report -> !"Resolved".equalsIgnoreCase(report.getRepairStatus()))
                .count();

        totalEquipmentValue.setText(String.valueOf(equipment.size()));
        availableEquipmentValue.setText(String.valueOf(available));
        maintenanceDueValue.setText(
                String.valueOf(manager.getMaintenanceDueEquipment().size())
        );
        maintenanceRecordsValue.setText(String.valueOf(maintenance.size()));
        totalFaultsValue.setText(String.valueOf(faults.size()));
        unresolvedFaultsValue.setText(String.valueOf(unresolved));

        long operational = equipment.stream()
                .filter(item -> item.getCondition() == EquipmentCondition.OPERATIONAL)
                .count();

        long needsInspection = equipment.stream()
                .filter(item -> item.getCondition() == EquipmentCondition.NEEDS_INSPECTION)
                .count();

        long underRepair = equipment.stream()
                .filter(item -> item.getCondition() == EquipmentCondition.UNDER_REPAIR)
                .count();

        long outOfService = equipment.stream()
                .filter(item -> item.getCondition() == EquipmentCondition.OUT_OF_SERVICE)
                .count();

        updateConditionIndicator(operationalCount, operationalBar, operational, equipment.size());
        updateConditionIndicator(inspectionCount, inspectionBar, needsInspection, equipment.size());
        updateConditionIndicator(repairCount, repairBar, underRepair, equipment.size());
        updateConditionIndicator(outOfServiceCount, outOfServiceBar, outOfService, equipment.size());

        long reported = faults.stream()
                .filter(report -> "Reported".equalsIgnoreCase(report.getRepairStatus()))
                .count();

        long repairing = faults.stream()
                .filter(report -> "Under Repair".equalsIgnoreCase(report.getRepairStatus()))
                .count();

        long resolvedReports = faults.stream()
                .filter(report -> "Resolved".equalsIgnoreCase(report.getRepairStatus()))
                .count();

        updateFaultStatusIndicator(reportedFaultCount, reportedFaultBar, reported, faults.size());
        updateFaultStatusIndicator(repairingFaultCount, repairingFaultBar, repairing, faults.size());
        updateFaultStatusIndicator(resolvedFaultCount, resolvedFaultBar, resolvedReports, faults.size());

        maintenance.sort(Comparator.comparing(
                MaintenanceRecord::getMaintenanceDate,
                Comparator.nullsLast(Comparator.reverseOrder())
        ));

        recentMaintenanceModel.setRowCount(0);

        for (int index = 0; index < Math.min(5, maintenance.size()); index++) {
            MaintenanceRecord record = maintenance.get(index);

            recentMaintenanceModel.addRow(new Object[]{
                    record.getMaintenanceDate(),
                    record.getAssetId(),
                    record.getPerformedBy(),
                    record.getDetails(),
                    record.getStatus()
            });
        }
    }
    /**
     * Creates the equipment condition breakdown panel.
     *
     * @return condition summary panel
     */
    private JPanel createConditionPanel() {
        Color deepTeal = new Color(2, 39, 47);
        Color vibrantOrange = new Color(241, 90, 36);
        Color softAqua = new Color(138, 196, 199);
        Color mustardYellow = new Color(238, 190, 65);
        Color paleSage = new Color(207, 223, 220);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(paleSage, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JLabel heading = new JLabel("Equipment Condition");
        heading.setFont(new Font("SansSerif", Font.BOLD, 17));
        heading.setForeground(deepTeal);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel("Current operational status of registered equipment");
        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(new Color(75, 88, 91));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(5));
        panel.add(description);
        panel.add(Box.createVerticalStrut(24));

        panel.add(createConditionRow(
                "Operational", operationalCount, operationalBar, softAqua
        ));
        panel.add(Box.createVerticalStrut(20));

        panel.add(createConditionRow(
                "Needs Inspection", inspectionCount, inspectionBar, mustardYellow
        ));
        panel.add(Box.createVerticalStrut(20));

        panel.add(createConditionRow(
                "Under Repair", repairCount, repairBar, vibrantOrange
        ));
        panel.add(Box.createVerticalStrut(20));

        panel.add(createConditionRow(
                "Out of Service", outOfServiceCount, outOfServiceBar, deepTeal
        ));

        return panel;
    }

    /**
     * Creates a condition row with a count and percentage bar.
     *
     * @param name equipment condition name
     * @param count label displaying the equipment count
     * @param progress progress bar displaying the percentage
     * @param color progress bar accent
     * @return styled condition row
     */
    /**
     * Creates the fault report status breakdown panel.
     *
     * @return fault status summary panel
     */
    private JPanel createFaultStatusPanel() {
        Color deepTeal = new Color(2, 39, 47);
        Color vibrantOrange = new Color(241, 90, 36);
        Color softAqua = new Color(138, 196, 199);
        Color mustardYellow = new Color(238, 190, 65);
        Color paleSage = new Color(207, 223, 220);

        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(paleSage, 1),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)
        ));

        JLabel heading = new JLabel("Fault Report Status");
        heading.setFont(new Font("SansSerif", Font.BOLD, 17));
        heading.setForeground(deepTeal);
        heading.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel description = new JLabel("Current progress of reported equipment faults");
        description.setFont(new Font("SansSerif", Font.PLAIN, 13));
        description.setForeground(new Color(75, 88, 91));
        description.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(heading);
        panel.add(Box.createVerticalStrut(5));
        panel.add(description);
        panel.add(Box.createVerticalStrut(24));

        panel.add(createConditionRow(
                "Reported", reportedFaultCount, reportedFaultBar, vibrantOrange
        ));
        panel.add(Box.createVerticalStrut(24));

        panel.add(createConditionRow(
                "Under Repair", repairingFaultCount, repairingFaultBar, mustardYellow
        ));
        panel.add(Box.createVerticalStrut(24));

        panel.add(createConditionRow(
                "Resolved", resolvedFaultCount, resolvedFaultBar, softAqua
        ));

        return panel;
    }

    /**
     * Updates a fault status count and its percentage bar.
     *
     * @param countLabel label displaying the fault report count
     * @param progress progress bar displaying the percentage
     * @param count number of reports in the status
     * @param total total number of fault reports
     */
    private void updateFaultStatusIndicator(JLabel countLabel, JProgressBar progress,
                                            long count, int total) {
        int percentage = total == 0 ? 0 : (int) Math.round(count * 100.0 / total);

        countLabel.setText(count + (count == 1 ? " report" : " reports"));
        progress.setValue(percentage);
        progress.setString(percentage + "%");
    }
    private JPanel createConditionRow(String name, JLabel count,
                                      JProgressBar progress, Color color) {
        JPanel row = new JPanel(new BorderLayout(0, 8));
        row.setOpaque(false);
        row.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel heading = new JPanel(new BorderLayout());
        heading.setOpaque(false);

        JLabel nameLabel = new JLabel(name);
        nameLabel.setFont(new Font("SansSerif", Font.BOLD, 14));
        nameLabel.setForeground(new Color(2, 39, 47));

        count.setFont(new Font("SansSerif", Font.BOLD, 13));
        count.setForeground(new Color(75, 88, 91));

        heading.add(nameLabel, BorderLayout.WEST);
        heading.add(count, BorderLayout.EAST);

        progress.setStringPainted(true);
        progress.setString("0%");
        progress.setForeground(color);
        progress.setBackground(new Color(234, 228, 210));
        progress.setBorderPainted(false);
        progress.setPreferredSize(new Dimension(100, 16));
        progress.setMaximumSize(new Dimension(Integer.MAX_VALUE, 16));

        row.add(heading, BorderLayout.NORTH);
        row.add(progress, BorderLayout.CENTER);

        return row;
    }

    /**
     * Updates a condition count and its percentage bar.
     *
     * @param countLabel label displaying the equipment count
     * @param progress progress bar to update
     * @param count number of equipment items in the condition
     * @param total total registered equipment
     */
    private void updateConditionIndicator(JLabel countLabel, JProgressBar progress,
                                          long count, int total) {
        int percentage = total == 0 ? 0 : (int) Math.round(count * 100.0 / total);

        countLabel.setText(count + (count == 1 ? " unit" : " units"));
        progress.setValue(percentage);
        progress.setString(percentage + "%");
    }
    private void populateEquipmentRows(List<Equipment> records) {
        for (Equipment item : records) {
            equipmentModel.addRow(new Object[]{
                    item.getAssetId(),
                    item.getName(),
                    item.getCategory(),
                    item.getLocation(),
                    item.getCondition(),
                    item.getAssignedUser(),
                    item.getCalibrationDate() == null ? "" : item.getCalibrationDate(),
                    item.getNextMaintenanceDate() == null ? "" : item.getNextMaintenanceDate()
            });
        }
    }

    /**
     * Displays an informational message.
     *
     * @param message message to display
     */
    private void showInformation(String message) {
        MessageService.showInformation(this, message, "Information");
    }

    /**
     * Displays an error message.
     *
     * @param message message to display
     */
    private void showError(String message) {
        MessageService.showError(this, message, "Unable to complete action");
    }
}


