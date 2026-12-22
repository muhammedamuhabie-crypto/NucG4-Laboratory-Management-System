package com.sit.labinventory.ui;

import com.sit.labinventory.model.Dosimeter;
import com.sit.labinventory.model.Equipment;
import com.sit.labinventory.model.EquipmentCondition;
import com.sit.labinventory.model.LaboratoryEquipment;
import com.sit.labinventory.model.RadiationDetector;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Provides a form for creating or editing an equipment record.
 *
 */
public class EquipmentDialog extends JDialog {

    private final JTextField assetIdField = new JTextField(18);
    private final JTextField nameField = new JTextField(18);
    private final JComboBox<String> categoryBox = new JComboBox<>(
            new String[]{"Radiation Detector", "Dosimeter", "Laboratory Equipment"}
    );
    private final JTextField typeField = new JTextField(18);
    private final JTextField locationField = new JTextField(18);
    private final JComboBox<EquipmentCondition> conditionBox =
            new JComboBox<>(EquipmentCondition.values());
    private final JTextField assignedUserField = new JTextField(18);
    private final JTextField calibrationDateField = new JTextField(18);
    private final JTextField maintenanceDateField = new JTextField(18);
    private final JTextArea descriptionArea = new JTextArea(4, 18);
    private Equipment result;

    /**
     * Creates the equipment form.
     *
     * @param owner parent window
     * @param existing equipment being edited, or null when creating a new record
     */
    public EquipmentDialog(Window owner, Equipment existing) {
        super(owner, existing == null ? "Add Equipment" : "Edit Equipment",
                ModalityType.APPLICATION_MODAL);
        buildForm();
        if (existing != null) {
            fillForm(existing);
            assetIdField.setEditable(false);
        }
        pack();
        setLocationRelativeTo(owner);
    }

    /**
     * Returns the equipment entered in the form after a successful save.
     *
     * @return entered equipment, or null when the dialog was cancelled
     */
    public Equipment getResult() {
        return result;
    }

    /**
     * Creates and arranges the form controls.
     */
    private void buildForm() {
        JPanel fields = new JPanel(new GridBagLayout());
        fields.setBorder(BorderFactory.createEmptyBorder(16, 18, 10, 18));
        GridBagConstraints constraints = new GridBagConstraints();
        constraints.insets = new Insets(5, 5, 5, 5);
        constraints.fill = GridBagConstraints.HORIZONTAL;

        addField(fields, constraints, 0, "Asset ID", assetIdField);
        addField(fields, constraints, 1, "Equipment name", nameField);
        addField(fields, constraints, 2, "Category", categoryBox);
        addField(fields, constraints, 3, "Type / technology", typeField);
        addField(fields, constraints, 4, "Location", locationField);
        addField(fields, constraints, 5, "Condition", conditionBox);
        addField(fields, constraints, 6, "Assigned user", assignedUserField);
        addField(fields, constraints, 7, "Calibration date (YYYY-MM-DD)", calibrationDateField);
        addField(fields, constraints, 8, "Next maintenance (YYYY-MM-DD)", maintenanceDateField);

        constraints.gridx = 0;
        constraints.gridy = 9;
        constraints.anchor = GridBagConstraints.NORTHWEST;
        fields.add(new JLabel("Description"), constraints);
        constraints.gridx = 1;
        fields.add(new JScrollPane(descriptionArea), constraints);

        JButton saveButton = new JButton("Save Equipment");
        JButton cancelButton = new JButton("Cancel");
        saveButton.addActionListener(event -> saveEquipment());
        cancelButton.addActionListener(event -> dispose());

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        actions.add(cancelButton);
        actions.add(saveButton);

        setLayout(new BorderLayout());
        add(fields, BorderLayout.CENTER);
        add(actions, BorderLayout.SOUTH);
    }

    /**
     * Adds a labeled input row to the form.
     *
     * @param panel panel receiving the controls
     * @param constraints layout constraints
     * @param row row number
     * @param label field label
     * @param component input component
     */
    private void addField(JPanel panel, GridBagConstraints constraints, int row,
                          String label, Component component) {
        constraints.gridy = row;
        constraints.gridx = 0;
        constraints.weightx = 0;
        panel.add(new JLabel(label), constraints);
        constraints.gridx = 1;
        constraints.weightx = 1;
        panel.add(component, constraints);
    }

    /**
     * Places an existing equipment record's values into the form.
     *
     * @param equipment record to display
     */
    private void fillForm(Equipment equipment) {
        assetIdField.setText(equipment.getAssetId());
        nameField.setText(equipment.getName());
        locationField.setText(equipment.getLocation());
        conditionBox.setSelectedItem(equipment.getCondition());
        assignedUserField.setText(equipment.getAssignedUser());
        calibrationDateField.setText(formatDate(equipment.getCalibrationDate()));
        maintenanceDateField.setText(formatDate(equipment.getNextMaintenanceDate()));
        descriptionArea.setText(equipment.getDescription());

        if (equipment instanceof RadiationDetector detector) {
            categoryBox.setSelectedItem("Radiation Detector");
            typeField.setText(detector.getDetectorType());
        } else if (equipment instanceof Dosimeter dosimeter) {
            categoryBox.setSelectedItem("Dosimeter");
            typeField.setText(dosimeter.getDosimeterType());
        } else if (equipment instanceof LaboratoryEquipment laboratoryEquipment) {
            categoryBox.setSelectedItem("Laboratory Equipment");
            typeField.setText(laboratoryEquipment.getEquipmentType());
        }
    }

    /**
    *
     * Validates the entered values and creates the appropriate equipment subclass.
     */
    private void saveEquipment() {
        try {
            String assetId = assetIdField.getText().trim();
            String name = nameField.getText().trim();
            String location = locationField.getText().trim();

            if (assetId.isEmpty() || name.isEmpty() || location.isEmpty()) {
                throw new IllegalArgumentException("Asset ID, name, and location are required.");
            }

            LocalDate calibrationDate = parseDate(calibrationDateField.getText());
            LocalDate maintenanceDate = parseDate(maintenanceDateField.getText());
            EquipmentCondition condition = (EquipmentCondition) conditionBox.getSelectedItem();
            String category = (String) categoryBox.getSelectedItem();
            String type = typeField.getText().trim();

            if ("Radiation Detector".equals(category)) {
                result = new RadiationDetector(assetId, name, location, condition,
                        assignedUserField.getText(), calibrationDate, maintenanceDate,
                        descriptionArea.getText(), type);
            } else if ("Dosimeter".equals(category)) {
                result = new Dosimeter(assetId, name, location, condition,
                        assignedUserField.getText(), calibrationDate, maintenanceDate,
                        descriptionArea.getText(), type);
            } else {
                result = new LaboratoryEquipment(assetId, name, location, condition,
                        assignedUserField.getText(), calibrationDate, maintenanceDate,
                        descriptionArea.getText(), type);
            }

            dispose();
        } catch (IllegalArgumentException exception) {
            MessageService.showWarning(
                    this,
                    exception.getMessage(),
                    "Check the entered information"
            );
        }
    }

    /**
     * Converts an optional date field into a LocalDate.
     *
     * @param value date text
     * @return parsed date, or null when the field is blank
     */
    private LocalDate parseDate(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        try {
            return LocalDate.parse(value.trim());
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException("Dates must use the YYYY-MM-DD format.");
        }
    }

    /**
     * Formats a date for display in the form.
     *
     * @param date date to format
     * @return date text or an empty string
     */
    private String formatDate(LocalDate date) {
        return date == null ? "" : date.toString();
    }
}
