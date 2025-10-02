package com.backend.backend.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import com.backend.backend.model.SquadDTO;
import com.backend.backend.service.SquadService;

@RestController
public class SquadController {
	
	@Autowired
	private SquadService service;
	
	@GetMapping(value="Squad/{SquadTheme}")
	public List<SquadDTO> findSquadbySpecificTheme(@PathVariable("SquadTheme") int SquadTheme) {
		return service.findSquadBySpecificTheme(SquadTheme);
	}
}
