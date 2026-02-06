package com.rajat.vidal.dto;

public class DepartmentSalaryStatsDTO {
    private final String departmentName;
    private final Double averageAge;
    private final String employeeList;

    public DepartmentSalaryStatsDTO(String departmentName, Double averageAge, String employeeList) {
        this.departmentName = departmentName;
        this.averageAge = averageAge;
        this.employeeList = employeeList;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public Double getAverageAge() {
        return averageAge;
    }

    public String getEmployeeList() {
        return employeeList;
    }
}