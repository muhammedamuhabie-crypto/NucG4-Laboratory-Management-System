package com.sit.labinventory.ui;

import com.sit.labinventory.model.Staff;
import com.sit.labinventory.service.StaffManager;
import com.sit.labinventory.service.EmailService;

import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Provides the initial Director setup and staff login screens.
 */
public class AuthFrame extends JFrame {

    private static final Color DEEP_TEAL = new Color(2, 39, 47);
    private static final Color VIBRANT_ORANGE = new Color(241, 90, 36);
    private static final Color PALE_SAGE = new Color(207, 223, 220);
    private static final Color WARM_CREAM = new Color(234, 228, 210);
    private static final Color TEXT_COLOR = new Color(39, 49, 54);
    private static final Color MUTED_COLOR = new Color(112, 124, 128);

    private final EmailService emailService = new EmailService();

    private JTextField recoveryEmailField;
    private JTextField recoveryCodeField;
    private JPasswordField recoveryNewPasswordField;
    private JPasswordField recoveryConfirmPasswordField;
    private JButton sendRecoveryCodeButton;
    private JButton completeRecoveryButton;
    private final StaffManager staffManager;
    private final Consumer<Staff> authenticationHandler;
    private final CardLayout cardLayout;
    private final JPanel cardPanel;

    private JTextField fullNameField;
    private JTextField dateOfBirthField;
    private JTextField ageField;
    private JTextField emailField;
    private JTextField usernameField;
    private JPasswordField newPasswordField;
    private JPasswordField confirmPasswordField;
    private JPasswordField loginPasswordField;
    private JTextField loginUsernameField;
    private JLabel photoPreview;
    private JLabel selectedPhotoLabel;
    private String selectedPhotoPath = "";

    /**
     * Creates the authentication window and selects the appropriate first screen.
     *
     * @param staffManager service responsible for staff accounts
     * @param authenticationHandler action performed after successful login
     */
    public AuthFrame(StaffManager staffManager,
                     Consumer<Staff> authenticationHandler) {
        this.staffManager = staffManager;
        this.authenticationHandler = authenticationHandler;
        this.cardLayout = new CardLayout();
        this.cardPanel = new JPanel(cardLayout);

        buildWindow();

        showLogin();
    }

    /**
     * Builds the authentication window.
     */
    /**
     * Builds the two-column authentication window.
     */
    /**
     * Builds the two-column authentication window.
     */
    private void buildWindow() {
        setTitle("NucG4 | Laboratory Management System");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(950, 650));
        setSize(1100, 720);
        setLocationRelativeTo(null);

        JPanel brandPanel = new JPanel(new BorderLayout());
        brandPanel.setBackground(DEEP_TEAL);
        brandPanel.setPreferredSize(new Dimension(350, 700));
        brandPanel.setBorder(
                BorderFactory.createEmptyBorder(55, 30, 45, 30)
        );

        JLabel brand = createLabel(
                "NucG4", 42, true, Color.WHITE
        );

        JLabel systemName = createLabel(
                "<html>LABORATORY MANAGEMENT<br>SYSTEM</html>",
                20, true, PALE_SAGE
        );

        JLabel institution = createLabel(
                "<html>SHAGGAR INSTITUTE OF<br>TECHNOLOGY</html>",
                14, true, Color.WHITE
        );

        JLabel description = createLabel(
                "<html>A reliable workspace for managing laboratory "
                        + "equipment, safety and maintenance.</html>",
                16, false, PALE_SAGE
        );

        JPanel brandCenter = new JPanel();
        brandCenter.setOpaque(false);
        brandCenter.setLayout(
                new BoxLayout(brandCenter, BoxLayout.Y_AXIS)
        );

        brandCenter.add(systemName);
        brandCenter.add(Box.createVerticalStrut(22));
        brandCenter.add(institution);
        brandCenter.add(Box.createVerticalStrut(24));
        brandCenter.add(description);

        JLabel footer = createLabel(
                "<html>EQUIPMENT  |  SAFETY<br>MAINTENANCE</html>",
                12, true, PALE_SAGE
        );

        brandPanel.add(brand, BorderLayout.NORTH);
        brandPanel.add(brandCenter, BorderLayout.CENTER);
        brandPanel.add(footer, BorderLayout.SOUTH);

        cardPanel.add(buildDirectorSetupPanel(), "DIRECTOR_SETUP");
        cardPanel.add(buildLoginPanel(), "LOGIN");
        cardPanel.add(buildPasswordRecoveryPanel(), "PASSWORD_RECOVERY");

        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(WARM_CREAM);
        rightPanel.setBorder(
                BorderFactory.createEmptyBorder(30, 25, 30, 25)
        );
        rightPanel.add(cardPanel, BorderLayout.CENTER);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(brandPanel, BorderLayout.WEST);
        mainPanel.add(rightPanel, BorderLayout.CENTER);

        setContentPane(mainPanel);
    }

    /**
     * Builds the first-launch Director registration screen.
     *
     * @return Director setup panel
     */
    private JPanel buildDirectorSetupPanel() {
        JPanel content = new JPanel();
        content.setBackground(Color.WHITE);
        content.setBorder(BorderFactory.createEmptyBorder(24, 30, 24, 30));
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));

        JLabel eyebrow = createLabel(
                "INITIAL ADMINISTRATOR SETUP", 11, true, VIBRANT_ORANGE
        );
        JLabel heading = createLabel(
                "Create the Director account", 23, true, DEEP_TEAL
        );
        JLabel description = createLabel(
                "Set up the first staff account to begin using NucG4.",
                13, false, MUTED_COLOR
        );

        content.add(eyebrow);
        content.add(Box.createVerticalStrut(8));
        content.add(heading);
        content.add(Box.createVerticalStrut(6));
        content.add(description);
        content.add(Box.createVerticalStrut(22));

        JPanel personalSection = createSection("PERSONAL INFORMATION");
        personalSection.setLayout(new GridLayout(0, 2, 16, 12));

        fullNameField = createTextField("e.g. Dawit Bekele");
        dateOfBirthField = createTextField("YYYY-MM-DD");
        ageField = createTextField("Calculated from date of birth");
        ageField.setEditable(false);
        ageField.setBackground(new Color(246, 248, 247));
        emailField = createTextField("name@institution.edu");

        personalSection.add(createFieldPanel("Full name", fullNameField));
        personalSection.add(createFieldPanel("Date of birth", dateOfBirthField));
        personalSection.add(createFieldPanel("Age", ageField));
        personalSection.add(createFieldPanel("Email address", emailField));

        dateOfBirthField.getDocument().addDocumentListener(
                new javax.swing.event.DocumentListener() {
                    @Override
                    public void insertUpdate(
                            javax.swing.event.DocumentEvent event) {
                        updateAge();
                    }

                    @Override
                    public void removeUpdate(
                            javax.swing.event.DocumentEvent event) {
                        updateAge();
                    }

                    @Override
                    public void changedUpdate(
                            javax.swing.event.DocumentEvent event) {
                        updateAge();
                    }
                }
        );

        content.add(personalSection);
        content.add(Box.createVerticalStrut(20));

        JPanel photoSection = createSection("PROFILE PHOTOGRAPH");
        photoSection.setLayout(new BorderLayout(16, 0));

        photoPreview = new JLabel("No photo selected", SwingConstants.CENTER);
        photoPreview.setPreferredSize(new Dimension(100, 105));
        photoPreview.setOpaque(true);
        photoPreview.setBackground(new Color(244, 247, 245));
        photoPreview.setForeground(MUTED_COLOR);
        photoPreview.setBorder(BorderFactory.createLineBorder(PALE_SAGE));

        JButton photoButton = createButton("Choose Photograph", PALE_SAGE, DEEP_TEAL);
        photoButton.addActionListener(event -> chooseProfilePhoto());

        selectedPhotoLabel = createLabel(
                "A clear staff photograph is recommended.",
                12, false, MUTED_COLOR
        );

        JPanel photoDetails = new JPanel();
        photoDetails.setOpaque(false);
        photoDetails.setLayout(new BoxLayout(photoDetails, BoxLayout.Y_AXIS));
        photoDetails.add(photoButton);
        photoDetails.add(Box.createVerticalStrut(9));
        photoDetails.add(selectedPhotoLabel);

        photoSection.add(photoPreview, BorderLayout.WEST);
        photoSection.add(photoDetails, BorderLayout.CENTER);

        content.add(photoSection);
        content.add(Box.createVerticalStrut(20));

        JPanel accountSection = createSection("CREATE ACCOUNT");
        accountSection.setLayout(new GridLayout(0, 2, 16, 12));

        usernameField = createTextField("Choose a staff username");
        newPasswordField = new JPasswordField();
        confirmPasswordField = new JPasswordField();

        accountSection.add(createFieldPanel("Username", usernameField));
        accountSection.add(createFieldPanel("New password", newPasswordField));
        accountSection.add(createFieldPanel(
                "Confirm password", confirmPasswordField
        ));

        content.add(accountSection);
        content.add(Box.createVerticalStrut(22));

        JButton createAccountButton = createButton(
                "Create Director Account", DEEP_TEAL, Color.WHITE
        );
        createAccountButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        createAccountButton.addActionListener(event -> createDirectorAccount());

        content.add(createAccountButton);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(WARM_CREAM);
        wrapper.add(content, BorderLayout.NORTH);

        JScrollPane scrollPane = new JScrollPane(wrapper);
        scrollPane.setBorder(null);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(WARM_CREAM);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    /**
     * Builds the staff login screen.
     *
     * @return login panel
     */
    /**
     * Builds the staff login form.
     *
     * @return login panel
     */
    /**
     * Builds the staff login form.
     *
     * @return login panel
     */
    private JPanel buildLoginPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(WARM_CREAM);

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(222, 225, 219)
                        ),
                        BorderFactory.createEmptyBorder(
                                38, 36, 38, 36
                        )
                )
        );

        card.setLayout(
                new BoxLayout(card, BoxLayout.Y_AXIS)
        );

        card.setPreferredSize(new Dimension(440, 510));
        card.setMaximumSize(new Dimension(Integer.MAX_VALUE, Integer.MAX_VALUE));

        JLabel eyebrow = createLabel(
                "STAFF LOGIN", 13, true, VIBRANT_ORANGE
        );

        JLabel heading = createLabel(
                "Welcome back", 30, true, DEEP_TEAL
        );

        JLabel description = createLabel(
                "Sign in to continue to your workspace.",
                15, false, MUTED_COLOR
        );

        loginUsernameField = createTextField(
                "Enter your username"
        );

        loginPasswordField = new JPasswordField();

        card.add(eyebrow);
        card.add(Box.createVerticalStrut(12));
        card.add(heading);
        card.add(Box.createVerticalStrut(8));
        card.add(description);
        card.add(Box.createVerticalStrut(34));

        card.add(createFieldPanel(
                "Username", loginUsernameField
        ));

        card.add(Box.createVerticalStrut(22));

        card.add(createFieldPanel(
                "Password", loginPasswordField
        ));

        JButton forgotPasswordButton = new JButton("<html><u><font color='#D32F2F'>Forgot Password?</font></u></html>");
        forgotPasswordButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        forgotPasswordButton.setForeground(DEEP_TEAL);
        forgotPasswordButton.setBorderPainted(false);
        forgotPasswordButton.setContentAreaFilled(false);
        forgotPasswordButton.setFocusPainted(false);
        forgotPasswordButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
        forgotPasswordButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        forgotPasswordButton.addActionListener(
                event -> showPasswordRecovery()
        );

        JButton loginButton = createButton(
                "Sign In", VIBRANT_ORANGE, Color.WHITE
        );

        loginButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        loginButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 50)
        );

        loginButton.addActionListener(event -> login());
        loginPasswordField.addActionListener(event -> login());

        card.add(loginButton);
        card.add(Box.createVerticalStrut(8));
        card.add(forgotPasswordButton);
        card.add(Box.createVerticalStrut(20));

        JLabel note = createLabel(
                "For registered Director and Faculty members.",
                12, false, MUTED_COLOR
        );

        note.setAlignmentX(Component.LEFT_ALIGNMENT);
        card.add(note);

        card.add(Box.createVerticalStrut(20));

        JButton createAccountButton = createButton(
                "Create Account", DEEP_TEAL, Color.WHITE
        );

        createAccountButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        createAccountButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 48)
        );

        createAccountButton.addActionListener(event -> {
            if (staffManager.hasAccounts()) {
                showError(
                        "A Director account already exists. "
                                + "Faculty accounts must be registered by the Director."
                );
                return;
            }

            showDirectorSetup();
        });

        card.add(createAccountButton);

        outer.add(card, BorderLayout.CENTER);

        return outer;
    }

    /**
     * Creates the initial Director account after validating the form.
     */
    /**
     * Builds the staff password recovery screen.
     *
     * @return password recovery panel
     */
    private JPanel buildPasswordRecoveryPanel() {
        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(WARM_CREAM);

        JPanel card = new JPanel();
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(28, 36, 28, 36));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setPreferredSize(new Dimension(440, 620));

        JLabel eyebrow = createLabel(
                "ACCOUNT RECOVERY", 13, true, VIBRANT_ORANGE
        );

        JLabel heading = createLabel(
                "Reset your password", 27, true, DEEP_TEAL
        );

        JLabel description = createLabel(
                "Verify your registered email to choose a new password.",
                13, false, MUTED_COLOR
        );

        recoveryEmailField = createTextField(
                "Enter your registered email"
        );
        recoveryCodeField = createTextField(
                "Enter six-digit verification code"
        );
        recoveryNewPasswordField = new JPasswordField();
        recoveryConfirmPasswordField = new JPasswordField();

        card.add(eyebrow);
        card.add(Box.createVerticalStrut(10));
        card.add(heading);
        card.add(Box.createVerticalStrut(8));
        card.add(description);
        card.add(Box.createVerticalStrut(24));

        card.add(createFieldPanel(
                "Registered Email", recoveryEmailField
        ));
        card.add(Box.createVerticalStrut(12));

        sendRecoveryCodeButton = createButton(
                "Send Verification Code", DEEP_TEAL, Color.WHITE
        );
        sendRecoveryCodeButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        sendRecoveryCodeButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 46)
        );
        sendRecoveryCodeButton.addActionListener(
                event -> sendRecoveryCode()
        );
        card.add(sendRecoveryCodeButton);

        card.add(Box.createVerticalStrut(18));
        card.add(createFieldPanel(
                "Verification Code", recoveryCodeField
        ));
        card.add(Box.createVerticalStrut(12));
        card.add(createFieldPanel(
                "New Password", recoveryNewPasswordField
        ));
        card.add(Box.createVerticalStrut(12));
        card.add(createFieldPanel(
                "Confirm New Password", recoveryConfirmPasswordField
        ));
        card.add(Box.createVerticalStrut(20));

        completeRecoveryButton = createButton(
                "Reset Password", VIBRANT_ORANGE, Color.WHITE
        );
        completeRecoveryButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        completeRecoveryButton.setMaximumSize(
                new Dimension(Integer.MAX_VALUE, 48)
        );
        completeRecoveryButton.addActionListener(
                event -> completePasswordRecovery()
        );
        card.add(completeRecoveryButton);

        card.add(Box.createVerticalStrut(12));

        JButton backButton = new JButton("Back to Login");
        backButton.setFont(new Font("SansSerif", Font.PLAIN, 13));
        backButton.setForeground(DEEP_TEAL);
        backButton.setBorderPainted(false);
        backButton.setContentAreaFilled(false);
        backButton.setFocusPainted(false);
        backButton.setCursor(
                Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );
        backButton.setAlignmentX(Component.LEFT_ALIGNMENT);
        backButton.addActionListener(event -> showLogin());
        card.add(backButton);

        outer.add(card, BorderLayout.CENTER);
        return outer;
    }
    private void createDirectorAccount() {
        char[] password = newPasswordField.getPassword();
        char[] confirmation = confirmPasswordField.getPassword();

        try {
            updateAge();

            if (!Arrays.equals(password, confirmation)) {
                throw new IllegalArgumentException(
                        "The two passwords do not match."
                );
            }

            LocalDate dateOfBirth = LocalDate.parse(
                    getFieldValue(dateOfBirthField)
            );

            staffManager.createInitialDirector(
                    getFieldValue(fullNameField),
                    dateOfBirth,
                    getFieldValue(emailField),
                    getFieldValue(usernameField),
                    password,
                    selectedPhotoPath
            );

            Arrays.fill(newPasswordField.getPassword(), '\0');
            Arrays.fill(confirmPasswordField.getPassword(), '\0');
            newPasswordField.setText("");
            confirmPasswordField.setText("");

            MessageService.showSuccess(
                    this,
                    "The Director account has been created successfully.\n"
                            + "You can now sign in to NucG4.",
                    "Account Created"
            );

            showLogin();

        } catch (DateTimeParseException exception) {
            showError("Enter the date of birth in YYYY-MM-DD format.");
        } catch (IllegalArgumentException | IllegalStateException exception) {
            showError(exception.getMessage());
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
        }
    }

    /**
     * Authenticates the entered staff credentials.
     */
    private void login() {
        char[] password = loginPasswordField.getPassword();

        try {
            Staff staff = staffManager.authenticate(
                    getFieldValue(loginUsernameField), password
            );

            if (staff == null) {
                showError("The username or password is incorrect, or the account is inactive.");
                loginPasswordField.setText("");
                return;
            }

            dispose();
            authenticationHandler.accept(staff);

        } finally {
            Arrays.fill(password, '\0');
            loginPasswordField.setText("");
        }
    }

    /**
     * Opens a file chooser and saves a selected profile photograph.
     */
    private void chooseProfilePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Choose a Staff Photograph");
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "Image files (JPG, JPEG, PNG)", "jpg", "jpeg", "png"
        ));

        if (chooser.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();

        try {
            if (ImageIO.read(selectedFile) == null) {
                throw new IOException("The selected file is not a supported image.");
            }

            String fileName = UUID.randomUUID().toString()
                    + getSupportedExtension(selectedFile);

            Path directory = Path.of("data", "profiles");
            Files.createDirectories(directory);

            Path destination = directory.resolve(fileName);

            Files.copy(
                    selectedFile.toPath(),
                    destination,
                    StandardCopyOption.REPLACE_EXISTING
            );

            selectedPhotoPath = destination.toString();
            selectedPhotoLabel.setText(selectedFile.getName());

            ImageIcon original = new ImageIcon(destination.toString());
            Image scaled = original.getImage().getScaledInstance(
                    100, 105, Image.SCALE_SMOOTH
            );

            photoPreview.setText("");
            photoPreview.setIcon(new ImageIcon(scaled));

        } catch (IOException exception) {
            showError("The profile photograph could not be saved: "
                    + exception.getMessage());
        }
    }

    /**
     * Returns a supported image extension from the selected file.
     *
     * @param file selected image file
     * @return supported file extension
     */
    private String getSupportedExtension(File file) {
        String name = file.getName().toLowerCase();

        if (name.endsWith(".jpeg")) {
            return ".jpeg";
        }

        if (name.endsWith(".jpg")) {
            return ".jpg";
        }

        return ".png";
    }

    /**
     * Calculates the age using the entered date of birth.
     */
    private void updateAge() {
        if (dateOfBirthField == null || ageField == null) {
            return;
        }

        try {
            LocalDate date = LocalDate.parse(getFieldValue(dateOfBirthField));

            if (date.isAfter(LocalDate.now())) {
                ageField.setText("");
                return;
            }

            ageField.setText(String.valueOf(
                    Period.between(date, LocalDate.now()).getYears()
            ));

        } catch (DateTimeParseException exception) {
            ageField.setText("");
        }
    }

    /**
     * Displays the login screen.
     */
    /**
     * Requests a password recovery verification code.
     */
    private void sendRecoveryCode() {
        String email = getFieldValue(recoveryEmailField);

        if (email.isBlank() || !email.contains("@")
                || email.endsWith("@")) {
            showError("Enter a valid registered email address.");
            return;
        }

        sendRecoveryCodeButton.setEnabled(false);

        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            @Override
            protected Void doInBackground() {
                staffManager.requestPasswordReset(email, emailService);
                return null;
            }

            @Override
            protected void done() {
                sendRecoveryCodeButton.setEnabled(true);

                try {
                    get();
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                } catch (java.util.concurrent.ExecutionException exception) {
                    System.err.println(
                            "Password recovery email delivery failed."
                    );
                }

                MessageService.showInformation(
                        AuthFrame.this,
                        "If an active account matches this email, "
                                + "a verification code has been sent. "
                                + "Check your inbox and spam folder.",
                        "Password Recovery"
                );
            }
        };

        worker.execute();
    }

    /**
     * Verifies the recovery code and saves the replacement password.
     */
    private void completePasswordRecovery() {
        String email = getFieldValue(recoveryEmailField);
        String code = getFieldValue(recoveryCodeField);

        char[] password = recoveryNewPasswordField.getPassword();
        char[] confirmation = recoveryConfirmPasswordField.getPassword();

        try {
            if (email.isBlank() || code.isBlank()) {
                showError("Enter your registered email and verification code.");
                return;
            }

            if (!Arrays.equals(password, confirmation)) {
                showError("The new passwords do not match.");
                return;
            }

            staffManager.completePasswordReset(email, code, password);

            MessageService.showSuccess(
                    this,
                    "Your password has been reset successfully. "
                            + "You can now sign in with your new password.",
                    "Password Reset Successful"
            );

            recoveryCodeField.setText("Enter six-digit verification code");
            recoveryCodeField.setForeground(MUTED_COLOR);
            recoveryCodeField.putClientProperty(
                    "placeholderActive", Boolean.TRUE
            );
            recoveryNewPasswordField.setText("");
            recoveryConfirmPasswordField.setText("");
            loginPasswordField.setText("");

            showLogin();

        } catch (SecurityException | IllegalArgumentException exception) {
            showError(exception.getMessage());
        } catch (IllegalStateException exception) {
            showError(
                    "The password could not be saved. Please try again."
            );
        } finally {
            Arrays.fill(password, '\0');
            Arrays.fill(confirmation, '\0');
            recoveryNewPasswordField.setText("");
            recoveryConfirmPasswordField.setText("");
        }
    }
    private void showLogin() {
        cardLayout.show(cardPanel, "LOGIN");
    }

    /**
     * Displays the password recovery screen.
     */
    private void showPasswordRecovery() {
        recoveryEmailField.setText("Enter your registered email");
        recoveryEmailField.setForeground(MUTED_COLOR);
        recoveryEmailField.putClientProperty(
                "placeholderActive", Boolean.TRUE
        );
        recoveryCodeField.setText("Enter six-digit verification code");
        recoveryCodeField.setForeground(MUTED_COLOR);
        recoveryCodeField.putClientProperty(
                "placeholderActive", Boolean.TRUE
        );
        recoveryNewPasswordField.setText("");
        recoveryConfirmPasswordField.setText("");
        cardLayout.show(cardPanel, "PASSWORD_RECOVERY");
    }

    /**
     * Displays the initial Director setup screen.
     */
    private void showDirectorSetup() {
        cardLayout.show(cardPanel, "DIRECTOR_SETUP");
    }

    /**
     * Creates a labeled form section.
     *
     * @param title section heading
     * @return section panel
     */
    private JPanel createSection(String title) {
        JPanel section = new JPanel();
        section.setOpaque(false);
        section.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(PALE_SAGE),
                title
        ));
        return section;
    }

    /**
     * Creates a labeled input field container.
     *
     * @param label field label
     * @param field input component
     * @return field panel
     */
    private JPanel createFieldPanel(String label, JComponent field) {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));

        JLabel fieldLabel = createLabel(label, 15, true, TEXT_COLOR);
        fieldLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setPreferredSize(new Dimension(220, 46));
        field.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        field.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));

        panel.add(fieldLabel);
        panel.add(Box.createVerticalStrut(6));
        panel.add(field);

        return panel;
    }

    /**
     * Creates a text field with a visual placeholder.
     *
     * @param placeholder placeholder text
     * @return prepared text field
     */
    private JTextField createTextField(String placeholder) {
        JTextField field = new JTextField();
        field.setFont(new Font("SansSerif", Font.PLAIN, 15));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(213, 221, 218)),
                BorderFactory.createEmptyBorder(11, 12, 11, 12)
        ));

        field.setText(placeholder);
        field.setForeground(MUTED_COLOR);
        field.putClientProperty("placeholderActive", Boolean.TRUE);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent event) {
                if (Boolean.TRUE.equals(
                        field.getClientProperty("placeholderActive"))) {
                    field.setText("");
                    field.setForeground(TEXT_COLOR);
                    field.putClientProperty("placeholderActive", Boolean.FALSE);
                }
            }

            @Override
            public void focusLost(FocusEvent event) {
                if (field.getText().trim().isEmpty()) {
                    field.setText(placeholder);
                    field.setForeground(MUTED_COLOR);
                    field.putClientProperty("placeholderActive", Boolean.TRUE);
                }
            }
        });

        return field;
    }

    /**
     * Returns a text field value without its placeholder.
     *
     * @param field field to read
     * @return entered text
     */
    private String getFieldValue(JTextField field) {
        if (field == null
                || Boolean.TRUE.equals(field.getClientProperty("placeholderActive"))) {
            return "";
        }

        return field.getText().trim();
    }

    /**
     * Creates a consistently styled heading or label.
     *
     * @param text displayed text
     * @param size font size
     * @param bold whether the text is bold
     * @param color text color
     * @return styled label
     */
    private JLabel createLabel(String text, int size, boolean bold, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font(
                "SansSerif",
                bold ? Font.BOLD : Font.PLAIN,
                size
        ));
        label.setForeground(color);
        return label;
    }

    /**
     * Creates a styled action button.
     *
     * @param text button label
     * @param background button background
     * @param foreground button text color
     * @return styled button
     */
    private JButton createButton(String text, Color background, Color foreground) {
        JButton button = new JButton(text);
        button.setFont(new Font("SansSerif", Font.BOLD, 15));
        button.setBackground(background);
        button.setForeground(foreground);
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBorderPainted(false);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    /**
     * Displays a validation or application error.
     *
     * @param message error message
     */
    private void showError(String message) {
        MessageService.showError(this, message, "NucG4");
    }
}