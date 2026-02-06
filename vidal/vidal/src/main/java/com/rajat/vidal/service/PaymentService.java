package com.rajat.vidal.service;

import com.rajat.vidal.dto.DepartmentSalaryStatsDTO;
import com.rajat.vidal.repository.PaymentRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }

    public List<DepartmentSalaryStatsDTO> getDepartmentWiseStats() {

        return paymentRepository.fetchDepartmentSalaryStats()
                .stream()
                .map(row -> new DepartmentSalaryStatsDTO(
                        (String) row[0],
                        Double.valueOf(((Number) row[1]).doubleValue()),
                        (String) row[2]
                ))
                .toList();
    }
}