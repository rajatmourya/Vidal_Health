package com.rajat.vidal.repository;

import com.rajat.vidal.model.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    @Query(value = """
        WITH EligibleEmployees AS (
            SELECT DISTINCT
                e.employee_id,
                e.first_name,
                e.last_name,
                e.dob,
                d.department_id,
                d.department_name
            FROM payments p
            JOIN employees e ON p.emp_id = e.employee_id
            JOIN departments d ON e.department_id = d.department_id
            WHERE p.amount > 70000
        ),
        RankedEmployees AS (
            SELECT
                department_id,
                department_name,
                CONCAT(first_name, ' ', last_name) AS emp_name,
                TIMESTAMPDIFF(YEAR, dob, CURDATE()) AS age,
                ROW_NUMBER() OVER (
                    PARTITION BY department_id
                    ORDER BY employee_id
                ) AS rn
            FROM EligibleEmployees
        )
        SELECT
            department_name,
            ROUND(AVG(age), 2) AS average_age,
            GROUP_CONCAT(emp_name SEPARATOR ', ') AS employee_list
        FROM RankedEmployees
        WHERE rn <= 10
        GROUP BY department_id, department_name
        ORDER BY department_id DESC
        """,
            nativeQuery = true)
    List<Object[]> fetchDepartmentSalaryStats();
}
