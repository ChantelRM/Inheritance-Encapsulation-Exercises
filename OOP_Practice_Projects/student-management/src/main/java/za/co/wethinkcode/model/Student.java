package za.co.wethinkcode.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Student {
    private String studentId, name, email;
    private List<Module> enrolledModules;

    public Student(String studentId, String name, String email){
        this.studentId = studentId;
        this.name= name;
        this.email = email;
        this.enrolledModules = new ArrayList<>();
    }

    public String studentId() {
        return studentId;
    }

    public List<Module> enrolledModules() {
        return Collections.unmodifiableList(this.enrolledModules);
    }

    public String name() {
        return name;
    }

    public void enrolIn(Module newModule){
        this.enrolledModules.add(newModule);
    }

    @Override
    public String toString() {
        return "Student{" +
                "studentId='" + studentId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", enrolledModules=" + enrolledModules +
                '}';
    }
}
