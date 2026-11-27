package org.example.support.lab5;
import jakarta.persistence.*;
import java.util.*;
@Entity @Table(name="lab5_courses")
public class CourseDemo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String title;
    @ManyToMany(mappedBy="courses") private Set<StudentDemo> students = new HashSet<>();
    protected CourseDemo() {}
    public CourseDemo(String title){this.title=title;}
    public Long getId(){return id;} public String getTitle(){return title;} public Set<StudentDemo> getStudents(){return students;}
}
