package com.backend.backend.controller;

import java.lang.System.Logger;

import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;

import com.backend.backend.model.PlayerAction;
import com.backend.backend.service.GameService;

@Controller
public class GameController {
//	  private final GameService game;
//	  
//	  public GameController(GameService game) { 
//		  this.game = game; 
//	  }
//
//	  // Client publishes to /app/nextTurn
//	  @PostMapping(value="/start")
//	  public ResponseEntity<Void> nextTurn() { 
//		  game.startDraft();
//		  return ResponseEntity.ok().build();
//	  }
//	  
//	  @MessageMapping("/confirmedAction")        // client -> server
//	  @SendTo("/topic/actions")  
//	  public void handleConfirmedAction(PlayerAction action) {
//	      game.processAction(action);
//	  }
//	  
//	  @MessageMapping("/selectedAction")
//	  public void handleSelectedAction(PlayerAction action) {
//	      game.setPlayerAction(action);
//	  }
}
