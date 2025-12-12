package com.example.course.web;

import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequestMapping("/courses")
public class CourseController {

  record Course(String code, String name, int credits) {}

  private static final List<Course> COURSES = new ArrayList<>(List.of(
      new Course("SOA101", "Service Oriented Architecture", 3),
      new Course("DB201", "Databases", 3),
      new Course("NET301", "Networks", 2)
  ));

  @GetMapping
  public List<Course> list() {
    return COURSES;
  }

  @GetMapping("/{code}")
  public Course get(@PathVariable String code) {
    return COURSES.stream().filter(c -> c.code().equalsIgnoreCase(code)).findFirst()
        .orElseThrow(() -> new NoSuchElementException("Course not found"));
  }

  @PostMapping
  public Course create(@RequestBody Map<String,Object> body) {
    String code = String.valueOf(body.getOrDefault("code", ""));
    String name = String.valueOf(body.getOrDefault("name", ""));
    int credits = Integer.parseInt(String.valueOf(body.getOrDefault("credits", "0")));

    if (code.isBlank() || name.isBlank()) {
      throw new IllegalArgumentException("code and name are required");
    }

    Course c = new Course(code, name, credits);
    COURSES.add(c);
    return c;
  }
}
