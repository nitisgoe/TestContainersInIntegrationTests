package com.appsdeveloperblog.tutorials.junit.ui.controllers;

import com.appsdeveloperblog.tutorials.junit.ui.response.UserRest;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Arrays;
import java.util.Objects;

@Testcontainers
@SpringBootTest(webEnvironment =  SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserControllerWithTestContainersIntegrationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Container
    @ServiceConnection
    private static MySQLContainer mySQLContainer = new MySQLContainer<>("mysql:latest")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpass");

    static {
        mySQLContainer.start();
    }

    @Test
    @DisplayName(" Test to verify MySQL container is running")
    @Order(1)
    void test_ContainerRunning(){
        // This test will pass if the MySQL container is running
        Assertions.assertTrue(mySQLContainer.isCreated(), "MySQL container should be running");
        Assertions.assertTrue(mySQLContainer.isRunning(), "MySQL container should be running");
    }

    @Test
    @DisplayName("Test create user with valid details")
    @Order(2)
    void testCreateUser_whenValidDetailsProvided_returnUserDetails() throws JSONException {

        //Arrange
        JSONObject userDetails = new JSONObject();
        userDetails.put("firstName", "John");
        userDetails.put("lastName", "Doe");
        userDetails.put("email", "test@gmail.com");
        userDetails.put("password", "password123");
        userDetails.put("repeatPassword", "password123");

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));

        HttpEntity<String> request = new HttpEntity<>(userDetails.toString(), headers);

        //Act
        ResponseEntity<UserRest> createdUserDetailsEntity = restTemplate.postForEntity("/users", request, UserRest.class);

        UserRest createdUserDetails = createdUserDetailsEntity.getBody();
        //Assert
        assert createdUserDetailsEntity.getStatusCode().is2xxSuccessful() : "Response should be successful";
        assert createdUserDetailsEntity.getBody() != null : "Response body should not be null";
        assert Objects.requireNonNull(createdUserDetails).getFirstName().equals(userDetails.get("firstName")) : "First name should match";
        Assertions.assertFalse(createdUserDetails.getUserId().isEmpty(), "User ID should not be empty");
    }
}
