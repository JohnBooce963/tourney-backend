package com.backend.backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.backend.backend.model.*;
import com.backend.backend.service.OperatorService;

@RestController
public class OperatorController {
	
	@Autowired
	private OperatorService service;

	@GetMapping(value="/SniperOperator")
	public List<OperatorDTO> findAllSniperOps(){
		return service.findAllSniperOps();
	}
	
	@GetMapping(value="/Operator")
	public List<OperatorDTO> findAllOps(){
		return service.findAllOps();
	}
	
	@GetMapping(value="/{OperatorName}")
	public OperatorDTO findSpecificOps(@PathVariable("OperatorName") String OperatorName) {
		return service.findSpecificOpsByName(OperatorName);
	}
	

	
	
}
