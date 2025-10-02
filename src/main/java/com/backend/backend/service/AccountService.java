package com.backend.backend.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.backend.backend.model.Account;
import com.backend.backend.model.AccountDTO;
import com.backend.backend.repo.UserRepo;

@Service
public class AccountService {

	@Autowired
	private UserRepo userRepo;
	
	public String createUser(String username, String password) {
		if (isDuplicatedUser(username, password)) {
	        return "Username already exists";
	    }
		
		userRepo.createUser(username, password);
		
		return "Successfully create User";
	}
	
	public Account getUserbyName(String username, String password) {
		return userRepo.getUserbyName(username, password);
	}
	
	public boolean validateUser(Account res, AccountDTO req) {
		
		if(res.getUsername().equals(req.getUsername()) && res.getPassword().equals(req.getPassword())) {
			return true;
		}else {
			return false;
		}
	}
	
	public boolean isDuplicatedUser(String username, String password) {
		Account duplicateUser = userRepo.getUserbyName(username, password);
		
		if(duplicateUser != null) {
			return true;
		}else {
			return false;
		}
	}
}
