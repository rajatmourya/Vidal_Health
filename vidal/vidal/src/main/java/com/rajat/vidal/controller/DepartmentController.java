package com.rajat.vidal.controller;

import com.rajat.vidal.dto.DepartmentSalaryStatsDTO;
import com.rajat.vidal.service.PaymentService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@RestController
@RequestMapping("/api/departments")
public class DepartmentController {

    private static final Map<Long, Map<String, Object>> STORE = new ConcurrentHashMap<>();

    private final PaymentService paymentService;

    public DepartmentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @PostMapping
    public ResponseEntity<?> createDepartment(@RequestBody Map<String, Object> payload) {

        if (!payload.containsKey("departmentId") || !payload.containsKey("departmentName")) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Missing required fields. Required: departmentId, departmentName");
        }

        Long departmentId = Long.valueOf(payload.get("departmentId").toString());

        if (STORE.containsKey(departmentId)) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("Department with departmentId " + departmentId + " already exists");
        }

        Map<String, Object> department = new LinkedHashMap<>();
        department.put("departmentId", departmentId);
        department.put("departmentName", payload.get("departmentName"));
        department.put("status", "created");

        STORE.put(departmentId, department);

        return new ResponseEntity<>(department, HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Map<String, Object>>> listDepartments() {
        return ResponseEntity.ok(new ArrayList<>(STORE.values()));
    }

    @GetMapping("/{departmentId}")
    public ResponseEntity<?> getDepartment(@PathVariable Long departmentId) {

        Map<String, Object> department = STORE.get(departmentId);

        if (department == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Department not found with departmentId " + departmentId);
        }

        return ResponseEntity.ok(department);
    }

    @GetMapping("/salary-summary")
    public ResponseEntity<List<DepartmentSalaryStatsDTO>> getDepartmentSalarySummary() {
        return ResponseEntity.ok(paymentService.getDepartmentWiseStats());
    }
}