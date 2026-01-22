package app;

import javafx.beans.property.*;

public class StudentRow {

    private final IntegerProperty id = new SimpleIntegerProperty();
    private final StringProperty name = new SimpleStringProperty();
    private final StringProperty course = new SimpleStringProperty();
    private final IntegerProperty age = new SimpleIntegerProperty();

    public StudentRow(int id, String name, String course, int age) {
        this.id.set(id);
        this.name.set(name);
        this.course.set(course);
        this.age.set(age);
    }

    public int getId() { return id.get(); }
    public String getName() { return name.get(); }
    public String getCourse() { return course.get(); }
    public int getAge() { return age.get(); }

    public IntegerProperty idProperty() { return id; }
    public StringProperty nameProperty() { return name; }
    public StringProperty courseProperty() { return course; }
    public IntegerProperty ageProperty() { return age; }
}
