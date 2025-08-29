package com.example.demo;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import org.json.JSONObject;

@SpringBootApplication
public class DemoApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        try {
            // 1. Generate Webhook
            String generateUrl = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

            JSONObject requestBody = new JSONObject();
            requestBody.put("name", "Indhumathi K");
            requestBody.put("regNo", "22BIT0675");
            requestBody.put("email", "indhumathiindhu886@gmail.com");

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> request = new HttpEntity<>(requestBody.toString(), headers);
            ResponseEntity<String> response = restTemplate.postForEntity(generateUrl, request, String.class);

            System.out.println("Raw Generate Response: " + response.getBody());

            JSONObject responseJson = new JSONObject(response.getBody());
            String webhookUrl = responseJson.getString("webhook");
            String accessToken = responseJson.getString("accessToken");

            System.out.println("Webhook: " + webhookUrl);
            System.out.println("Access Token: " + accessToken);

            String finalQuery = "SELECT p.AMOUNT AS SALARY, " +
                    "CONCAT(e.FIRST_NAME, ' ', e.LAST_NAME) AS NAME, " +
                    "TIMESTAMPDIFF(YEAR, e.DOB, CURDATE()) AS AGE, " +
                    "d.DEPARTMENT_NAME " +
                    "FROM PAYMENTS p " +
                    "JOIN EMPLOYEE e ON p.EMP_ID = e.EMP_ID " +
                    "JOIN DEPARTMENT d ON e.DEPARTMENT = d.DEPARTMENT_ID " +
                    "WHERE DAY(p.PAYMENT_TIME) <> 1 " +
                    "ORDER BY p.AMOUNT DESC " +
                    "LIMIT 1;";

            JSONObject answerBody = new JSONObject();
            answerBody.put("finalQuery", finalQuery);

            HttpHeaders answerHeaders = new HttpHeaders();
            answerHeaders.setContentType(MediaType.APPLICATION_JSON);
            answerHeaders.set("Authorization", accessToken);

            HttpEntity<String> answerRequest = new HttpEntity<>(answerBody.toString(), answerHeaders);
            ResponseEntity<String> answerResponse = restTemplate.postForEntity(webhookUrl, answerRequest, String.class);

            System.out.println("Submission Response: " + answerResponse.getBody());

        } catch (Exception e) {
            e.printStackTrace();
            System.out.println("Error occurred: " + e.getMessage());
        }
    }
}