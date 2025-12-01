package org.example;

import javax.swing.*;

public class CalendarApp extends JPanel {


    public static void main(String[] args) {

        SwingUtilities.invokeLater(WindowApp::new);
        WindowApp.startReminder(); // Calls the method

    }
}
