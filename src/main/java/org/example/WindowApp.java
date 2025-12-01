package org.example;

import javax.swing.*;
import javax.swing.filechooser.FileSystemView;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.*;
import java.time.LocalDateTime;
import java.util.TimerTask;
import java.util.Timer;


// Main class for the Calendar Application window
public class WindowApp extends JFrame implements ActionListener{

    ModernButton button, button1, button2, button3;

    JLabel titleLabel;

    private static final long REMINDER_INTERVAL = 20000;

    private String currentFileName = null;


    public void fileChooser() { // Method to choose an .ics file using a file chooser dialog
        // Set the text for the file chooser save button
        UIManager.put("FileChooser.saveButtonText", "Load");
        // Create a file chooser with the default file system view
        JFileChooser fileChoice = new JFileChooser(FileSystemView.getFileSystemView());
        fileChoice.setCurrentDirectory(new File("."));
        fileChoice.setFileSelectionMode(JFileChooser.FILES_AND_DIRECTORIES);
        fileChoice.setDialogTitle("Choose an .ics file");
        fileChoice.setApproveButtonToolTipText("Load file");
        int option = fileChoice.showSaveDialog(null);

        // If the user selected a file and clicked the "Load" button
        if(fileChoice.getSelectedFile() != null && option == JFileChooser.APPROVE_OPTION) {
            // Get the selected file
            File currentFile = fileChoice.getSelectedFile();
            // Get the name of the selected file
            currentFileName = currentFile.getName();

            // If the selected file does not exist, it's a new ics file, so add the first event
            if(!currentFile.exists()) {
                JOptionPane.showMessageDialog(null, "This is a new .ics file. \nTherefore, you need to add your first event.", "New .ics file created", JOptionPane.INFORMATION_MESSAGE);

                // Add the first event to the new file
                Events.addEvent(currentFileName);
            }

        } else {
            // If there was an error loading the file or the user canceled the operation, show a message and exit
            JOptionPane.showMessageDialog(null, "Error loading file", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
            System.exit(0);

        }

    }


    // Method to start the reminder timer
    public static void startReminder() {
        Timer timer = new Timer();
        timer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                Events.checkAndShowNotification();

            }
        }, 0, REMINDER_INTERVAL);
    }


    WindowApp() {
        fileChooser();
        Events.wrapEvents(currentFileName);

        ImageIcon image = new ImageIcon("calendaricon.png");
        Image img = Toolkit.getDefaultToolkit().getImage("Clouds_Wallpaper.png");
        this.setIconImage(image.getImage());

        // Create modern styled buttons
        button = new ModernButton("ADD EVENT", ModernButton.ButtonStyle.PRIMARY);
        button.addActionListener(this);

        button1 = new ModernButton("SHOW EVENTS", ModernButton.ButtonStyle.SECONDARY);
        button1.addActionListener(this);

        button2 = new ModernButton("UPDATE EVENT", ModernButton.ButtonStyle.SUCCESS);
        button2.addActionListener(this);

        button3 = new ModernButton("UPDATE STATUS", ModernButton.ButtonStyle.WARNING);
        button3.addActionListener(this);

        // Create title label
        titleLabel = new JLabel("Calendar Application");
        titleLabel.setFont(UIConstants.FONT_TITLE);
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);

        // Set up the main window properties
        this.setTitle("Calendar App");
        this.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        this.setSize(1300, 700);
        this.setLocationRelativeTo(null); // Center on screen
        
        // Create main content panel with background image
        JPanel contentPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Draw background image
                g2d.drawImage(img, 0, 0, getWidth(), getHeight(), this);
                
                // Draw semi-transparent overlay for better readability
                g2d.setColor(new Color(0, 0, 0, 100));
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        contentPanel.setLayout(new GridBagLayout());
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(UIConstants.SPACING_SM, UIConstants.SPACING_SM, 
                                UIConstants.SPACING_SM, UIConstants.SPACING_SM);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Add title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(UIConstants.SPACING_XL, 0, UIConstants.SPACING_LG, 0);
        contentPanel.add(titleLabel, gbc);
        
        // Create a card panel for buttons
        JPanel buttonCard = new JPanel();
        buttonCard.setLayout(new GridBagLayout());
        buttonCard.setBackground(new Color(255, 255, 255, 240));
        buttonCard.setBorder(BorderFactory.createEmptyBorder(
            UIConstants.SPACING_LG, UIConstants.SPACING_LG,
            UIConstants.SPACING_LG, UIConstants.SPACING_LG
        ));
        
        GridBagConstraints cardGbc = new GridBagConstraints();
        cardGbc.insets = new Insets(UIConstants.SPACING_SM, UIConstants.SPACING_SM,
                                     UIConstants.SPACING_SM, UIConstants.SPACING_SM);
        cardGbc.fill = GridBagConstraints.HORIZONTAL;
        cardGbc.gridx = 0;
        
        // Add buttons to card
        cardGbc.gridy = 0;
        cardGbc.gridwidth = 2;
        JLabel subtitle = new JLabel("Manage your calendar");
        subtitle.setFont(UIConstants.FONT_BODY);
        subtitle.setForeground(UIConstants.TEXT_SECONDARY);
        subtitle.setHorizontalAlignment(SwingConstants.CENTER);
        buttonCard.add(subtitle, cardGbc);
        
        cardGbc.gridwidth = 1;
        cardGbc.gridy = 1;
        cardGbc.gridx = 0;
        buttonCard.add(button, cardGbc);
        
        cardGbc.gridx = 1;
        buttonCard.add(button1, cardGbc);
        
        cardGbc.gridy = 2;
        cardGbc.gridx = 0;
        buttonCard.add(button2, cardGbc);
        
        cardGbc.gridx = 1;
        buttonCard.add(button3, cardGbc);
        
        // Add card to main panel
        gbc.gridy = 1;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, UIConstants.SPACING_XL, UIConstants.SPACING_XL, UIConstants.SPACING_XL);
        contentPanel.add(buttonCard, gbc);
        
        this.setContentPane(contentPanel);
        this.setVisible(true);
    }

    // ActionListener method for handling button clicks
    @Override
    public void actionPerformed(ActionEvent e) {
        String fileName = currentFileName;

        // If the source of the event is the "ADD EVENT" button
        if(e.getSource()==button){

            // A simple flag for the use of the while
            boolean flag = true;

            while(flag) {
                // Gets the choice of the user for event type
                String x = JOptionPane.showInputDialog("Enter event type (EVENT, APPOINTMENT, TASK):");
                if(x == null) {
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // Simple if-else_if-else for the option of the user
                if (x.equals("EVENT")) {
                    Events.addEvent(fileName);

                } else if (x.equals("APPOINTMENT")) {
                    Appointments.addAppointments(fileName);

                } else if (x.equals("TASK")) {
                    Tasks.addTask(fileName);

                } else {
                    // For the wrong inputs the user gives for the add of the event type
                    JOptionPane.showMessageDialog(null, "Choice not accepted!!", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    System.exit(1);
                }

                // For the user to exit the option menu and the while
                String option = JOptionPane.showInputDialog("Do you want another event? (y/n)");
                if(option == null) {
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                if (option.equals("n")) {
                    flag = false;
                    return;
                } else if((!option.equals("n")) && (!option.equals("y"))) {
                    JOptionPane.showMessageDialog(null, "Wrong input for the exit option!!", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);

                    System.exit(1);
                }

            }
        }

        // If the source of the event is the "SHOW EVENTS" button
        if (e.getSource()==button1) {
            // Open a new window to show events
            NewWindow showWindow = new NewWindow(fileName);
        }

        // If the source of the event is the "UPDATE EVENT" button
        if (e.getSource()==button2) {
            // Get the type of event the user wants to update
            String updateChoice = JOptionPane.showInputDialog("Enter event type you want " +
                    "to update(EVENT, APPOINTMENT, TASK):");
            if(updateChoice == null) {
                JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
            return;
            }


            if (updateChoice.equals("EVENT")) {
                // Get the event name to search for updating
                String eventName = JOptionPane.showInputDialog("Enter event name you want to search");
                if(eventName == null) {
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                // Update the event
                Events.updateEvent(fileName, eventName);

            } else if (updateChoice.equals("APPOINTMENT")) {
                // Get the appointment name to search for updating
                String appointmentName = JOptionPane.showInputDialog("Enter appointment name you want to search");
                if(appointmentName == null) {
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                // Update the appointment
                Appointments.updateAppointment(fileName, appointmentName);

            } else if (updateChoice.equals("TASK")) {
                // Get the task name to search for updating
                String taskName = JOptionPane.showInputDialog("Enter task name you want to search");
                if(taskName == null) {
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                // Update the task
                Tasks.updateTask(fileName, taskName);

            } else {
                // For the wrong inputs the user gives for the add of the event type
                JOptionPane.showMessageDialog(null, "Choice not accepted.", "Invalid Choice", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

        }

        // If the source of the event is the "UPDATE STATUS" button
        if (e.getSource()==button3) {
            // Get the task name to search for updating status
            String taskName = JOptionPane.showInputDialog("Enter task name you want to search");
            if(taskName == null) {
                JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                return;
            }
            // Update the task status
            Tasks.updateTaskStatus(fileName,taskName);
        }
    }
}