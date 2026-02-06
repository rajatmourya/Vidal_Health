package com.rajat.vidal.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/employees")
public class EmployeeController {

    private static final Map<Long, Map<String, Object>> STORE = new ConcurrentHashMap<>();

    @PostMapping
    public ResponseEntity<?> createEmployee(@RequestBody Map<String, Object> payload) {

        if (!payload.containsKey("empId")
                || !payload.containsKey("firstName")
                || !payload.containsKey("lastName")
                || !payload.containsKey("dob")
                || !payload.containsKey("gender")
                || !payload.containsKey("departmentId")) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Missing required fields. Required: empId, firstName, lastName, dob, gender, departmentId");
        }

        Long empId = Long.valueOf(payload.get("empId").toString());

        if (STORE.containsKey(empId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Employee with empId " + empId + " already exists");
        }

        LocalDate dob;
        try {
            dob = LocalDate.parse(payload.get("dob").toString());
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Invalid DOB format. Expected yyyy-MM-dd");
        }

        Map<String, Object> employee = new LinkedHashMap<>();
        employee.put("empId", empId);
        employee.put("firstName", payload.get("firstName"));
        employee.put("lastName", payload.get("lastName"));
        employee.put("dob", dob.toString());
        employee.put("gender", payload.get("gender"));
        employee.put("departmentId", payload.get("departmentId"));
        employee.put("status", "created");

        STORE.put(empId, employee);

        return new ResponseEntity<>(employee, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listEmployees() {
        return ResponseEntity.ok(new ArrayList<>(STORE.values()));
    }

    @GetMapping("/{empId}")
    public ResponseEntity<?> getEmployee(@PathVariable Long empId) {

        Map<String, Object> employee = STORE.get(empId);

        if (employee == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Employee not found with empId " + empId);
        }

        return ResponseEntity.ok(employee);
    }
}