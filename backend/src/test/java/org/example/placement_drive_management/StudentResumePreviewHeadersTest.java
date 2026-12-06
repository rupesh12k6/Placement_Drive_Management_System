package org.example.placement_drive_management;

import org.example.placement_drive_management.entity.Student;
import org.example.placement_drive_management.entity.StudentProfile;
import org.example.placement_drive_management.repository.*;
import org.example.placement_drive_management.service.Impl.CloudinaryService;
import org.example.placement_drive_management.service.Impl.StudentProfileServiceImpl;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class StudentResumePreviewHeadersTest {

    @Test
    void streamsResumeAsSingleInlinePdfResponse() throws Exception {
        String email = "student@anits.edu.in";
        String rollNo = "21B91A050101";
        String resumeUrl = "https://res.cloudinary.com/test/raw/upload/resumes/student.pdf";

        Student student = new Student();
        student.setEmail(email);
        student.setRollNo(rollNo);

        StudentProfile profile = new StudentProfile();
        profile.setStudent(student);
        profile.setResumeUrl(resumeUrl);

        StudentProfileRepository profileRepository = mock(StudentProfileRepository.class);
        StudentRepository studentRepository = mock(StudentRepository.class);
        CloudinaryService cloudinaryService = mock(CloudinaryService.class);

        when(studentRepository.findByEmail(email)).thenReturn(Optional.of(student));
        when(profileRepository.findByStudentRollNo(rollNo)).thenReturn(Optional.of(profile));
        when(cloudinaryService.fetchResumeBytes(resumeUrl)).thenReturn(new byte[]{'%', 'P', 'D', 'F'});

        StudentProfileServiceImpl service = new StudentProfileServiceImpl(
                profileRepository,
                studentRepository,
                mock(ApplicationRepository.class),
                mock(DriveRepository.class),
                mock(ApplicationRoundRepository.class),
                cloudinaryService
        );

        ResponseEntity<byte[]> response = service.streamResume(email);

        assertEquals(MediaType.APPLICATION_PDF, response.getHeaders().getContentType());
        assertEquals(
                List.of("inline; filename=\"resume.pdf\""),
                response.getHeaders().get(HttpHeaders.CONTENT_DISPOSITION)
        );
    }
}
