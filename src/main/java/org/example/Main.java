package org.example;

import javax.swing.SwingUtilities;

/**
 * Main entry for the Scientific Calculator application.
 */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(CalculatorApp::createAndShowGUI);
    }
}