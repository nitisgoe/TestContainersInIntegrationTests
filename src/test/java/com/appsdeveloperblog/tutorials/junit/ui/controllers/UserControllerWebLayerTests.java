package com.appsdeveloperblog.tutorials.junit.ui.controllers;

import com.appsdeveloperblog.tutorials.junit.service.UsersService;
import com.appsdeveloperblog.tutorials.junit.shared.UserDto;
import com.appsdeveloperblog.tutorials.junit.ui.request.UserDetailsRequestModel;
import com.appsdeveloperblog.tutorials.junit.ui.response.UserRest;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.security.servlet.SecurityAutoConfiguration;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;


@WebMvcTest(excludeAutoConfiguration = {SecurityAutoConfiguration.class})
class UserControllerWebLayerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UsersService usersService;

    @Test
    @DisplayName("Test create user with valid details")
    void testCreateUser_whenValidDetailsProvided_returnCreatedUser() throws Exception {

        //Arrange
        UserDetailsRequestModel userDetails = new UserDetailsRequestModel();
        userDetails.setFirstName("John");
        userDetails.setLastName("Doe");
        userDetails.setEmail("test@email.com");
        userDetails.setPassword("password123");
        userDetails.setRepeatPassword("password123");

        UserDto userDto = new ModelMapper().map(userDetails, UserDto.class);
        userDto.setUserId(UUID.randomUUID().toString());

        when(usersService.createUser(any(UserDto.class))).thenReturn(userDto);

        RequestBuilder request = MockMvcRequestBuilders.post("/users")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(userDetails));

        //Act
        MvcResult mvcResult= mockMvc.perform(request).andReturn();
        String response = mvcResult.getResponse().getContentAsString();

        UserRest createdUser = new ObjectMapper().readValue(response, UserRest.class);

        //Assert
        assertNotNull(createdUser, "Created user should not be null");
        Assertions.assertEquals(userDetails.getFirstName(), createdUser.getFirstName(), "First name should match");
        Assertions.assertFalse(createdUser.getUserId().isEmpty(), "User ID should not be empty");

    }


    @Test
    @DisplayName("Test create user with invalid details")
    void testCreateUser_whenInvalidDetailsProvided_returnBadRequest() throws Exception {

        //Arrange
        UserDetailsRequestModel userDetails = new UserDetailsRequestModel();
        userDetails.setFirstName(""); // Invalid first name
        userDetails.setLastName("Doe");
        userDetails.setEmail("test@email.com");
        userDetails.setPassword("password123");
        userDetails.setRepeatPassword("password123");

        RequestBuilder request = MockMvcRequestBuilders.post("/users")
                .accept(MediaType.APPLICATION_JSON)
                .contentType(MediaType.APPLICATION_JSON)
                .content(new ObjectMapper().writeValueAsString(userDetails));

        //Act
        MvcResult mvcResult = mockMvc.perform(request).andReturn();

        //Assert
        Assertions.assertEquals(400, mvcResult.getResponse().getStatus()); // Simulate bad request status
    }
}
