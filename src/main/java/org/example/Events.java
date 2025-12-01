package org.example;

import gr.hua.dit.oop2.calendar.TimeService;
import gr.hua.dit.oop2.calendar.TimeTeller;

import java.awt.*;
import java.text.ParseException;
import java.text.SimpleDateFormat;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.LocalDateTime;

import java.util.*;
import java.util.Date;

import net.fortuna.ical4j.data.*;
import net.fortuna.ical4j.model.TimeZone;
import net.fortuna.ical4j.model.component.VToDo;
import net.fortuna.ical4j.model.component.VEvent;

import javax.swing.*;
import java.io.*;
import javax.swing.JOptionPane;

import javax.swing.JFrame;

public class Events {

    static TimeTeller timeTeller = TimeService.getTeller();
    static LocalDateTime time = timeTeller.now();

    // Variables and Array Lists that are
    // used in the following class

    private static ArrayList<VEvent> eventsList = new ArrayList<>(); //An arraylist with VEvents
    private static ArrayList<VToDo> taskList = new ArrayList<>(); //An arraylist with VToDos
    private static ArrayList<VEventOrTodo> eventsAndTasks = new ArrayList<>();
    private static final Set<String> notifiedEvents30 = new HashSet<>();
    private static final Set<String> notifiedEvents15 = new HashSet<>();

    public static ArrayList<VEvent> getEventsList() {
        return eventsList;
    }

    public static ArrayList<VToDo> getTaskList() {
        return taskList;
    }

    static JTextArea textArea = new JTextArea();

    // Shows Notification when the event or task
    public static void checkAndShowNotification() {
        // Gets current time
        LocalDateTime currentDateTime = timeTeller.now();

        // Checks all the events-tasks to see if they are approaching
        for (VEventOrTodo eventOrTask : eventsAndTasks) {
            LocalDateTime eventDateTime = eventOrTask.getDateTime();
            String eventSummary = eventOrTask.getSummary();

            // Checks if the event-task is approaching in 15 minutes
            if (!notifiedEvents15.contains(eventSummary) && eventDateTime.isAfter(currentDateTime) && eventDateTime.minusMinutes(15).isBefore(currentDateTime)) {
                String message = "Upcoming Event, Task or Appointment in the next 15 minutes: " + eventOrTask.getSummary();
                JOptionPane.showMessageDialog(null, message, "Notification", JOptionPane.INFORMATION_MESSAGE);
                notifiedEvents15.add(eventSummary);
            }

            // Checks if the event-task is approaching in 30 minutes
            if (!notifiedEvents30.contains(eventSummary) && eventDateTime.isAfter(currentDateTime) && eventDateTime.minusMinutes(30).isBefore(currentDateTime)) {
                String message = "Upcoming Event, Task or Appointment in the next 30 minutes: " + eventOrTask.getSummary();
                JOptionPane.showMessageDialog(null, message, "Notification", JOptionPane.INFORMATION_MESSAGE);
                notifiedEvents30.add(eventSummary);
            }
        }
    }

    // Uses VEventWrapper and VTodoWrapper to create ArrayLists
    public static void wrapEvents(String fileName) {

        // Reads VEVENT AND VTODO from given file
        ReadICal(fileName);

        // Creates ArrayList with events and appointments
        for (VEvent vevent : eventsList) {
            eventsAndTasks.add(new VEventWrapper(vevent));

        }

        // Creates ArrayList with tasks
        for (VToDo vtodo : taskList) {
            eventsAndTasks.add(new VTodoWrapper(vtodo));

        }
    }

    // Prints the events sorted by date
    public static Component printEventsSortedByDate(LocalDateTime endDate, String mode) {

        // Sorts eventsAndTasks based on DateTime using comparator
        Collections.sort(eventsAndTasks, Comparator.comparing(VEventOrTodo::getDateTime));

        // Sorts taskList based on DateTime using comparator
        Collections.sort(taskList, Comparator.comparing(Events::LDTConvertorForTasks));

        // Checks the specified mode for printing VEvents or VTodos
        if (mode.equals("day") || mode.equals("week") || mode.equals("month")
                || mode.equals("pastday") || mode.equals("pastweek") || mode.equals("pastmonth")) {
            for (VEventOrTodo vEventOrTodo : eventsAndTasks) {
                LocalDateTime eventOrTodoTime = vEventOrTodo.getDateTime();

                // Checks if the event or task is within the specified time range
                if (mode.equals("day") || mode.equals("week") || mode.equals("month")) {
                    if (eventOrTodoTime.isBefore(endDate) && eventOrTodoTime.isAfter(time)) {
                        textArea.append(vEventOrTodo.toString());
                        textArea.append("------------\n");

                    }
                } else if (mode.equals("pastday") || mode.equals("pastweek") || mode.equals("pastmonth")) {

                    if (eventOrTodoTime.isBefore(time) && eventOrTodoTime.isAfter(endDate)) {
                        textArea.append(vEventOrTodo.toString());
                        textArea.append("------------\n");
                    }
                }
            }
        } else if (mode.equals("todo")) {
            // Prints not expired uncompleted tasks
            for (VToDo vToDo : taskList) {
                if ((!vToDo.getStatus().get().getValue().equals("COMPLETED")) &&
                        LDTConvertorForTasks(vToDo).isAfter(endDate)) {

                    textArea.append(vToDo.toString());
                    textArea.append("------------\n");

                }
            }
        } else if (mode.equals("due")) {
            // Prints expired uncompleted tasks
            for (VToDo vToDo : taskList) {

                if ((!vToDo.getStatus().get().getValue().equals("COMPLETED")) &&
                        LDTConvertorForTasks(vToDo).isBefore(endDate)) {

                    textArea.append(vToDo.toString());
                    textArea.append("------------\n");
                }
            }

        } else {
            // Displays an error message for an unsupported mode
            JOptionPane.showMessageDialog(null, "Choice not accepted!!", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
            System.exit(1);
        }

        // Returns the JTextArea containing the formatted output of events or tasks
        return textArea;
    }


    public static void ReadICal(String icsname) {

        try {
            InputStream inputStream = new FileInputStream(icsname);
            CalendarBuilder builder = new CalendarBuilder();
            net.fortuna.ical4j.model.Calendar calendar = builder.build(inputStream);

            // Iterates through VEvent components and adds them to eventsList
            for (Object component : calendar.getComponents("VEVENT")) {

                VEvent event = (VEvent) component;
                addVEventToArrayList(event);
            }

            // Iterates through VTodo components and adds them to taskList
            for (Object component : calendar.getComponents("VTODO")) {

                VToDo toDo = (VToDo) component;
                addVToDoToArrayList(toDo);
            }

        } catch (IOException | ParserException e) {
            e.printStackTrace();
        }
    }

    public static void ShowEvents(String fileName, String CalendarShowOption) {


        LocalDateTime StartOrEndOfDate = null;


        if (CalendarShowOption.equals("day")) {  // Before the end of the day

            StartOrEndOfDate = LocalDateTime.of(time.getYear(), time.getMonthValue(), time.getDayOfMonth(),
                    23, 59, 59);

        } else if (CalendarShowOption.equals("week")) {  // Before the end of the week
            
            int endOfWeek = EndDayOfWeek(time.getDayOfWeek().getValue()+1);

            int daysToAdd = 7 - endOfWeek;
            int upcomingDate = time.getDayOfMonth() + daysToAdd;
            int endOfMonth = time.getMonth().maxLength();

            int new_month;
            if(upcomingDate > endOfMonth) {
                new_month = time.getMonth().getValue()+1;
            } else {
                new_month = time.getMonth().getValue();
            }

            StartOrEndOfDate = LocalDateTime.of(time.getYear(), new_month, endOfWeek,
                    23, 59, 59);
        } else if (CalendarShowOption.equals("month")) {  // Before the end of the month

            StartOrEndOfDate = LocalDateTime.of(time.getYear(), time.getMonth(), time.MAX.getDayOfMonth(),
                    23, 59, 59);
        } else if (CalendarShowOption.equals("pastday")) {  // From the start of the day until now

            StartOrEndOfDate = LocalDateTime.of(time.getYear(), time.getMonth(), time.getDayOfMonth(),
                    0, 0, 0);
        } else if (CalendarShowOption.equals("pastweek")) {  // From the start of the week until now

            int startDay = StartDayOfWeek(time.getDayOfWeek().getValue() + 1);
            // Handle case where week starts in previous month
            if (startDay < 1) {
                // Go to previous month
                LocalDateTime previousMonth = time.minusMonths(1);
                int daysInPreviousMonth = previousMonth.getMonth().maxLength();
                StartOrEndOfDate = LocalDateTime.of(previousMonth.getYear(), previousMonth.getMonth(), 
                        daysInPreviousMonth + startDay, 0, 0, 0);
            } else {
                StartOrEndOfDate = LocalDateTime.of(time.getYear(), time.getMonth(), startDay, 0, 0, 0);
            }
        } else if (CalendarShowOption.equals("pastmonth")) {  // From the start of the month until now

            StartOrEndOfDate = LocalDateTime.of(time.getYear(), time.getMonth(), 1,
                    0, 0, 0);
        } else if (CalendarShowOption.equals("todo")) {  // Tasks you have to do and are not expired

            StartOrEndOfDate = LocalDateTime.of(time.getYear(), time.getMonthValue(), time.getDayOfMonth(),
                    time.getHour(), time.getMinute(), time.getSecond());
        } else if (CalendarShowOption.equals("due")) {  // Tasks you have to do and are expired

            StartOrEndOfDate = LocalDateTime.of(time.getYear(), time.getMonthValue(), time.getDayOfMonth(),
                    time.getHour(), time.getMinute(), time.getSecond());
        } else {

            JOptionPane.showMessageDialog(null, "The option you chose is not correct!!", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
        }

        textArea.setText("");
        printEventsSortedByDate(StartOrEndOfDate, CalendarShowOption);


    }


    public static void addEvent(String filePath) {

        try {
            // Prompt the user for event details
            String summary = JOptionPane.showInputDialog("Enter event summary:");
            if(summary == null) {
                JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                return;
            }

            // Check if an event with the same name already exists
            boolean flag = true;
            for(VEvent event : eventsList) {
                if(event.getSummary().get().getValue().equals(summary)) {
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

                // Generate the appointment content
                String eventContent = generateEvent(summary, startDateStr, description);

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

                    // Insert the new event content into the iCalendar content

                    int endIndex = icsContent.indexOf("END:VCALENDAR");
                    if (endIndex != -1) {
                        icsContent.insert(endIndex, eventContent + "\n");
                    } else {
                        icsContent.append(eventContent);
                        icsContent.append("\n");
                    }

                    // Write the updated content back to the iCalendar file

                    BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
                    writer.write(icsContent.toString());
                    writer.close();

                    JOptionPane.showMessageDialog(null, "Event added successfully.");


                } catch (IOException e) {
                    e.printStackTrace();
                }

            } else {
                // Notify the user that an event with the same name already exists
                JOptionPane.showMessageDialog(null, "Event with this name already exists. Please try another name.", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
            }

        } catch (HeadlessException e) { // Handle headless exception
            throw new RuntimeException(e);
        }
    }

    // Method to update an existing event in the iCalendar file
    public static void updateEvent(String filePath, String eventName) {
       try {
           File file = new File(filePath);
           if (!file.exists()) { // Check if the file exists
               System.out.println("File does not exist.");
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

           // Find the event to be updated
           String summaryLine = "SUMMARY:" + eventName;
           int startIndex = icsContent.indexOf(summaryLine);
           if (startIndex != -1) {
               // Find the indexes of the beginning and end of the task
               int beginIndex = icsContent.lastIndexOf("BEGIN:VEVENT", startIndex);
               int endIndex = icsContent.indexOf("END:VEVENT", startIndex) + "END:VEVENT".length();

               // Prompt the user for new task details
               String newSummary = JOptionPane.showInputDialog("Enter new event summary:");

               if(newSummary == null) { // Handle the case when the user cancels the operation
                   JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                   return;
               }

               // Check if the new event name already exists
               boolean flag = true;
               for(VEvent event : eventsList) {
                   if(event.getSummary().get().getValue().equals(newSummary)) {
                       flag = false;
                   }
               }

               if(flag) {
                   // Prompt the user for new event details
                   String newStartDateStr = JOptionPane.showInputDialog("Enter new start date and time (yyyy-MM-dd HH:mm:ss):");
                   if(newStartDateStr == null) { // Handle the case when the user cancels the operation
                       JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                       return;
                   }
                   String newDescription = JOptionPane.showInputDialog("Enter new event description:");
                   if(newDescription == null) { // Handle the case when the user cancels the operation
                       JOptionPane.showMessageDialog(null, "Option Cancelled", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
                       return;
                   }

                   // Validate and parse the new due date

                   SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                   dateFormat.setLenient(false);

                   Date newStartDate;
                   try {
                       newStartDate = dateFormat.parse(newStartDateStr);
                   } catch (ParseException e) { // Handle the case of an invalid date format
                       JOptionPane.showMessageDialog(null, "Invalid date format. Please use yyyy-MM-dd HH:mm:ss");
                       return;
                   }

                   // Generate the updated event content
                   String updatedEventContent = generateEvent(newSummary, newStartDateStr, newDescription);

                   icsContent.replace(beginIndex, endIndex, updatedEventContent);

                   // Write the updated content back to the iCalendar file
                   BufferedWriter writer = new BufferedWriter(new FileWriter(filePath));
                   writer.write(icsContent.toString());
                   writer.close();

                   JOptionPane.showMessageDialog(null, "Event updated successfully.");

               } else {
                   // Notify the user that an event with the same name already exists
                   JOptionPane.showMessageDialog(null, "Event with this name already exists. Please try another name.", "Exit Confirmation", JOptionPane.INFORMATION_MESSAGE);
               }
           } else {
               // Notify the user that the task with the given name was not found
               JOptionPane.showMessageDialog(null, "Event with name " + eventName + " not found.");
           }

       } catch (IOException e) { // Handle IO exception
           e.printStackTrace();
       }
    }

    // Method to generate the iCalendar content for an event
    public static String generateEvent(String summary, String startDateStr, String description) {
        // Generate a unique identifier (UID) for the event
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

        // Format the due date in the required output format
        String dtStart = outputDateFormat.format(startDate);

        // Construct the event content
        StringBuilder event = new StringBuilder();
        event.append("BEGIN:VEVENT\n");
        event.append("UID:" + uid + "\n");
        event.append("DTSTAMP:" + dtStamp + "\n");
        event.append("DTSTART:" + dtStart + "\n");
        event.append("DESCRIPTION:" + description + "\n");
        event.append("SUMMARY:" + summary + "\n");
        event.append("END:VEVENT");

        return event.toString();
    }

    // Method to generate a Unique ID for the Events
    public static String generateUID() {
        return new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'").format(new Date()) + "-" + UUID.randomUUID() + "@example.com";
    }

    // Returns the current date and time in UTC format
    public static String getCurrentDateTimeInUTC() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMdd'T'HHmmss'Z'");
        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
        return sdf.format(new Date());
    }


    // Writes the basic iCalendar structure to the specified file
    public static void writeICalendarStructure(File file) throws IOException {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(file))) {
            writer.write("BEGIN:VCALENDAR\n");
            writer.write("VERSION:2.0\n");
            writer.write("CALSCALE:GREGORIAN\n");
            writer.write("PRODID:-//My Calendar//iCal4j 3.0//EN\n");
            writer.write("END:VCALENDAR\n");
        }

    }

    // Adds a VEvent to the eventsList Arraylist
    public static void addVEventToArrayList(VEvent vevent) {
        eventsList.add(vevent);
    }

    // Adds a VToDo to the taskList ArrayList
    public static void addVToDoToArrayList(VToDo vtodo) {
        taskList.add(vtodo);
    }

    public static LocalDateTime LDTConvertorForEvents(VEvent vEvent) {
        String dtStartString = vEvent.getDateTimeStart().get().getValue();

        // Check if the dtStartString's format is UTC and then parse it
        if (dtStartString.length() == "yyyyMMddTHHmmssZ".length()) {
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");
            return LocalDateTime.parse(dtStartString, dateTimeFormatter);
        }
        // Check if the dtStartString's format is a date-only format and then return it
        if (dtStartString.length() == "yyyyMMdd".length()) {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            LocalDate localDate = LocalDate.parse(dtStartString, dateFormatter);
            return localDate.atStartOfDay();
        }
        // Check if the dtStartString's format is date and time format and then parse it
        if (dtStartString.length() == "yyyyMMddTHHmmss".length()) {
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
            return LocalDateTime.parse(dtStartString, dateTimeFormatter);
        }
        // Throw exception for unsupported format
        throw new IllegalArgumentException("Unsupported date/time format: " + dtStartString);
    }

    public static LocalDateTime LDTConvertorForTasks(VToDo vToDo) {
        String dueDate = vToDo.getDateTimeDue().get().getValue();

        // Check if the dtStartString's format is UTC and then parse it
        if (dueDate.length() == "yyyyMMddTHHmmssZ".length()) {
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss'Z'");
            return LocalDateTime.parse(dueDate, dateTimeFormatter);
        }
        // Check if the dtStartString's format is a date-only format and then return it
        if (dueDate.length() == "yyyyMMdd".length()) {
            DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyyMMdd");
            LocalDate localDate = LocalDate.parse(dueDate, dateFormatter);
            return localDate.atStartOfDay();
        }
        // Check if the dtStartString's format is date and time format and then parse it
        if (dueDate.length() == "yyyyMMddTHHmmss".length()) {
            DateTimeFormatter dateTimeFormatter = DateTimeFormatter.ofPattern("yyyyMMdd'T'HHmmss");
            return LocalDateTime.parse(dueDate, dateTimeFormatter);
        }
        // Throw exception for unsupported format
        throw new IllegalArgumentException("Unsupported date/time format: " + dueDate);
    }

    // Calculates the end day of the week based on the provided day of the week
    // and returns the day of the month that the week ends
    public static int EndDayOfWeek(int dayOfWeek) {

        int daysToAdd = 7 - dayOfWeek;

        int upcomingDate = time.getDayOfMonth() + daysToAdd;
        int endOfMonth = time.getMonth().maxLength();

        if(upcomingDate > endOfMonth) {
            upcomingDate = upcomingDate - endOfMonth;
        }

        return upcomingDate;
    }

    // Calculates the start day of the week based on the provided day of the week
    // and returns the day of the month that the week starts
    public static int StartDayOfWeek(int dayOfWeek) {

        int daysToSubtract = (dayOfWeek == 1) ? 0 : dayOfWeek - 1;

        return time.getDayOfMonth() - daysToSubtract;
    }
}
