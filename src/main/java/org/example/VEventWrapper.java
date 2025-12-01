package org.example;

import net.fortuna.ical4j.model.component.VEvent;

import javax.swing.*;
import java.time.LocalDateTime;

import static org.example.Events.LDTConvertorForEvents;

// Implementation of the VEventOrTodo interface for VEvent
public class VEventWrapper implements VEventOrTodo {
    private VEvent vEvent;

    // Constructor that takes a VEvent instance to be wrapped
    public VEventWrapper(VEvent vEvent) {
        this.vEvent = vEvent;
    }

    // Implementation of the getDateTime method from the VEventOrTodo interface
    @Override
    public LocalDateTime getDateTime() {
        // Call the LDTConvertorForEvents method to convert the VEvent's date to LocalDateTime
        return LDTConvertorForEvents(vEvent);
    }

    // Implementation of the toString method
    @Override
    public String toString() {
        // Return the string representation of the wrapped VEvent
        return vEvent.toString();
    }

    // Implementation of the getSummary method from the VEventOrTodo interface
    @Override
    public String getSummary() {
        // Return the summary of the wrapped VEvent
        return "" + vEvent.getSummary().get();
    }
}