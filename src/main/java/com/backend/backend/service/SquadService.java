package com.backend.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.backend.backend.model.OperatorDTO;
import com.backend.backend.model.Squad;
import com.backend.backend.model.SquadDTO;
import com.backend.backend.repo.SquadRepo;
import com.backend.backend.utils.BackendProxy;

@Service
public class SquadService {
	
	@Autowired
	private SquadRepo repo;
	
	private BackendProxy proxy = new BackendProxy();
	
	private List<SquadDTO> squadDTO;
	
	public List<SquadDTO> findSquadBySpecificTheme(int theme){
		List<Squad> squad = repo.findSquadBySpecificTheme(theme);
		squadDTO = squad.stream().map(proxy::convertToSquadDTO).collect(Collectors.toList());
		return squadDTO;
	}
	
	public List<SquadDTO> getSquadList(){
		return squadDTO;
	}
}
