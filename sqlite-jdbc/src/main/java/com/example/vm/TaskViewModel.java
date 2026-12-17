package com.example.vm;

import com.example.model.Task;
import com.example.model.TaskDatabase;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;

import java.sql.SQLException;

public class TaskViewModel {
    private final TaskDatabase db;
    private final ObservableList<Task> allTasks = FXCollections.observableArrayList();
    private final FilteredList<Task> filteredTasks = new FilteredList<>(allTasks, t -> true);
    private String currentFilter = "Все";

    public TaskViewModel() throws SQLException {
        this.db = new TaskDatabase();
        loadTasks();
    }

    public FilteredList<Task> getFilteredTasks() {
        return filteredTasks;
    }

    public void setFilter(String filter) {
        this.currentFilter = filter;
        applyFilter();
    }

    private void applyFilter() {
        filteredTasks.setPredicate(task -> {
            if ("Выполненные".equals(currentFilter)) return task.isDone();
            if ("Невыполненные".equals(currentFilter)) return !task.isDone();
            return true;
        });
    }

    public void addTask(String name) throws SQLException {
        if (name == null || name.trim().isEmpty()) return;
        db.addTask(name.trim());
        loadTasks();
    }

    public void deleteTask(Task task) throws SQLException {
        if (task == null) return;
        db.deleteTask(task.getId());
        loadTasks();
    }

    public void toggleDone(Task task) throws SQLException {
        if (task == null) return;
        boolean newStatus = !task.isDone();
        db.updateTaskStatus(task.getId(), newStatus);
        loadTasks();
    }

    private void loadTasks() throws SQLException {
        allTasks.setAll(db.getAllTasks());
        applyFilter();
    }
}