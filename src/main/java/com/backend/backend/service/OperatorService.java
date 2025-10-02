package com.backend.backend.service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.backend.backend.model.Operator;
import com.backend.backend.model.OperatorDTO;
import com.backend.backend.repo.OperatorRepo;
import com.backend.backend.utils.BackendProxy;

@Service
public class OperatorService {

	@Autowired
	private OperatorRepo repo;
	
	private BackendProxy proxy = new BackendProxy();
	
	private List<OperatorDTO> operatorDTO;
	
	public List<OperatorDTO> findAllSniperOps(){
		List<Operator> operator = repo.findAllSniperOperator();
		return operator.stream().map(proxy::convertToOperatorDTO).collect(Collectors.toList());
	}
	
	public List<OperatorDTO> findAllOps(){
		List<Operator> operator = repo.findAllOperator();
		operatorDTO = operator.stream().map(proxy::convertToOperatorDTO).collect(Collectors.toList());
		return operatorDTO;
	}
	
	public OperatorDTO findSpecificOpsByName(String name) {
		Operator operator = repo.findSpecificOperatorByName(name);
		OperatorDTO operatorDTO = proxy.convertToOperatorDTO(operator);
		return operatorDTO;
	}
	
	public List<OperatorDTO> getOpsList(){
		return operatorDTO;
	}
	
}
