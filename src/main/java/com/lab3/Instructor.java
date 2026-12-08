package com.lab3;

import jakarta.persistence.*;
import org.hibernate.boot.models.annotations.internal.CascadeAnnotation;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "instructor")
@NamedEntityGraph(name = "instructor.withWorkoutClasses",
attributeNodes = @NamedAttributeNode("workoutClasses"))
public class Instructor {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    private String name;

    private String phone;

    @OneToMany(mappedBy = "instructor", cascade = CascadeType.ALL)
    private List<WorkoutClass> workoutClasses = new ArrayList<>();

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public List<WorkoutClass> getWorkoutClasses() {
        return workoutClasses;
    }

    public void setWorkoutClasses(List<WorkoutClass> workoutClasses) {
        this.workoutClasses = workoutClasses;
    }

    public void addWorkoutClass(WorkoutClass workoutClass) {
        this.workoutClasses.add(workoutClass);
        workoutClass.setInstructor(this);
    }
}
