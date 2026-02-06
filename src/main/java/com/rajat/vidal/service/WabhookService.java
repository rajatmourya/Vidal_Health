package com.rajat.vidal.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class WabhookService {
	
	public void runonStartup() {
    	System.out.println(">>> CommandLineRunner triggered");

        RestTemplate restTemplate = new RestTemplate();

        System.out.println(">>> Calling generateWebhook API");
        String generateUrl =
            "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        Map<String, String> requestBody = new HashMap<>();
        requestBody.put("name", "Rajat Mourya");
        requestBody.put("regNo", "250850120132");
        requestBody.put("email", "rajatcsc242@gmail.com");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);

        HttpEntity<Map<String, String>> request =
                new HttpEntity<>(requestBody, headers);

        ResponseEntity<Map> response =
                restTemplate.postForEntity(generateUrl, request, Map.class);

        Map<String, Object> responseBody = response.getBody();

        String webhookUrl = (String) responseBody.get("webhook");
        String accessToken = (String) responseBody.get("accessToken");
        
        System.out.println(">>> Webhook generated successfully");
        System.out.println("Webhook URL: " + webhookUrl);

       
        String finalSqlQuery = highestSalaryEmp();

        System.out.println(">>> Preparing to submit SQL");
        try {
        	sendSql(restTemplate, webhookUrl, accessToken, finalSqlQuery);
        }catch(Exception e)
        {
        	System.out.println(">>> SQL submission failed");
            e.printStackTrace();
        }
        
        
        
    }
    private String highestSalaryEmp() {
        return "SELECT " +
               "d.DEPARTMENT_NAME, " +
               "es.total_salary AS SALARY, " +
               "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS EMPLOYEE_NAME, " +
               "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE " +
               "FROM ( " +
               "  SELECT e.EMP_ID, e.DEPARTMENT, SUM(p.AMOUNT) AS total_salary " +
               "  FROM EMPLOYEE e " +
               "  JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
               "  WHERE DAY(p.PAYMENT_TIME) <> 1 " +
               "  GROUP BY e.EMP_ID, e.DEPARTMENT " +
               ") es " +
               "JOIN ( " +
               "  SELECT DEPARTMENT, MAX(total_salary) AS max_salary " +
               "  FROM ( " +
               "    SELECT e.EMP_ID, e.DEPARTMENT, SUM(p.AMOUNT) AS total_salary " +
               "    FROM EMPLOYEE e " +
               "    JOIN PAYMENTS p ON e.EMP_ID = p.EMP_ID " +
               "    WHERE DAY(p.PAYMENT_TIME) <> 1 " +
               "    GROUP BY e.EMP_ID, e.DEPARTMENT " +
               "  ) t " +
               "  GROUP BY DEPARTMENT " +
               ") ms ON es.DEPARTMENT = ms.DEPARTMENT " +
               "AND es.total_salary = ms.max_salary " +
               "JOIN EMPLOYEE e ON es.EMP_ID = e.EMP_ID " +
               "JOIN DEPARTMENT d ON es.DEPARTMENT = d.DEPARTMENT_ID";
    }


    private void sendSql(RestTemplate restTemplate,
            String webhookUrl,
            String accessToken,
            String sqlQuery) {

HttpHeaders headers = new HttpHeaders();
headers.setContentType(MediaType.APPLICATION_JSON);
headers.set("Authorization", accessToken);

Map<String, String> body = new HashMap<>();
body.put("finalQuery", sqlQuery);

HttpEntity<Map<String, String>> request =
 new HttpEntity<>(body, headers);
System.out.println(">>> Submitting final SQL");

restTemplate.postForEntity(webhookUrl, request, String.class);
System.out.println(">>> SQL submitted successfully");
}

}
