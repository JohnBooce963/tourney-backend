package com.backend.backend.service;

import java.time.Instant;
import java.util.*;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.*;
import org.springframework.stereotype.Service;

import com.backend.backend.model.*;
import com.backend.backend.repo.*;
import com.backend.backend.service.*;

public class GameService {
	private final TaskScheduler scheduler;
	private final SimpMessagingTemplate broker;
    private final OperatorService operatorService;
    private final SquadService squadService;

    private String currentPlayer = "";
    private String phase = "";
    private int secondsLeft = 30;
    private final int TURN_SECONDS = 90;
    private final String lobbyId;
    private final int THEME;
	  
	  
	  private String[] bannedOperator = {"", "", "", "", "", "", ""};       // banned operators
	  private String[] bannedSquad = {"", ""};
	  private String[] picked = {"", "", "", "", "", "", "", "", "", ""};
	  private String selectedOps = "";
	  private String selectedSquad = "";
	  private List<String> allOperators = new ArrayList<>();
	  private List<String> allSquads = new ArrayList<>();
	  private Map<String, String> pools = new HashMap<>();
	  
	  private List<DraftStep> draftOrder = List.of(
		        new DraftStep("BAN SQUAD", "Player 1", "Ban Squad 1"),
			    new DraftStep("BAN SQUAD", "Player 2", "Ban Squad 2"),
				new DraftStep("BAN", "Player 2", "Ban 2"),
		        new DraftStep("BAN", "Player 1", "Ban 1"),
		        new DraftStep("BAN", "Player 1", "Ban 3"),
		        new DraftStep("BAN", "Player 2", "Ban 4"),
		        new DraftStep("BAN", "Player 2", "Ban 6"),
		        new DraftStep("BAN", "Player 1", "Ban 5"),


				new DraftStep("PICK", "Player 1", "Pick 1"),
				new DraftStep("PICK", "Player 2", "Pick 2"),
				new DraftStep("PICK", "Player 2", "Pick 4"),
				new DraftStep("PICK", "Player 1", "Pick 3"),
				new DraftStep("PICK", "Player 1", "Pick 5"),
				new DraftStep("PICK", "Player 2", "Pick 6"),
				new DraftStep("PICK", "Player 2", "Pick 8"),
				new DraftStep("PICK", "Player 1", "Pick 7"),
				new DraftStep("PICK", "Player 1", "Pick 9"),
				new DraftStep("PICK", "Player 2", "Pick 10")
	  );
	  private int stepIndex = 0;
	  
	  private Runnable onGameEnd; // callback
	  
	  public void setOnGameEnd(Runnable onGameEnd) {
	      this.onGameEnd = onGameEnd;
	  }
	  
	   public GameService(
	            SimpMessagingTemplate broker,
	            String lobbyId,
	            int theme,
	            OperatorService operatorService,
	            SquadService squadService,
	            TaskScheduler scheduler
	    ) {
	        this.broker = broker;
	        this.lobbyId = lobbyId;
	        this.THEME = theme;
	        this.operatorService = operatorService;
	        this.squadService = squadService;
	        this.scheduler = scheduler;
	    }
	  
	  public void startDraft() {
		    // load from DB through services
		    allOperators = operatorService.findAllOps().stream()
		            .map(OperatorDTO::getChar_alt_name) // or correct field
		            .toList();

		    allSquads = squadService.findSquadBySpecificTheme(THEME).stream()
		            .map(SquadDTO::getSquad_name)
		            .toList();
		    
		    draftOrder = List.of(
		            new DraftStep("BAN SQUAD", "Player 1", "Ban Squad 1"),
		            new DraftStep("BAN SQUAD", "Player 2", "Ban Squad 2"),
		            new DraftStep("BAN", "Player 2", "Ban 2"),
		            new DraftStep("BAN", "Player 1", "Ban 1"),
		            new DraftStep("BAN", "Player 1", "Ban 3"),
		            new DraftStep("BAN", "Player 2", "Ban 4"),
		            new DraftStep("BAN", "Player 2", "Ban 6"),
		            new DraftStep("BAN", "Player 1", "Ban 5"),

		            new DraftStep("PICK", "Player 1", "Pick 1"),
		            new DraftStep("PICK", "Player 2", "Pick 2"),
		            new DraftStep("PICK", "Player 2", "Pick 4"),
		            new DraftStep("PICK", "Player 1", "Pick 3"),
		            new DraftStep("PICK", "Player 1", "Pick 5"),
		            new DraftStep("PICK", "Player 2", "Pick 6"),
		            new DraftStep("PICK", "Player 2", "Pick 8"),
		            new DraftStep("PICK", "Player 1", "Pick 7"),
		            new DraftStep("PICK", "Player 1", "Pick 9"),
		            new DraftStep("PICK", "Player 2", "Pick 10")
		        );

		    // reset state
		    bannedOperator = new String[6];
		    bannedSquad = new String[2];
		    picked = new String[10];
		    pools.clear();
		    stepIndex = 0;
		    secondsLeft = TURN_SECONDS;
		    
		    selectedOps = "";       
		    selectedSquad = "";     
		    
		    // set first step
		    DraftStep firstStep = draftOrder.get(stepIndex);
		    currentPlayer = firstStep.player();
		    phase = firstStep.phase();

		    // send status to clients
		    broadcast();
		}
	  
	  public void tick() {
	    secondsLeft = Math.max(0, secondsLeft - 1);
	    if (secondsLeft == 0) {
	    	randomSquadOrOperator();
	    };
	    broadcast();
	  }
	  
	  public void broadcast() {
		 String prefix = "/topic/lobby/" + lobbyId;
		  
		 String slot = "";
		 if (stepIndex < draftOrder.size()) {
			 DraftStep step = draftOrder.get(stepIndex);
		     slot = step.slots();
		     currentPlayer = step.player();
		     phase = step.phase();
		 } 
		  
		  
//		 broker.convertAndSend("/topic/status", new GameStatus(currentPlayer, phase, secondsLeft, slot));
//		 broker.convertAndSend("/topic/selectedOp", selectedOps);
//		 broker.convertAndSend("/topic/selectedSquad", selectedSquad);
//		 broker.convertAndSend("/topic/bannedSquad", bannedSquad);
//		 broker.convertAndSend("/topic/bannedOps", bannedOperator);
//		 broker.convertAndSend("/topic/picked", picked);
		 
		broker.convertAndSend(prefix + "/status", new GameStatus(currentPlayer, phase, secondsLeft, slot));
		broker.convertAndSend(prefix + "/theme", THEME);
		broker.convertAndSend(prefix + "/selectedOp", selectedOps);
		broker.convertAndSend(prefix + "/selectedSquad", selectedSquad);
		broker.convertAndSend(prefix + "/bannedSquad", bannedSquad);
		broker.convertAndSend(prefix + "/bannedOps", bannedOperator);
		broker.convertAndSend(prefix + "/picked", picked);
		 	 
	  }
	  
	  public void randomSquadOrOperator() {
		  if (stepIndex >= draftOrder.size()) return;

		    DraftStep step = draftOrder.get(stepIndex);
		    String phase = step.phase();
		    String player = step.player();
		    String slot = step.slots();
		    
		    Random random = new Random();
		    
		    switch (phase) {
	        case "BAN SQUAD" :
	        	if(this.selectedSquad != "") {
	        		processAction(new PlayerAction(player, "BAN SQUAD", null, this.selectedSquad));
	        		this.selectedSquad = "";
		            break;
	        	}else {
	        		List<String> availableSquads = squadService.findSquadBySpecificTheme(THEME).stream()
	                        .map(SquadDTO::getSquad_name)   // use correct field
	                        .filter(s -> !arrayContains(bannedSquad, s))
	                        .toList();

	        		if (!availableSquads.isEmpty()) {
	        			String squad = availableSquads.get(random.nextInt(availableSquads.size()));
	        		    processAction(new PlayerAction(player, "BAN SQUAD", null, squad));
	        		    break;
	        		}
	        	}
	        	
	            
	        case "BAN" :
	        	if(this.selectedOps != "") {
	        		processAction(new PlayerAction(player, "BAN", this.selectedOps, null));
	        		this.selectedOps = "";
		            break;
	        	}else {
	        		List<String> availableOps = operatorService.findAllOps().stream()
	        			    .map(OperatorDTO::getChar_alt_name)
	                        .filter(op -> !arrayContains(bannedOperator, op) && !arrayContains(picked, op))
	                        .toList();

					if (!availableOps.isEmpty()) {
						String op = availableOps.get(random.nextInt(availableOps.size()));
						processAction(new PlayerAction(player, "BAN", op, null));
						break;
					}
	        	}

	        case "PICK" :
	        	if(this.selectedOps != "") {
	        		processAction(new PlayerAction(player, "PICK", this.selectedOps, null));
	        		this.selectedOps = "";
		            break;
	        	}else {
		        	List<String> pickable = operatorService.findAllOps().stream()
		                    .map(OperatorDTO::getChar_alt_name)
		                    .filter(op -> !arrayContains(bannedOperator, op) && !arrayContains(picked, op))
		                    .toList();

					if (!pickable.isEmpty()) {
						String op = pickable.get(random.nextInt(pickable.size()));
						processAction(new PlayerAction(player, "PICK", op, null));
						break;
					}
	        	}
	    }
	  }
	  
	  private void nextTurnInternal() {
		  	stepIndex++;
		    if (stepIndex < draftOrder.size()) {
		        DraftStep next = draftOrder.get(stepIndex);
		        currentPlayer = next.player();
		        phase = next.phase();
		        secondsLeft = TURN_SECONDS;
		    } else {
		        phase = "DONE";
		        currentPlayer = "";
		        secondsLeft = 0;
		        
		        broker.convertAndSend("/topic/lobby/" + lobbyId + "/end",
		                Map.of("message", "Ban/Pick finished", "secondsLeft", 30));

		        if (onGameEnd != null) {
		          scheduler.schedule(onGameEnd, Instant.now().plusSeconds(30));
		        }
		    }
	  }

//	  public void forceNextTurn() { 
//		  nextTurnInternal(); 
//		  broadcast(); 
//	  }
	  
//	  public void handleAction(PlayerAction action) {
//		  	forceNextTurn();
//	  }
	  
	  public synchronized void setPlayerAction(PlayerAction action) {
		  String prefix = "/topic/lobby/" + lobbyId;
		  if(action.getSquad() != "") {
			  this.selectedSquad = action.getSquad();
//			  broker.convertAndSend("/topic/selectedSquad", selectedSquad);
			  broker.convertAndSend(prefix + "/selectedSquad", selectedSquad);
		  }else if(action.getCharacter() != "") {
			  this.selectedOps = action.getCharacter();
//			  broker.convertAndSend("/topic/selectedOp", selectedOps);
			  broker.convertAndSend(prefix + "/selectedOp", selectedOps);
			  
		  }
	  }

	  public synchronized void processAction(PlayerAction action) {
		  	String prefix = "/topic/lobby/" + lobbyId;
			
		    if (stepIndex >= draftOrder.size()) return;

		    DraftStep step = draftOrder.get(stepIndex);
		    int slotIndex = getSlotIndex(step.slots()); // map "Ban 1" → index
		  
		  
		  switch (action.getType()) {
	        case "BAN SQUAD" : 
	        	bannedSquad[slotIndex] = action.getSquad();
	        	this.selectedSquad = "";
//	            broker.convertAndSend("/topic/bannedSquad", bannedSquad);			
	        	broker.convertAndSend(prefix + "/bannedSquad", bannedSquad);
	            break;
	        
	        case "BAN" : 
	        	bannedOperator[slotIndex] = action.getCharacter();
	        	this.selectedOps = "";
//	            broker.convertAndSend("/topic/bannedOps", bannedOperator);
				broker.convertAndSend(prefix + "/bannedOps", bannedOperator);
	            break;
	        
	        case "PICK" :
	            picked[slotIndex] = action.getCharacter();
	            this.selectedOps = "";
//	            broker.convertAndSend("/topic/picked", picked);
	            broker.convertAndSend(prefix + "/picked", picked);
	            break;
	    }

	    nextTurnInternal();
	    
	    if (stepIndex < draftOrder.size()) {
	        broadcast();
	    }
	  }
	  
	  private boolean arrayContains(String[] array, String value) {
		    if (value == "") return false;
		    for (String s : array) {
		        if (value.equals(s)) {
		            return true;
		        }
		    }
		    return false;
		}
	  
	  private int getSlotIndex(String slotName) {
		    return switch (slotName) {
		        case "Ban Squad 1" -> 0;
		        case "Ban Squad 2" -> 1;

		        case "Ban 1" -> 0;
		        case "Ban 2" -> 1;
		        case "Ban 3" -> 2;
		        case "Ban 4" -> 3;
		        case "Ban 5" -> 4;
		        case "Ban 6" -> 5;

		        case "Pick 1" -> 0;
		        case "Pick 2" -> 1;
		        case "Pick 3" -> 2;
		        case "Pick 4" -> 3;
		        case "Pick 5" -> 4;
		        case "Pick 6" -> 5;
		        case "Pick 7" -> 6;
		        case "Pick 8" -> 7;
		        case "Pick 9" -> 8;
		        case "Pick 10" -> 9;

		        default -> throw new IllegalArgumentException("Unknown slot: " + slotName);
		    };
		}
}
