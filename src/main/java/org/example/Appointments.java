package org.example;

import java.awt.*;
import java.io.*;

import java.text.ParseException;
import java.text.SimpleDateFormat;

import java.time.LocalDateTime;

import java.util.*;

import net.fortuna.ical4j.model.TimeZone;
import net.fortuna.ical4j.model.component.VEvent;

import javax.swing.*;

public class Appointments extends Events {

    public static void addAppointments(String filePath) { // Method to add an appointment to the .ics file
        try {
            // Prompt the user for appointment details
            String summary = JOptionPane.showInputDialog("Enter event summary:");
            if(summary == null) {
                JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Check if an appointment with the same name already exists
            boolean flag = true;
            for(VEvent appointment : getEventsList()) {
                if(appointment.getSummary().get().getValue().equals(summary)) {
                    flag = false;
                }
            }

            if(flag) {
                // Get start and end dates and other details
                String startDateStr = JOptionPane.showInputDialog("Enter start date and time (yyyy-MM-dd HH:mm:ss):");
                if(startDateStr == null) { // Handle the case when the user cancels the operation
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                String endDateStr = JOptionPane.showInputDialog("Enter end date and time (yyyy-MM-dd HH:mm:ss):");
                if(endDateStr == null) { // Handle the case when the user cancels the operation
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                String description = JOptionPane.showInputDialog("Enter event description:");
                if(description == null) { // Handle the case when the user cancels the operation
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // Parse dates and generate appointment content
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                dateFormat.setLenient(false);

                Date startDate;
                try {
                    startDate = dateFormat.parse(startDateStr);
                } catch (ParseException e) {
                    JOptionPane.showMessageDialog(null, "Invalid date format. Please use yyyy-MM-dd HH:mm:ss");
                    return;
                }

                // Generate appointment content and add it to the .ics file
                String appointmentContent = generateAppointment(summary, startDateStr, endDateStr, description);

                try {
                    // Check if the file exists
                    File file = new File(filePath);
                    if (!file.exists()) {
                        file.createNewFile();
                        writeICalendarStructure(file);
                    }

                    // Read existing .ics content
                    StringBuilder icsContent = new StringBuilder();
                    BufferedReader reader = new BufferedReader(new FileReader(filePath));
                    String line;
                    while ((line = reader.readLine()) != null) {
                        icsContent.append(line).append("\n");
                    }
                    reader.close();

                    // Insert the new task content into the iCalendar content

                    int endIndex = icsContent.indexOf("END:VCALENDAR");
                    if (endIndex != -1) {
                        icsContent.insert(endIndex, appointmentContent + "\n");
                    } else {
                        icsContent.append(appointmentContent);
                        icsContent.append("\n");
                    }

                    // Write the updated content back to the iCalendar file

                    BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
                    writer.write(icsContent.toString());
                    writer.close();

                    JOptionPane.showMessageDialog(null, "Appointment added successfully.");

                } catch (IOException e) { // Handle IO exception
                    e.printStackTrace();
                }
            } else {
                // Notify the user that an appointment with the same name already exists
                JOptionPane.showMessageDialog(null, "Appointment with this name already exists. Please try another name.", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
            }
        } catch  (HeadlessException e) { // Handle headless exception
            throw new RuntimeException(e);
        }
    }

    // Method to update an existing appointment in the iCalendar file
    public static void updateAppointment(String filePath, String appointmentName) {
        try {
            File file = new File(filePath);
            if (!file.exists()) { // Check if the file exists
                JOptionPane.showMessageDialog(null, "File does not exist.", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Read existing content from the iCalendar file
            StringBuilder icsContent = new StringBuilder();
            BufferedReader reader = new BufferedReader(new FileReader(file));
            String line;
            while ((line = reader.readLine()) != null) {
                icsContent.append(line).append("\n");
            }
            reader.close();

            // Find the appointment to be updated
            String summaryLine = "SUMMARY:" + appointmentName;
            int startIndex = icsContent.indexOf(summaryLine);
            if (startIndex != -1) {
                // Find the indexes of the beginning and end of the appointment
                int beginIndex = icsContent.lastIndexOf("BEGIN:VEVENT", startIndex);
                int endIndex = icsContent.indexOf("END:VEVENT", startIndex) + "END:VEVENT".length();

                // Prompt the user for new appointment details
                String newSummary = JOptionPane.showInputDialog("Enter new event summary:");
                if(newSummary == null) {
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // Check if the new task name already exists
                boolean flag = true;
                for(VEvent appointment : getEventsList()) {
                    if(appointment.getSummary().get().getValue().equals(newSummary)) {
                        flag = false;
                    }
                }

                if(flag) {
                    // Prompt the user for new task details
                    String newStartDateStr = JOptionPane.showInputDialog("Enter new start date and time (yyyy-MM-dd HH:mm:ss):");
                    if(newStartDateStr == null) {
                        JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    String newEndDateStr = JOptionPane.showInputDialog("Enter end date and time (yyyy-MM-dd HH:mm:ss):");
                    if(newEndDateStr == null) {
                        JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    String newDescription = JOptionPane.showInputDialog("Enter new event description:");
                    if(newDescription == null) {
                        JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    // Validate and parse the new due date
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    dateFormat.setLenient(false);

                    Date newStartDate;
                    try {
                        newStartDate = dateFormat.parse(newStartDateStr);
                    } catch (ParseException e) {
                        JOptionPane.showMessageDialog(null, "Invalid date format. Please use yyyy-MM-dd HH:mm:ss");
                        return;
                    }

                    // Generate the updated appointment content
                    String updatedAppointmentContent = generateAppointment(newSummary, newStartDateStr, newEndDateStr, newDescription);

                    // Replace the old appointment content with the updated task content
                    icsContent.replace(beginIndex, endIndex, updatedAppointmentContent);

                    // Write the updated content back to the iCalendar file
                    BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
                    writer.write(icsContent.toString());
                    writer.close();

                    JOptionPane.showMessageDialog(null, "Appointment updated successfully.");
                } else { // Notify the user that an appointment with the same name already exists
                    JOptionPane.showMessageDialog(null, "Appointment with this name already exists. Please try another name.", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);

                }
            } else {
                // Notify the user that the appointment with the given name was not found
                JOptionPane.showMessageDialog(null, "Event with name " + appointmentName + " not found.");
            }

        } catch (IOException e) { // Handle IO exception
            e.printStackTrace();
        }
    }

    // Method to generate the iCalendar content for an appointment
    public static String generateAppointment(String summary, String startDateStr, String endDateStr, String description) {
        // Generate a unique identifier (UID) for the appointment
        String uid = generateUID();
        // Get the current date and time in UTC
        String dtStamp = getCurrentDateTimeInUTC();

        // Define a regular expression for validating the date format
        String dateFormatRegex = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}";

        // Validate the start date format
        if (!startDateStr.matches(dateFormatRegex)) { // Handle the case of an invalid date format
            JOptionPane.showMessageDialog(null, "Invalid date format. Please use yyyy-MM-dd HH:mm:ss", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
            // Terminate the program
            System.exit(1);
        }

        // Validate the end date format
        if (!endDateStr.matches(dateFormatRegex)) {
            JOptionPane.showMessageDialog(null, "Invalid date format. Please use yyyy-MM-dd HH:mm:ss", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
            // Terminate the program
            System.exit(1);
        }

        // Create date formatters for input and output date formats
        SimpleDateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        inputDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        SimpleDateFormat outputDateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'");
        outputDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        // Parse the start date from the input string
        Date startDate = null;
        try {
            startDate = inputDateFormat.parse(startDateStr);
        } catch (ParseException e) {
            // Handle parsing exception
            throw new RuntimeException(e);
        }

        // Format the start date in the required output format
        String dtStart = outputDateFormat.format(startDate);

        // Parse the start date from the input string
        Date endDate = null;
        try {
            endDate = inputDateFormat.parse(endDateStr);
        } catch (ParseException e) {
            // Handle parsing exception
            throw new RuntimeException(e);
        }

        // Format the end date in the required output format
        String dtEnd = outputDateFormat.format(endDate);

        // Construct the task content
        StringBuilder event = new StringBuilder();
        event.append("BEGIN:VEVENT\n");
        event.append("UID:" + uid + "\n");
        event.append("DTSTAMP:" + dtStamp + "\n");
        event.append("DTSTART:" + dtStart + "\n");
        event.append("DTEND:" + dtEnd + "\n");
        event.append("DESCRIPTION:" + description + "\n");
        event.append("SUMMARY:" + summary + "\n");
        event.append("END:VEVENT");

        return event.toString();
    }
}
