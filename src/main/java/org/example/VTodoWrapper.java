package org.example;

import net.fortuna.ical4j.model.component.VToDo;

import javax.swing.*;
import java.time.LocalDateTime;

import static org.example.Events.LDTConvertorForTasks;

// Implementation of the VEventOrTodo interface for VToDo
public class VTodoWrapper implements VEventOrTodo {
    private VToDo vTodo;

    // Constructor that takes a VToDo instance to be wrapped
    public VTodoWrapper(VToDo vTodo) {
        this.vTodo = vTodo;
    }

    // Implementation of the getDateTime method from the VEventOrTodo interface
    @Override
    public LocalDateTime getDateTime() {
        // Call the LDTConvertorForTasks method to convert the VToDo's date to LocalDateTime
        return LDTConvertorForTasks(vTodo);
    }

    // Implementation of the toString method
    @Override
    public String toString() {
        // Return the string representation of the wrapped VToDo
        return vTodo.toString();
    }

    // Implementation of the getSummary method from the VEventOrTodo interface
    @Override
    public String getSummary() {
        // Return the summary of the wrapped VToDo
        return "" + vTodo.getSummary().get();
    }
}