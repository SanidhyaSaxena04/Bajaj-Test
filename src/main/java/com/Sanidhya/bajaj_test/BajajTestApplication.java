package com.Sanidhya.bajaj_test;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.http.*;
import org.springframework.web.client.RestTemplate;
import com.fasterxml.jackson.databind.JsonNode;

@SpringBootApplication
public class BajajTestApplication implements CommandLineRunner {

    private final RestTemplate restTemplate = new RestTemplate();

    public static void main(String[] args) {
        SpringApplication.run(BajajTestApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {
        // Step 1: Call generateWebhook API
        String url = "https://bfhldevapigw.healthrx.co.in/hiring/generateWebhook/JAVA";

        // ⚠️ Replace email with your actual email ID
        String body = """
            {
              "name": "Sanidhya Saxena",
              "regNo": "22BEC0296",
              "email": "sanidhyasaxena4@gmail.com"
            }
            """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>(body, headers);

        ResponseEntity<JsonNode> response = restTemplate.exchange(
                url, HttpMethod.POST, entity, JsonNode.class);

        // Debug: print full response
        System.out.println("Full Response from generateWebhook: " + response.getBody());

        // Extract webhook + token safely
        String webhook = response.getBody().has("webhook") 
                ? response.getBody().get("webhook").asText() 
                : response.getBody().get("webhookUrl").asText();

        String token = response.getBody().get("accessToken").asText();

        System.out.println("Webhook being used: " + webhook);
        System.out.println("AccessToken: " + token);

        // Step 2: Final SQL query (cleaned)
        String finalQuery = """
            SELECT e1.EMP_ID,
                   e1.FIRST_NAME,
                   e1.LAST_NAME,
                   d.DEPARTMENT_NAME,
                   COUNT(e2.EMP_ID) AS YOUNGER_EMPLOYEES_COUNT
            FROM EMPLOYEE e1
            JOIN DEPARTMENT d ON e1.DEPARTMENT = d.DEPARTMENT_ID
            LEFT JOIN EMPLOYEE e2 
                   ON e1.DEPARTMENT = e2.DEPARTMENT
                  AND e2.DOB > e1.DOB
            GROUP BY e1.EMP_ID, e1.FIRST_NAME, e1.LAST_NAME, d.DEPARTMENT_NAME
            ORDER BY e1.EMP_ID DESC
        """;

        // Clean the query: remove semicolon & newlines
        String cleanQuery = finalQuery.replace(";", "").replaceAll("\\s+", " ").trim();

        // Debug: show cleaned query
        System.out.println("Clean Final Query: " + cleanQuery);

        // Step 3: Submit final SQL query
        headers.clear();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.add("Authorization", token); // Attach JWT token

        String solutionBody = "{ \"finalQuery\": \"" + cleanQuery + "\" }";

        // Debug: print JSON body being submitted
        System.out.println("Submitting Body: " + solutionBody);

        HttpEntity<String> solutionEntity = new HttpEntity<>(solutionBody, headers);

        ResponseEntity<String> solutionResponse = restTemplate.exchange(
                webhook, HttpMethod.POST, solutionEntity, String.class);

        System.out.println("Submission Response: " + solutionResponse.getBody());
    }
}