package com.appsdeveloperblog.tutorials.junit.ui.controllers;

import com.appsdeveloperblog.tutorials.junit.security.SecurityConstants;
import com.appsdeveloperblog.tutorials.junit.ui.response.UserRest;
import org.json.JSONException;
import org.json.JSONObject;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.*;
import org.springframework.test.context.TestPropertySource;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;


@SpringBootTest(webEnvironment =  SpringBootTest.WebEnvironment.DEFINED_PORT)
@TestPropertySource(locations = "/application-test.properties", properties = "server.port=8085")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class UserControllerIntegrationTests {

    @Value("${server.port}")
    private int serverPort;

    @Autowired
    private TestRestTemplate restTemplate;

    private String authorizationToken;

    @Test
    @DisplayName("Test create user with valid details")
    @Order(1)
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

    @Test
    @DisplayName(" Test user with JWT")
    @Order(2)
    void testGetUsers_whenJWTMissing_returnForbidden() {
        // Arrange
        HttpHeaders headers = new HttpHeaders();
        headers.set("Accept", "application/json");

        HttpEntity<String> request = new HttpEntity<>(null, headers);

        // Act
        ResponseEntity<List<UserRest>> responseEntity = restTemplate.exchange(
                "/users",
                org.springframework.http.HttpMethod.GET,
                request,
                new ParameterizedTypeReference<List<UserRest>>() {}
        );
        // Assert
        Assertions.assertEquals(HttpStatus.FORBIDDEN,responseEntity.getStatusCode(),  "Response should be forbidden when JWT is missing");

    }

    @Test
    @DisplayName("User login with valid credentials")
    @Order(3)
    void testUser_whenProvidedValidUser_returnedValidJWTToken() throws JSONException {
        //Arrange

        JSONObject loginCredentials = new JSONObject();
        loginCredentials.put("email","test@gmail.com");
        loginCredentials.put("password","password123");

        HttpEntity<String> request = new HttpEntity<>(loginCredentials.toString());

        //Act
        ResponseEntity response = restTemplate.postForEntity("/users/login", request, null);
        authorizationToken = response.getHeaders().getValuesAsList(SecurityConstants.HEADER_STRING).get(0);

        //Assert
        assert response.getStatusCode().is2xxSuccessful();
        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode(), "Response should be OK for valid login");
        Assertions.assertNotNull(authorizationToken, "Response should contain JWT token in headers");
    }

    @Test
    @DisplayName("Get list of all the users")
    @Order(4)
    void  testGetUsers_whenValidAuthroization_returnUsersList() throws JSONException {

        //Arrange

        HttpHeaders headers = new HttpHeaders();
        headers.setAccept(Arrays.asList(MediaType.APPLICATION_JSON));
        headers.setBearerAuth(authorizationToken);
        HttpEntity request = new HttpEntity(headers);

        //Act
        ResponseEntity<List<UserRest>> response = restTemplate.exchange("/users",
                HttpMethod.GET,
                request,
                new ParameterizedTypeReference<List<UserRest>>() {
                });

        //Assert

        Assertions.assertEquals(HttpStatus.OK, response.getStatusCode(), "Response should be OK for valid authorization");
        Assertions.assertTrue(response.getBody().size()==1, "Response should contain one user in the list");
    }
}
