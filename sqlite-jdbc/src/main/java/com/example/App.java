package com.example;

import com.example.view.TodoView;
import com.example.vm.TaskViewModel;
import javafx.application.Application;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        TaskViewModel vm = new TaskViewModel();
        TodoView view = new TodoView(vm);

        stage.setTitle("Todo List (MVVM + SQLite)");
        stage.setScene(view.createScene());
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}