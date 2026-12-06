package com.oops.entity;

import com.oops.enums.Plan;

public class Learner {
    private int id;
    private String name;
    private Plan plan_name;

    public Learner(int id, String name, Plan plan_name) {
        this.id = id;
        this.name = name;
        this.plan_name = plan_name;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Plan getPlan_name() {
        return plan_name;
    }

    public void setPlan_name(Plan plan_name) {
        this.plan_name = plan_name;
    }
}
