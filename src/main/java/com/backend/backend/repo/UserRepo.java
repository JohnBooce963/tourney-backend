package com.backend.backend.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import com.backend.backend.model.Account;

@Repository
public interface UserRepo extends JpaRepository<Account ,String>{

	@Modifying
    @Transactional
	@Query(value="INSERT INTO ACCOUNT(USERNAME, PASSWORD) VALUES(?1, ?2)", nativeQuery = true)
	void createUser(String username, String password);
	
	@Query(value="SELECT * FROM ACCOUNT WHERE USERNAME =?1 AND PASSWORD =?2 ", nativeQuery = true)
	Account getUserbyName(String username, String password); 
}
