package com.backend.backend.utils;



import java.sql.Blob;
import java.util.Base64;

import com.backend.backend.model.Account;
import com.backend.backend.model.AccountDTO;
import com.backend.backend.model.Operator;
import com.backend.backend.model.OperatorDTO;
import com.backend.backend.model.Squad;
import com.backend.backend.model.SquadDTO;

public class BackendProxy {
	public OperatorDTO convertToOperatorDTO(Operator operator) {
		OperatorDTO operatorDTO = new OperatorDTO();
		operatorDTO.setChar_name(operator.getChar_name());
		operatorDTO.setChar_alt_name(operator.getChar_alt_name());
		operatorDTO.setChar_rarity(operator.getChar_rarity());
		operatorDTO.setChar_class(operator.getChar_class());
		operatorDTO.setChar_playable(operator.getChar_playable());
		
		try {
			Blob blob = operator.getChar_img();
			
			byte[] bytes = blob.getBytes(1, (int) blob.length());
			String base64 = Base64.getEncoder().encodeToString(bytes);
			operatorDTO.setChar_img(base64);
			
		}catch(Exception e) {
			e.printStackTrace();
		}
		return operatorDTO;
	}
	
	public SquadDTO convertToSquadDTO(Squad squad) {
		SquadDTO squadDTO = new SquadDTO();
		squadDTO.setSquad_id(squad.getSquad_id());
		squadDTO.setSquad_name(squad.getSquad_name());
		squadDTO.setSquad_theme(squad.getSquad_theme());
		
		try {
			Blob blob = squad.getSquad_img();
			
			byte[] bytes = blob.getBytes(1, (int) blob.length());
			String base64 = Base64.getEncoder().encodeToString(bytes);
			squadDTO.setSquad_img(base64);
			
		}catch(Exception e) {
			e.printStackTrace();
		}
		return squadDTO;
	}

}
