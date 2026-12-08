package com.model;

public class Course {
    private int id;
    private String name;
    private double fee;
    private Instructor instructor;
    private Department department;

    public Course() {
    }

    public Course(Department department, int id, double fee, Instructor instructor, String name) {
        this.department = department;
        this.id = id;
        this.fee = fee;
        this.instructor = instructor;
        this.name = name;
    }

    public Department getDepartment() {
        return department;
    }

    public void setDepartment(Department department) {
        this.department = department;
    }

    public double getFee() {
        return fee;
    }

    public void setFee(double fee) {
        this.fee = fee;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public Instructor getInstructor() {
        return instructor;
    }

    public void setInstructor(Instructor instructor) {
        this.instructor = instructor;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    @Override
    public String toString() {
        return "Course{" +
                "department=" + department +
                ", id=" + id +
                ", name='" + name + '\'' +
                ", fee=" + fee +
                ", instructor=" + instructor +
                '}';
    }
}

