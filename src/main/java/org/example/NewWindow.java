package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;

import java.awt.*;

import static org.example.Events.textArea;

public class NewWindow {


    NewWindow(String fileName){

        // Constructor that takes a fileName as a parameter
        JFrame frame = new JFrame("Calendar Events");

        // Set the size and close operation for the JFrame
        frame.setSize(800, 600);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        frame.setLocationRelativeTo(null); // Center on screen

        // Make the text area uneditable
        textArea.setEditable(false);
        textArea.setFont(UIConstants.FONT_BODY);
        textArea.setBackground(Color.WHITE);
        textArea.setForeground(UIConstants.TEXT_PRIMARY);
        textArea.setMargin(new Insets(UIConstants.SPACING_SM, UIConstants.SPACING_SM, 
                                       UIConstants.SPACING_SM, UIConstants.SPACING_SM));
        textArea.setLineWrap(true);
        textArea.setWrapStyleWord(true);

        // Create modern filter selection dialog
        String[] options = {"Today", "This Week", "This Month", "Past Day", "Past Week", "Past Month", "To-Do Tasks", "Overdue Tasks"};
        String[] optionValues = {"day", "week", "month", "pastday", "pastweek", "pastmonth", "todo", "due"};
        
        int result = JOptionPane.showOptionDialog(
            null,
            "Select time range to view events:",
            "Filter Events",
            JOptionPane.DEFAULT_OPTION,
            JOptionPane.QUESTION_MESSAGE,
            null,
            options,
            options[0]
        );

        // Check if the user provided an option
        if(result >= 0 && result < optionValues.length) {
            String CalendarShowOption = optionValues[result];
            
            // Create a modern styled scroll pane
            JScrollPane scrollPane = new JScrollPane(textArea);
            scrollPane.setBorder(BorderFactory.createEmptyBorder());
            scrollPane.getVerticalScrollBar().setUnitIncrement(16);
            
            // Create header panel
            JPanel headerPanel = new JPanel(new BorderLayout());
            headerPanel.setBackground(UIConstants.PRIMARY);
            headerPanel.setBorder(new EmptyBorder(UIConstants.SPACING_SM, UIConstants.SPACING_MD,
                                                   UIConstants.SPACING_SM, UIConstants.SPACING_MD));
            
            JLabel headerLabel = new JLabel("Events - " + options[result]);
            headerLabel.setFont(UIConstants.FONT_HEADING);
            headerLabel.setForeground(Color.WHITE);
            headerPanel.add(headerLabel, BorderLayout.WEST);
            
            // Create main panel
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(UIConstants.BACKGROUND);
            mainPanel.add(headerPanel, BorderLayout.NORTH);
            mainPanel.add(scrollPane, BorderLayout.CENTER);
            
            frame.add(mainPanel);

            // Call the ShowEvents method from the Events class
            Events.ShowEvents(fileName, CalendarShowOption);

            // Set the JFrame to be visible
            frame.setVisible(true);
        }

    }
}
