package com.dao.impl;

import com.dao.MySampleDAO;
import com.enums.SortDirection;
import com.exception.InvalidInputException;
import com.exception.InvalidListException;
import com.model.Student;

import java.util.List;

public class MySampleDAOImpl implements MySampleDAO {

    @Override
    public int sum(int x, int y) {
        return x + y;
    }

    @Override
    public String computeGrade(List<Double> list) {
        /* validation */
        if (list == null || list.isEmpty()) {
            throw new InvalidListException("List cannot be null or empty");
        }

        if (list.size() < 3 || list.size() > 7) {
            throw new InvalidInputException("There shd be min 3 subject and max 7 subjects");
        }

        list.forEach(e -> {
            if (e > 100 || e < 0) {
                throw new InvalidInputException("Marks of each subject shd be between 0-100");

            }
        });


        int numSubjects = list.size();

        double totalMarks = list.size() * 100;

        double marksScored = list.stream().mapToDouble(e -> e).sum();

        double percent = (marksScored * 100) / totalMarks;

        return percent >= 75 ? "A" : percent > 65 ? "B" : "C";
    }

    @Override
    public List<String> getCityFromStudentList(List<Student> list) {
        if(list==null || list.isEmpty()) throw new InvalidListException("List cannot be null or Empty");
        return list.stream().map(Student::getCity).distinct().toList();
    }

    @Override
    public long countStudentsByCity(List<Student> list, String city) {
        if(list==null || list.isEmpty()) throw new InvalidListException("List cannot be null or Empty");
        return list.stream().filter(s->s.getCity().equals(city)).count();

    }

    @Override
    public List<Student> sortStudentByAge(List<Student> list, SortDirection direction) {
        if(list==null || list.isEmpty()) throw new InvalidListException("List cannot be null or Empty");
       if(direction==null) throw new InvalidInputException("Direction Cannot be Null");
       if(direction.equals(SortDirection.ASC)){
           return list.stream().sorted((s1,s2)-> s1.getAge()-s2.getAge()).toList();
       }else{
           return list.stream().sorted((s1,s2)-> s2.getAge()-s1.getAge()).toList();
       }
    }
}