package com.backend.backend.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.backend.backend.model.Account;
import com.backend.backend.model.AccountDTO;
import com.backend.backend.service.AccountService;

@RestController
public class UserController {

	@Autowired
	private AccountService accountService;
	
	@PostMapping(value="/createUser")
	public ResponseEntity<String> signUp(@RequestBody AccountDTO user) {
		String res = accountService.createUser(user.getUsername(), user.getPassword());
		
		if(res == "Username already exists") {
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(res);
		}else {
			return ResponseEntity.status(HttpStatus.OK).body(res);
		}
	}
	
	@PostMapping(value="/login")
	public ResponseEntity<String> login(@RequestBody AccountDTO user){
		Account account = accountService.getUserbyName(user.getUsername(), user.getPassword());
		String res = ""; 
		
		if(account != null) {
			if(accountService.validateUser(account, user)) {
				res = "User Matched!";
				return ResponseEntity.status(200).body(res);
			}else {
				res = "User Not Matched!";
				return ResponseEntity.status(400).body(res);
			}
		}else {
			res = "User Not Found!";
			return ResponseEntity.status(500).body(res);
		}
		
		
		
	}
	
}
