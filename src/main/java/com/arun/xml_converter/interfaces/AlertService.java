package com.arun.xml_converter.interfaces;

/**
 * Interface for alert dialog operations
 * Follows Dependency Inversion Principle by providing abstraction for UI alerts
 */
public interface AlertService {

    /**
     * Show error alert dialog
     *
     * @param title   The title of the alert dialog
     * @param message The error message to display
     */
    void showErrorAlert(String title, String message);

    /**
     * Show warning alert dialog
     *
     * @param title   The title of the alert dialog
     * @param message The warning message to display
     */
    void showWarningAlert(String title, String message);

    /**
     * Show information alert dialog
     *
     * @param title   The title of the alert dialog
     * @param message The information message to display
     */
    void showInfoAlert(String title, String message);

    /**
     * Show confirmation alert dialog
     *
     * @param title   The title of the alert dialog
     * @param message The confirmation message to display
     * @return true if user confirmed, false otherwise
     */
    boolean showConfirmationAlert(String title, String message);
}
