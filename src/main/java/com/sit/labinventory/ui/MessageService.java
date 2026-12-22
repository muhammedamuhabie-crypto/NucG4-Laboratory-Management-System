package com.sit.labinventory.ui;

import javax.swing.*;
import java.awt.*;

public final class MessageService {

    private static final Color SUCCESS_COLOR = new Color(46, 125, 50);
    private static final Color ERROR_COLOR = new Color(211, 47, 47);
    private static final Color WARNING_COLOR = new Color(239, 108, 0);
    private static final Color INFORMATION_COLOR = new Color(25, 118, 210);
    private static final Color CONFIRMATION_COLOR = new Color(66, 66, 66);

    private MessageService() {
    }

    public static void showSuccess(
            Component parent, String message, String title) {
        showMessage(parent, message, title,
                JOptionPane.INFORMATION_MESSAGE, SUCCESS_COLOR);
    }

    public static void showError(
            Component parent, String message, String title) {
        showMessage(parent, message, title,
                JOptionPane.ERROR_MESSAGE, ERROR_COLOR);
    }

    public static void showWarning(
            Component parent, String message, String title) {
        showMessage(parent, message, title,
                JOptionPane.WARNING_MESSAGE, WARNING_COLOR);
    }

    public static void showInformation(
            Component parent, String message, String title) {
        showMessage(parent, message, title,
                JOptionPane.INFORMATION_MESSAGE, INFORMATION_COLOR);
    }

    private static void showMessage(
            Component parent,
            String message,
            String title,
            int messageType,
            Color color) {

        JOptionPane.showMessageDialog(
                parent,
                createStyledLabel(message, color),
                title,
                messageType
        );
    }
    
    public static int showConfirmationDialog(
            Component parent,
            Object message,
            String title,
            int optionType,
            int messageType) {

        return JOptionPane.showConfirmDialog(
                parent,
                styleMessage(message, CONFIRMATION_COLOR),
                title,
                optionType,
                messageType
        );
    }

    private static Object styleMessage(Object message, Color color) {
        if (message instanceof String) {
            return createStyledLabel((String) message, color);
        }

        if (message instanceof Object[]) {
            Object[] original = (Object[]) message;
            Object[] styled = new Object[original.length];

            for (int i = 0; i < original.length; i++) {
                styled[i] = styleMessage(original[i], color);
            }

            return styled;
        }

        return message;
    }

    private static JLabel createStyledLabel(String message, Color color) {
        String escaped = message
                .replace("&", "&amp;")
                .replace("<", "&lt;")
                .replace(">", "&gt;")
                .replace("\r\n", "\n")
                .replace("\n", "<br>");

        JLabel label = new JLabel(
                "<html><span style='color:"
                        + String.format("#%02X%02X%02X",
                                color.getRed(),
                                color.getGreen(),
                                color.getBlue())
                        + ";'>"
                        + escaped
                        + "</span></html>"
        );

        label.setForeground(color);
        
        return label;
    }
}


