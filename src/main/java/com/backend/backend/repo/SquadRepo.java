package com.backend.backend.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import com.backend.backend.model.Squad;

@Repository
public interface SquadRepo extends JpaRepository<Squad, String>{

	@Query(value="SELECT * FROM SQUAD WHERE SQUAD_THEME=?1", nativeQuery = true)
	List<Squad> findSquadBySpecificTheme(int theme);
}
