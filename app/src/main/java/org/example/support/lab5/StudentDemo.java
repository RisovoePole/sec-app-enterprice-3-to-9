package org.example.support.lab5;
import jakarta.persistence.*;
import java.util.*;
@Entity @Table(name="lab5_students")
public class StudentDemo {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    private String name;
    @ManyToMany
    @JoinTable(name="lab5_student_courses",
        joinColumns=@JoinColumn(name="student_id"),
        inverseJoinColumns=@JoinColumn(name="course_id"))
    private Set<CourseDemo> courses = new HashSet<>(); // owning side of many-to-many
    protected StudentDemo() {}
    public StudentDemo(String name){this.name=name;}
    public Long getId(){return id;} public Set<CourseDemo> getCourses(){return courses;}
    public void addCourse(CourseDemo c){courses.add(c); c.getStudents().add(this);}
}
