package com.oops.services;

import com.oops.enums.Plan;

public class LearnerService {

    public double monthlyFees(Plan plan){
        // switch case of java 25
        return switch(plan){
            case FREE -> 0;
            case BASIC -> 499;
            case PREMIUM -> 999;
        };
    }

    public String courseAccess(Plan plan){
         return switch(plan){
             case FREE->"Access to Intro Videos";
             case BASIC ->"Acces to some Videos";
             case PREMIUM ->"Access to videos plus live sessions";
         };

    }
}