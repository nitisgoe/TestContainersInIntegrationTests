package com.appsdeveloperblog.tutorials.junit.io;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;

import java.util.List;
import java.util.UUID;

@DataJpaTest
class UserRepositoryTests {

    @Autowired
    private TestEntityManager testEntityManager;

    @Autowired
    private UsersRepository usersRepository;

    private UserEntity userEntity;
    private UserEntity userEntity2;

    @BeforeEach
    void setUp() {
        userEntity = new UserEntity();
        userEntity.setFirstName("John");
        userEntity.setLastName("Doe");
        userEntity.setEmail("test@gmail.com");
        userEntity.setEncryptedPassword("password123");
        userEntity.setUserId(UUID.randomUUID().toString());

        userEntity2 = new UserEntity();
        userEntity2.setFirstName("Goel");
        userEntity2.setLastName("Nitish");
        userEntity2.setUserId(UUID.randomUUID().toString());
        userEntity2.setEmail("test2@hotmail.com");
        userEntity2.setEncryptedPassword("password123");
    }

    @Test
    @DisplayName("Test to find user by email")
    void testFindUserByEmail_whenValidEmailProvided_returnEntityObject() {

        // Arrange
        testEntityManager.persistAndFlush(userEntity);

        // Act
        UserEntity returnedUserEntity =usersRepository.findByEmail(userEntity.getEmail());

        // Assert

        Assertions.assertNotNull(returnedUserEntity, "User should not be null");
        Assertions.assertEquals(userEntity.getEmail(), returnedUserEntity.getEmail(), "Emails should match");
        Assertions.assertEquals(userEntity.getFirstName(), returnedUserEntity.getFirstName(), "First names should match");
        Assertions.assertEquals(userEntity.getLastName(), returnedUserEntity.getLastName(), "Last names should match");
        Assertions.assertEquals(userEntity.getEncryptedPassword(), returnedUserEntity.getEncryptedPassword(), "Passwords should match");
        Assertions.assertEquals(userEntity.getUserId(), returnedUserEntity.getUserId(), "User IDs should match");
    }


    @Test
    @DisplayName("Test to find user by id")
    void testFindUserById_whenValidIdProvided_returnsEntityObject(){
        //Arrange
        testEntityManager.persistAndFlush(userEntity);
        testEntityManager.persistAndFlush(userEntity2);

        //Act
        UserEntity returnedUserEntity = usersRepository.findByUserId(userEntity2.getUserId());
        //Assert
        Assertions.assertNotNull(returnedUserEntity, "User should not be null");
        Assertions.assertEquals(userEntity2.getEmail(), returnedUserEntity.getEmail(), "Emails should match");
        Assertions.assertEquals(userEntity2.getFirstName(), returnedUserEntity.getFirstName(), "First names should match");
    }

    @Test
    @DisplayName("Test to find user by email domain name")
    void testFindUserByEmailDomain_whenValidDomainProvided_returnsEntityObject() {

        // Arrange
        testEntityManager.persistAndFlush(userEntity);
        testEntityManager.persistAndFlush(userEntity2);

        // Act
        List<UserEntity> returnedUserEntity = usersRepository.findUsersWithEmailEndsWith("hotmail.com");

        // Assert

        Assertions.assertNotNull(returnedUserEntity, "User should not be null");
        Assertions.assertEquals(1, returnedUserEntity.size(), "Should return one user with the specified email domain");
        Assertions.assertEquals(userEntity2.getEmail(), returnedUserEntity.get(0).getEmail(), "Emails should match");
    }
}
