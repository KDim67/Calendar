package org.example;

import net.fortuna.ical4j.model.TimeZone;
import net.fortuna.ical4j.model.component.VToDo;

import javax.swing.*;
import java.awt.*;
import java.io.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.util.*;

public class Tasks extends Events {

    public static void addTask(String filePath) {  // Method to add a task to the .ics file
        try {
            // Prompt the user for task details
            String summary = JOptionPane.showInputDialog("Enter event summary:");
            if(summary == null) { // Handle the case when the user cancels the operation
                JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
            }

            // Check if a task with the same name already exists
            boolean flag = true;
            for(VToDo todo : getTaskList()) {
                if(todo.getSummary().get().getValue().equals(summary)) {
                    flag = false;
                }
            }

            if(flag) {
                // Prompt the user for task details
                String startDateStr = JOptionPane.showInputDialog("Enter start date and time (yyyy-MM-dd HH:mm:ss):");
                if(startDateStr == null) { // Handle the case when the user cancels the operation
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                String description = JOptionPane.showInputDialog("Enter event description:");
                if(description == null) { // Handle the case when the user cancels the operation
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                String status = JOptionPane.showInputDialog("Status of the task (NEEDS-ACTION/COMPLETED/CANCELLED):");
                if(!status.equals("NEEDS-ACTION") && !status.equals("COMPLETED") && !status.equals("CANCELLED")) {
                    // Handle the case when the user provides wrong status
                    JOptionPane.showMessageDialog(null, "Option is not correct", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                } else if(status == null) {
                    // Handle the case when the user cancels the operation
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // Validate and parse the start date
                SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                dateFormat.setLenient(false);

                Date startDate;
            try {
                startDate = dateFormat.parse(startDateStr);
            } catch (ParseException e) { // Handle the case of an invalid date format
                JOptionPane.showMessageDialog(null, "Invalid date format. Please use yyyy-MM-dd HH:mm:ss");
                return;
            }

                // Generate the task content
                String taskContent = generateTask(summary, startDateStr, description, status);

            try {
                // Read existing content from the iCalendar file
                File file = new File(filePath);

                if (!file.exists()) { // Create a new file and write the iCalendar structure if the file doesn't exist
                    file.createNewFile();
                    writeICalendarStructure(file);
                }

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
                    icsContent.insert(endIndex, taskContent + "\n");
                } else {
                    icsContent.append(taskContent);
                    icsContent.append("\n");
                }

                // Write the updated content back to the iCalendar file

                BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
                writer.write(icsContent.toString());
                writer.close();

                JOptionPane.showMessageDialog(null, "Task added successfully.");

            } catch (IOException e) { // Handle IO exception
                e.printStackTrace();
            }
        } else {
            // Notify the user that a task with the same name already exists
            JOptionPane.showMessageDialog(null, "Task with this name already exists. Please try another name.", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
        }
        } catch  (HeadlessException e) { // Handle headless exception
            throw new RuntimeException(e);
        }
    }

    // Method to update an existing task in the iCalendar file
    public static void updateTask(String filePath, String taskName) {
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

            // Find the task to be updated
            String summaryLine = "SUMMARY:" + taskName;
            int startIndex = icsContent.indexOf(summaryLine);
            if (startIndex != -1) {
                // Find the indexes of the beginning and end of the task
                int beginIndex = icsContent.lastIndexOf("BEGIN:VTODO", startIndex);
                int endIndex = icsContent.indexOf("END:VTODO", startIndex) + "END:VTODO".length();

                // Prompt the user for new task details
                String newSummary = JOptionPane.showInputDialog("Enter new task summary:");

                if(newSummary == null) { // Handle the case when the user cancels the operation
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // Check if the new task name already exists
                boolean flag = true;
                for(VToDo task : getTaskList()) {
                    if(task.getSummary().get().getValue().equals(newSummary)) {
                        flag = false;
                    }
                }

                if(flag) {
                    // Prompt the user for new task details
                    String newDueDateStr = JOptionPane.showInputDialog("Enter new due date and time (yyyy-MM-dd HH:mm:ss):");
                    if(newDueDateStr == null) { // Handle the case when the user cancels the operation
                        JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                    String newDescription = JOptionPane.showInputDialog("Enter new task description:");
                    if(newDescription == null) { // Handle the case when the user cancels the operation
                        JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }

                    // Validate and parse the new due date
                    SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                    dateFormat.setLenient(false);

                    Date newDueDate;
                    try {
                        newDueDate = dateFormat.parse(newDueDateStr);
                    } catch (ParseException e) { // Handle the case of an invalid date format
                        JOptionPane.showMessageDialog(null, "Invalid date format. Please use yyyy-MM-dd HH:mm:ss");
                        return;
                    }

                    // Generate the updated task content
                    String updatedTaskContent = generateTask(newSummary, newDueDateStr, newDescription, getStatusFromICS(icsContent.toString(), startIndex));

                    // Replace the old task content with the updated task content
                    icsContent.replace(beginIndex, endIndex, updatedTaskContent);

                    // Write the updated content back to the iCalendar file
                    BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
                    writer.write(icsContent.toString());
                    writer.close();

                    JOptionPane.showMessageDialog(null, "Task updated successfully.");
                } else { // Notify the user that a task with the same name already exists
                    JOptionPane.showMessageDialog(null, "Task with this name already exists. Please try another name.", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                }
            } else {
                // Notify the user that the task with the given name was not found
                JOptionPane.showMessageDialog(null, "Task with name " + taskName + " not found.");
            }

        } catch (IOException e) { // Handle IO exception
            e.printStackTrace();
        }
    }

    // Method to get the status of a task from iCalendar content
    private static String getStatusFromICS(String icsContent, int startIndex) {
        int beginIndex = icsContent.lastIndexOf("BEGIN:VTODO", startIndex);
        int endIndex = icsContent.indexOf("END:VTODO", startIndex) + "END:VTODO".length();

        // Find the index of the STATUS property
        int statusIndex = icsContent.indexOf("STATUS:", beginIndex);

        if (statusIndex != -1 && statusIndex < endIndex) {
            // Find the end of the line after the STATUS property
            int endOfLineIndex = icsContent.indexOf("\n", statusIndex);

            if (endOfLineIndex != -1 && endOfLineIndex < endIndex) {
                // Extract and return the status value
                return icsContent.substring(statusIndex + "STATUS:".length(), endOfLineIndex).trim();
            }
        }
        // Return a default value if the STATUS property is not found
        return "UNKNOWN_STATUS";
    }


    // Method to update the status of a task in the iCalendar file
    public static void updateTaskStatus(String filePath, String taskName) {
        try {
            // Check if the file exists
            File file = new File(filePath);
            if (!file.exists()) {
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

            // Find the task to update the status
            String summaryLine = "SUMMARY:" + taskName;
            int startIndex = icsContent.indexOf(summaryLine);
            if (startIndex != -1) {
                // Find the indexes of the beginning and end of the task
                int beginIndex = icsContent.lastIndexOf("BEGIN:VTODO", startIndex);
                int endIndex = icsContent.indexOf("END:VTODO", startIndex) + "END:VTODO".length();

                // Find the index of the STATUS property
                int statusIndex = icsContent.indexOf("STATUS:", beginIndex);
                // Find the end of the line after the STATUS property
                int endOfLineIndex = icsContent.indexOf("\n", statusIndex);

                // Prompt the user for the new status
                String newStatus = JOptionPane.showInputDialog("Enter new status for the task (NEEDS-ACTION/COMPLETED/CANCELLED):");
                if(!newStatus.equals("NEEDS-ACTION") && !newStatus.equals("COMPLETED") && !newStatus.equals("CANCELLED")) { // Handle the case when the user provides wrong status
                    JOptionPane.showMessageDialog(null, "Option is not correct", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }
                if(newStatus == null) { // Handle the case when the user cancels the operation
                    JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                    return;
                }

                // Update the status in the iCalendar content
                icsContent.replace(statusIndex, endOfLineIndex + 1, "STATUS:" + newStatus + "\n");

                // Write the updated content back to the iCalendar file
                BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
                writer.write(icsContent.toString());
                writer.close();

                JOptionPane.showMessageDialog(null, "Task status updated successfully.");

            } else { // Notify the user that the task with the given name was not found
                JOptionPane.showMessageDialog(null, "Task with name " + taskName + " not found.");
            }

        } catch (IOException e) { // Handle IO exception
            e.printStackTrace();
        }
    }



    // Method to generate the iCalendar content for a task
    public static String generateTask(String summary, String dueString, String description, String status) {
        // Generate a unique identifier (UID) for the task
        String uid = generateUID();
        // Get the current date and time in UTC
        String dtStamp = getCurrentDateTimeInUTC();

        // Define a regular expression for validating the date format
        String dateFormatRegex = "\\d{4}-\\d{2}-\\d{2} \\d{2}:\\d{2}:\\d{2}";

        // Validate the due date format
        if (!dueString.matches(dateFormatRegex)) { // Handle the case of an invalid date format
            JOptionPane.showMessageDialog(null, "Invalid date format. Please use yyyy-MM-dd HH:mm:ss", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
            // Terminate the program
            System.exit(1);
        }

        // Create date formatters for input and output date formats
        SimpleDateFormat inputDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
        inputDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        SimpleDateFormat outputDateFormat = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'");
        outputDateFormat.setTimeZone(TimeZone.getTimeZone("UTC"));

        // Parse the due date from the input string
        Date dueDate = null;
        try {
            dueDate = inputDateFormat.parse(dueString);
        } catch (ParseException e) {
            // Handle parsing exception
            throw new RuntimeException(e);
        }

        // Format the due date in the required output format
        String taskDue = outputDateFormat.format(dueDate);

        // Construct the task content
        StringBuilder task = new StringBuilder();
        task.append("BEGIN:VTODO\n");
        task.append("UID:" + uid + "\n");
        task.append("DTSTAMP:" + dtStamp + "\n");
        task.append("DUE:" + taskDue + "\n");
        task.append("STATUS:" + status + "\n");
        task.append("DESCRIPTION:" + description + "\n");
        task.append("SUMMARY:" + summary + "\n");
        task.append("END:VTODO");

        return task.toString();
    }
}
