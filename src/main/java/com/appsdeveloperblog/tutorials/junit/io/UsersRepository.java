package com.appsdeveloperblog.tutorials.junit.io;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface UsersRepository extends JpaRepository<UserEntity, Long> {
    UserEntity findByEmail(String email);
    UserEntity findByUserId(String userId);

    @Query("SELECT u FROM UserEntity u WHERE u.email like %:emailDomain")
    List<UserEntity> findUsersWithEmailEndsWith(@Param("emailDomain") String emailDomain);
}
