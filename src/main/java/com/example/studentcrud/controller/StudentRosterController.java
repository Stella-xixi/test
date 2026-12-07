package com.example.studentcrud.controller;

import com.example.studentcrud.model.Student;
import com.example.studentcrud.repository.StudentRepository;
import org.springframework.data.domain.Sort;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

@RestController
public class StudentRosterController {

    private final StudentRepository repository;

    public StudentRosterController(StudentRepository repository) {
        this.repository = repository;
    }

    @GetMapping("/students/export.csv")
    public ResponseEntity<String> exportRoster() {
        StringBuilder csv = new StringBuilder("Roll No,Name,Semester,CGPA\r\n");
        for (Student student : repository.findAll(Sort.by("rollNo"))) {
            csv.append(escapeText(student.getRollNo())).append(',')
                    .append(escapeText(student.getName())).append(',')
                    .append(student.getSemester()).append(',')
                    .append(student.getCgpa()).append("\r\n");
        }

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"students.csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .cacheControl(CacheControl.noStore())
                .body(csv.toString());
    }

    private static String escapeText(String value) {
        String text = value == null ? "" : value;
        String leading = text.stripLeading();
        // Keep student-entered text from being interpreted as a spreadsheet formula.
        if (text.startsWith("\t") || text.startsWith("\r") || text.startsWith("\n")
                || (!leading.isEmpty() && "=+-@＝＋－＠".indexOf(leading.charAt(0)) >= 0)) {
            text = "'" + text;
        }
        return "\"" + text.replace("\"", "\"\"") + "\"";
    }
}
