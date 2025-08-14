package com.appsdeveloperblog.tutorials.junit.io;

import jakarta.persistence.PersistenceException;
import org.hibernate.exception.ConstraintViolationException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.UUID;

@DataJpaTest
class UserEntityIntegrationTests {

    @Autowired
    private TestEntityManager testEntityManager;

    private UserEntity userEntity;

    @BeforeEach
    void setUp() {
        userEntity = new UserEntity();
        userEntity.setFirstName("Goel");
        userEntity.setLastName("Nitish");
        userEntity.setUserId(UUID.randomUUID().toString());
        userEntity.setEmail("test@gmail.com");
        userEntity.setEncryptedPassword("12345678");
    }

    @Test
    @DisplayName("Test UserEntity with valid user details returns user details")
    void testUserEntity_whenValidUserDetailsProvided_returnsUserDetails() {

        // Act
        UserEntity persistedUserEntity = testEntityManager.persistAndFlush(userEntity);

        // Assert

        Assertions.assertTrue(persistedUserEntity.getId() > 0, "User ID should be greater than zero");
        Assertions.assertEquals(userEntity.getFirstName(), persistedUserEntity.getFirstName(), "First name should match");
    }

    @Test
    @DisplayName("Test UserEntity with empty first name throws exception")
    void testUserEntity_whenFNIsTooLong_returnException(){

        // Arrange
        userEntity.setFirstName("ThisIsAVeryLongFirstNameThatExceedsTheMaximumLengthAllowedForFirstNames");

        // Act & Assert

        Assertions.assertThrows(PersistenceException.class, () -> {
            testEntityManager.persistAndFlush(userEntity);
        }, "Expected PersistenceException to be thrown due to first name length exceeding limit");

    }

    @Test
    @DisplayName("Test UserEntity with duplicate userId throws exception")
    void testUserEntity_whenUserIdIsDuplicated_returnsException(){

        //Arrange
        userEntity.setUserId("1");

        UserEntity duplicateUserEntity = new UserEntity();
        duplicateUserEntity.setFirstName("John");
        duplicateUserEntity.setLastName("Doe");
        duplicateUserEntity.setUserId("1");

        //Act
        testEntityManager.persistAndFlush(userEntity);
        Assertions.assertThrows(ConstraintViolationException.class, () -> {
            testEntityManager.persistAndFlush(duplicateUserEntity);
        }, "Expected PersistenceException to be thrown due to duplicate userId");

    }
}
