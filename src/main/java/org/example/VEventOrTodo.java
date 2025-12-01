package org.example;

import java.time.LocalDateTime;

public interface VEventOrTodo  {
    // Method to get the date and time associated with the event or task
    LocalDateTime getDateTime();

    // Method to get the summary (title) of the event or task
    String getSummary();
}