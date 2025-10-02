package com.backend.backend.repo;


import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.backend.backend.model.Operator;

@Repository
public interface OperatorRepo extends JpaRepository<Operator, String> {

//	@Query(value= "SELECT CHAR_NAME, CHAR_NAME_ALT, CHAR_RARITY, CHAR_CLASS, CHAR_PLAYABLE FROM OPERATOR", nativeQuery = true)
//	List<Operator> findAllOperator();
	
	@Query(value= "SELECT * FROM OPERATOR WHERE CHAR_PLAYABLE='1'", nativeQuery = true)
	List<Operator> findAllOperator();
	
//	@Query(value="SELECT CHAR_NAME, CHAR_NAME_ALT, CHAR_RARITY, CHAR_CLASS, CHAR_PLAYABLE FROM OPERATOR WHERE CHAR_CLASS='Sniper'", nativeQuery = true)
//	List<Operator> findAllSniperOperator();
	
	@Query(value="SELECT * FROM OPERATOR WHERE CHAR_CLASS='Sniper'", nativeQuery = true)
	List<Operator> findAllSniperOperator();
	
	@Query(value="SELECT * FROM OPERATOR WHERE CHAR_NAME_ALT=?1", nativeQuery = true)
	Operator findSpecificOperatorByName(String name);
}
