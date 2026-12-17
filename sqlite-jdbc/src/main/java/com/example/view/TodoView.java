package com.example.view;

import com.example.model.Task;
import com.example.vm.TaskViewModel;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.input.MouseButton;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.sql.SQLException;

public class TodoView {
    private final TaskViewModel viewModel;

    public TodoView(TaskViewModel viewModel) {
        this.viewModel = viewModel;
    }

    public Scene createScene() {
        // Заголовок
        Label titleLabel = new Label("Список задач");
        titleLabel.setStyle("-fx-font-size: 18px; -fx-font-weight: bold; -fx-text-fill: #1e293b;");

        // Фильтр
        Label filterLabel = new Label("Фильтр:");
        filterLabel.setStyle("-fx-text-fill: #475569; -fx-font-size: 13px;");

        ComboBox<String> filterBox = new ComboBox<>();
        filterBox.getItems().addAll("Все", "Выполненные", "Невыполненные");
        filterBox.setValue("Все");
        filterBox.setStyle("-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #cbd5e1; -fx-background-color: white;");
        filterBox.setOnAction(e -> viewModel.setFilter(filterBox.getValue()));

        HBox topBar = new HBox(10, titleLabel, filterLabel, filterBox);
        topBar.setAlignment(Pos.CENTER_LEFT);

        // Список задач
        ListView<Task> listView = new ListView<>(viewModel.getFilteredTasks());
        VBox.setVgrow(listView, Priority.ALWAYS);
        listView.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-color: #e2e8f0; -fx-background-color: white;");

        listView.setCellFactory(param -> new ListCell<>() {
            @Override
            protected void updateItem(Task task, boolean empty) {
                super.updateItem(task, empty);
                if (empty || task == null) {
                    setText(null);
                    setStyle("-fx-background-color: transparent;");
                } else {
                    String statusText = task.isDone() ? "✓ Выполнено" : "○ Не выполнено";
                    setText(statusText + "  —  " + task.getName());

                    if (task.isDone()) {
                        setStyle("-fx-text-fill: #15803d; -fx-font-size: 13px; -fx-padding: 8 12; -fx-background-color: #f0fdf4;");
                    } else {
                        setStyle("-fx-text-fill: #b91c1c; -fx-font-size: 13px; -fx-padding: 8 12; -fx-background-color: #fef2f2;");
                    }
                }
            }
        });

        // Двойной клик по задаче меняет статус (обычный клик оставляет выделение для удаления)
        listView.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.getClickCount() == 2) {
                Task selected = listView.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    try {
                        viewModel.toggleDone(selected);
                        listView.getSelectionModel().clearSelection();
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                }
            }
        });

        Label hintLabel = new Label("Клик — выбрать задачу • Двойной клик — сменить статус");
        hintLabel.setStyle("-fx-text-fill: #64748b; -fx-font-size: 11px;");

        // Поле ввода и кнопки
        TextField input = new TextField();
        input.setPromptText("Введите задачу...");
        HBox.setHgrow(input, Priority.ALWAYS);
        input.setStyle("-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-color: #cbd5e1; -fx-padding: 7 10; -fx-background-color: white;");

        Button addBtn = new Button("Добавить");
        addBtn.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 7 14; -fx-cursor: hand;");
        addBtn.setOnAction(e -> {
            try {
                viewModel.addTask(input.getText());
                input.clear();
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
        });

        Button deleteBtn = new Button("Удалить");
        deleteBtn.setStyle("-fx-background-color: #ef4444; -fx-text-fill: white; -fx-font-weight: bold; -fx-background-radius: 6; -fx-padding: 7 14; -fx-cursor: hand;");
        deleteBtn.setOnAction(e -> {
            Task selected = listView.getSelectionModel().getSelectedItem();
            if (selected != null) {
                try {
                    viewModel.deleteTask(selected);
                    listView.getSelectionModel().clearSelection();
                } catch (SQLException ex) {
                    ex.printStackTrace();
                }
            }
        });

        HBox bottomBar = new HBox(10, input, addBtn, deleteBtn);
        bottomBar.setAlignment(Pos.CENTER);

        VBox root = new VBox(10, topBar, listView, hintLabel, bottomBar);
        root.setPadding(new Insets(14));
        root.setStyle("-fx-background-color: #f8fafc;");

        return new Scene(root, 520, 380);
    }
}