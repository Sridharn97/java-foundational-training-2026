package com.dao.test;

import com.dao.AdminDAO;
import com.dao.impl.AdminDAOImpl;
import com.dto.CourseDto;
import com.repository.AdminRepository;
import org.junit.jupiter.api.Assertions;

import java.util.Arrays;
import java.util.List;

import static org.mockito.Mockito.*;

public class AdminDAOTestWithMocking {
    AdminDAO adminDAO=new AdminDAOImpl();
    AdminRepository adminRepository=new AdminRepository();
    public void getCourseIngo(){
        CourseDto dto1 = new CourseDto(1,"course 1", 1000, "instructor 1", "department 1");
        CourseDto dto2 = new CourseDto(3,"course 2", 9000, "instructor 2", "department 2");
        CourseDto dto3 = new CourseDto(2,"course 3", 5000, "instructor 1", "department 1");
        List<CourseDto> testList= Arrays.asList(dto1,dto2,dto3);
        when(adminRepository.getCourseInfo()).thenReturn(testList);
        Assertions.assertEquals(3,adminDAO.getCoursesInfo().size());
        verify(adminRepository, times(1)).getCourseInfo();
    }
}
