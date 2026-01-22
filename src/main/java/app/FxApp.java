package app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import javafx.collections.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.stage.FileChooser;
import java.io.File;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;



public class FxApp extends Application {

    private final StudentDAO dao = new StudentDAO();

    @Override
    public void start(Stage stage) {

        

        // Title
        Label title = new Label("Student Registry System");
        title.setStyle("-fx-font-size: 20px; -fx-font-weight: bold;");

        Label subtitle = new Label("Add Student");
        subtitle.setStyle("-fx-font-size: 14px; -fx-text-fill: #555;");

        // Inputs
        TextField nameField = new TextField();
        nameField.setPromptText("e.g., Benjamin Odhiambo");

        TextField courseField = new TextField();
        courseField.setPromptText("e.g., BCS");

        TextField ageField = new TextField();
        ageField.setPromptText("e.g., 21");

        // Status label
        Label status = new Label();
        status.setStyle("-fx-text-fill: #333;");

        Label countLabel = new Label();
countLabel.setStyle("-fx-text-fill: #555;");


        TextField searchField = new TextField();
searchField.setPromptText("Search by name or course...");

Button clearBtn = new Button("Clear");
clearBtn.setOnAction(ev -> searchField.clear());




               // Button
               Button exportBtn = new Button("Export CSV");

        Button addBtn = new Button("Add Student");
        addBtn.setDefaultButton(true);
        addBtn.setStyle("-fx-font-weight: bold;");

        Button updateBtn = new Button("Update Selected");
Button deleteBtn = new Button("Delete Selected");

updateBtn.setDisable(true);
deleteBtn.setDisable(true);

        TableView<StudentRow> table = new TableView<>();
table.setPrefHeight(200);

TableColumn<StudentRow, Integer> idCol = new TableColumn<>("ID");
idCol.setCellValueFactory(new PropertyValueFactory<>("id"));

TableColumn<StudentRow, String> nameCol = new TableColumn<>("Name");
nameCol.setCellValueFactory(new PropertyValueFactory<>("name"));

TableColumn<StudentRow, String> courseCol = new TableColumn<>("Course");
courseCol.setCellValueFactory(new PropertyValueFactory<>("course"));

TableColumn<StudentRow, Integer> ageCol = new TableColumn<>("Age");
ageCol.setCellValueFactory(new PropertyValueFactory<>("age"));

table.getColumns().addAll(idCol, nameCol, courseCol, ageCol);

table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
  
 


// Load data
ObservableList<StudentRow> masterData =
        FXCollections.observableArrayList(dao.fetchAllStudents());

FilteredList<StudentRow> filteredData =
        new FilteredList<>(masterData, p -> true);

            Runnable updateCount = () -> {
    int total = masterData.size();
    int shown = table.getItems().size(); // respects filter + sort
    countLabel.setText("Showing " + shown + " of " + total + " students");
};

searchField.textProperty().addListener((obs, oldVal, newVal) -> {
    String filter = newVal.toLowerCase().trim();

    filteredData.setPredicate(student -> {
        if (filter.isEmpty()) return true;

        return student.getName().toLowerCase().contains(filter)
            || student.getCourse().toLowerCase().contains(filter);
    });
    updateCount.run();

});

HBox searchBar = new HBox(10, searchField, clearBtn);
searchField.setMaxWidth(Double.MAX_VALUE);
HBox.setHgrow(searchField, Priority.ALWAYS);



SortedList<StudentRow> sortedData = new SortedList<>(filteredData);
sortedData.comparatorProperty().bind(table.comparatorProperty());

table.setItems(sortedData);
updateCount.run();

exportBtn.setOnAction(evExport -> {

    FileChooser fc = new FileChooser();
    fc.setTitle("Save CSV");
    fc.getExtensionFilters().add(
            new FileChooser.ExtensionFilter("CSV files (*.csv)", "*.csv")
    );
    fc.setInitialFileName("students.csv");

    File file = fc.showSaveDialog(stage);
    if (file == null) return;

    try (PrintWriter out = new PrintWriter(file, StandardCharsets.UTF_8)) {

        // Header row
        out.println("ID,Name,Course,Age");

        // Export exactly what is visible (filtered + sorted)
        for (StudentRow s : table.getItems()) {
            out.println(
                    s.getId() + "," +
                    csvSafe(s.getName()) + "," +
                    csvSafe(s.getCourse()) + "," +
                    s.getAge()
            );
        }

        status.setStyle("-fx-text-fill: #0a7a0a;");
        status.setText("✅ Exported " + table.getItems().size() + " record(s) to CSV.");

    } catch (Exception ex) {
        status.setStyle("-fx-text-fill: #b00020;");
        status.setText("❌ CSV export failed.");
        ex.printStackTrace();
    }
});




table.getSelectionModel().selectedItemProperty().addListener((obs, oldSel, newSel) -> {
    if (newSel != null) {
        nameField.setText(newSel.getName());
        courseField.setText(newSel.getCourse());
        ageField.setText(String.valueOf(newSel.getAge()));

        updateBtn.setDisable(false);
        deleteBtn.setDisable(false);

        status.setStyle("-fx-text-fill: #333;");
        status.setText("Selected ID: " + newSel.getId());
    } else {
        updateBtn.setDisable(true);
        deleteBtn.setDisable(true);
    }
});



 


        // Layout for form
        GridPane form = new GridPane();
        form.setHgap(10);
        form.setVgap(10);

        form.add(new Label("Name:"), 0, 0);
        form.add(nameField, 1, 0);

        form.add(new Label("Course:"), 0, 1);
        form.add(courseField, 1, 1);

        form.add(new Label("Age:"), 0, 2);
        form.add(ageField, 1, 2);

        // Make textfields stretch
        ColumnConstraints col1 = new ColumnConstraints();
        col1.setMinWidth(70);
        ColumnConstraints col2 = new ColumnConstraints();
        col2.setHgrow(Priority.ALWAYS);
        form.getColumnConstraints().addAll(col1, col2);

        // Button row
HBox actions = new HBox(10, addBtn, updateBtn, deleteBtn, exportBtn);
        actions.setPadding(new Insets(10, 0, 0, 0));

        // Main container
VBox root = new VBox(10, title, subtitle, form, actions, status, searchBar, table, countLabel);
        root.setPadding(new Insets(20));
        root.setMaxWidth(520);

        // Button action
        addBtn.setOnAction(e -> {
            String name = nameField.getText().trim();
            String course = courseField.getText().trim();
            String ageText = ageField.getText().trim();

            // Validation
            if (name.isEmpty()) {
                status.setStyle("-fx-text-fill: #b00020;");
                status.setText("❌ Name is required.");
                return;
            }
            if (course.isEmpty()) {
                status.setStyle("-fx-text-fill: #b00020;");
                status.setText("❌ Course is required.");
                return;
            }

            int age;
            try {
                age = Integer.parseInt(ageText);
                if (age <= 0 || age > 120) {
                    status.setStyle("-fx-text-fill: #b00020;");
                    status.setText("❌ Age must be between 1 and 120.");
                    return;
                }
            } catch (NumberFormatException ex) {
                status.setStyle("-fx-text-fill: #b00020;");
                status.setText("❌ Age must be a valid number.");
                return;
            }

            updateBtn.setOnAction(evUpdate -> {
    StudentRow selected = table.getSelectionModel().getSelectedItem();
    if (selected == null) return;

    String uName = nameField.getText().trim();
    String uCourse = courseField.getText().trim();
    String uAgeText = ageField.getText().trim();

    if (uName.isEmpty() || uCourse.isEmpty()) {
        status.setStyle("-fx-text-fill: #b00020;");
        status.setText("❌ Name and Course are required.");
        return;
    }

    int uAge;
    try {
        uAge = Integer.parseInt(uAgeText);
        if (uAge <= 0 || uAge > 120) throw new NumberFormatException();
    } catch (NumberFormatException ex) {
        status.setStyle("-fx-text-fill: #b00020;");
        status.setText("❌ Age must be 1–120.");
        return;
    }

    boolean ok = dao.updateStudent(selected.getId(), uName, uCourse, uAge);
    if (ok) {
        status.setStyle("-fx-text-fill: #0a7a0a;");
        status.setText("✅ Updated student ID " + selected.getId());

masterData.setAll(dao.fetchAllStudents());
updateCount.run();

        table.getSelectionModel().clearSelection();

        nameField.clear();
        courseField.clear();
        ageField.clear();
        updateBtn.setDisable(true);
        deleteBtn.setDisable(true);
    } else {
        status.setStyle("-fx-text-fill: #b00020;");
        status.setText("❌ Update failed.");
    }
});

deleteBtn.setOnAction(evDelete -> {
    StudentRow selected = table.getSelectionModel().getSelectedItem();
    if (selected == null) return;

    Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
    confirm.setTitle("Confirm Delete");
    confirm.setHeaderText("Delete student ID " + selected.getId() + "?");
    confirm.setContentText("This action cannot be undone.");

    if (confirm.showAndWait().orElse(ButtonType.CANCEL) != ButtonType.OK) {
        return;
    }

    boolean ok = dao.deleteStudent(selected.getId());
    if (ok) {
        status.setStyle("-fx-text-fill: #0a7a0a;");
        status.setText("✅ Deleted student ID " + selected.getId());

masterData.setAll(dao.fetchAllStudents());
updateCount.run();

        table.getSelectionModel().clearSelection();

        nameField.clear();
        courseField.clear();
        ageField.clear();
        updateBtn.setDisable(true);
        deleteBtn.setDisable(true);
    } else {
        status.setStyle("-fx-text-fill: #b00020;");
        status.setText("❌ Delete failed.");
    }
});



            // DB insert
            try {
                dao.addStudent(new Student(name, course, age));
                status.setStyle("-fx-text-fill: #0a7a0a;");
                status.setText("✅ Student added successfully!");

                // Clear fields after success
                nameField.clear();
                courseField.clear();
                ageField.clear();
                nameField.requestFocus();

masterData.setAll(dao.fetchAllStudents());
updateCount.run();



            } catch (Exception ex) {
                status.setStyle("-fx-text-fill: #b00020;");
                status.setText("❌ Failed to add student. Check DB connection.");
                ex.printStackTrace();
            }
        });

   


        Scene scene = new Scene(new StackPane(root), 650, 350);
        stage.setTitle("Student Registry System");
        stage.setScene(scene);
        stage.show();
    }
private static String csvSafe(String s) {
    if (s == null) return "";
    String escaped = s.replace("\"", "\"\"");
    if (escaped.contains(",") || escaped.contains("\"") || escaped.contains("\n")) {
        return "\"" + escaped + "\"";
    }
    return escaped;
}

    public static void main(String[] args) {
        launch(args);
    }
}
