package com.backend.backend.service;


import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import com.backend.backend.model.*;

import java.util.*;

@Service
@EnableScheduling
public class LobbyService {
	private final Map<String, Map<Integer, String>> playersByLobby = new HashMap<>();
    private final Map<String, Map<String, Object>> lobbyMeta = new HashMap<>();
    private final Map<String, GameService> gameServices = new HashMap<>();

    private final SimpMessagingTemplate broker;
    private final OperatorService operatorService;
    private final SquadService squadService;
    private final TaskScheduler scheduler;

    public LobbyService(
            SimpMessagingTemplate broker,
            OperatorService operatorService,
            SquadService squadService,
            TaskScheduler scheduler
    ) {
        this.broker = broker;
        this.operatorService = operatorService;
        this.squadService = squadService;
        this.scheduler = scheduler;
    }

//    public String createLobby(String name, int theme) {
//        String lobbyId = UUID.randomUUID().toString();
//
//        playersByLobby.put(lobbyId, new HashMap<>()); // slots
//        lobbyMeta.put(lobbyId, new HashMap<>(Map.of(
//                "id", lobbyId,
//                "name", name,
//                "theme", theme,
//                "players", new ArrayList<>()
//        )));
//
//        // prepare a GameService for this lobby, but don’t start draft yet
//        GameService game = new GameService(broker, lobbyId, theme, operatorService, squadService);
//        gameServices.put(lobbyId, game);
//
//        // notify clients that a new lobby exists
//        broker.convertAndSend("/topic/lobby/" + lobbyId, lobbyId);
//        broker.convertAndSend("/topic/lobby/"+ lobbyId +"/theme", theme);
//
//        return lobbyId;
//    }
    
    public String createLobby(String name, int theme) {
        String lobbyId = UUID.randomUUID().toString();
        String ownerToken = UUID.randomUUID().toString();

        // initialize slots once
        Map<Integer, String> slots = new HashMap<>();
        slots.put(1, null);
        slots.put(2, null);

        // store in both maps
        playersByLobby.put(lobbyId, slots);

        Map<String, Object> meta = new HashMap<>();
        meta.put("id", lobbyId);
        meta.put("name", name);
        meta.put("theme", theme);
        meta.put("players", new HashMap<>(slots)); // copy to avoid accidental mutations
        meta.put("ownerToken", ownerToken);

        lobbyMeta.put(lobbyId, meta);

        GameService game = new GameService(broker, lobbyId, theme, operatorService, squadService, scheduler);
        
        game.setOnGameEnd(() -> {
            playersByLobby.remove(lobbyId);
            lobbyMeta.remove(lobbyId);
            gameServices.remove(lobbyId);
            broker.convertAndSend("/topic/lobby", getAllLobbies());
        });

        
        gameServices.put(lobbyId, game);

        broker.convertAndSend("/topic/lobby/" + lobbyId, lobbyId);
        
        broker.convertAndSend("/topic/lobby", getAllLobbies());

        return lobbyId;
    }

    public GameService getGameService(String lobbyId) {
        return gameServices.get(lobbyId);
    }

//    public boolean joinLobby(String lobbyId, String playerName) {
//        List<String> players = lobbies.getOrDefault(lobbyId, new ArrayList<>());
//        if (players.size() >= 2) {
//            return false; // Lobby full
//        }
//
//        if (!players.contains(playerName)) {
//            players.add(playerName);
//        }
//        lobbies.put(lobbyId, players);
//
//        // update metadata with current players
//        lobbyMeta.get(lobbyId).put("players", players);
//
//        // if both players joined, start the draft
//        if (players.size() == 2) {
//            GameService game = gameServices.get(lobbyId);
//            if (game != null) {
//                game.startDraft();
//            }
//        }
//
//        return true;
//    }
    
    public Map<String, Object> joinLobby(String lobbyId, String playerName, int slot) {
        Map<Integer, String> slots = playersByLobby.get(lobbyId);
        if (slots == null) throw new IllegalArgumentException("Lobby not found");

        if (slot != 1 && slot != 2) throw new IllegalArgumentException("Invalid slot");
        if (slots.get(slot) != null) {
            throw new IllegalStateException("Slot already taken");
        }

        slots.put(slot, playerName);

        Map<String, Object> lobby = lobbyMeta.get(lobbyId);
        lobby.put("players", new HashMap<>(slots)); // keep lobbyMeta in sync

        broker.convertAndSend("/topic/lobby/" + lobbyId, lobby);
        
        return lobby;
    }
    
    public void startGame(String lobbyId) {
    	if (isLobbyFull(lobbyId)) {
            GameService game = gameServices.get(lobbyId);
            if (game != null) {
                game.startDraft();
                
                broker.convertAndSend("/topic/lobby/" + lobbyId + "/start", 
                        Map.of("message", "Draft starting", "id", lobbyId));
                   
            }
        }else {
        	throw new IllegalStateException("Cannot Start! Lobby isn't full yet");
        }
    }

    public Map<String, Object> getLobbyInfo(String lobbyId) {
        return lobbyMeta.getOrDefault(lobbyId, Map.of());
    }

    public Collection<Map<String, Object>> getAllLobbies() {
        return lobbyMeta.values();
    }
    
    public boolean isLobbyFull(String lobbyId) {
    	Map<Integer, String> slots = playersByLobby.get(lobbyId);
    	if (slots == null) {
            throw new IllegalArgumentException("Lobby not found");
        }

        return slots.get(1) != null && slots.get(2) != null;
    }
    
    public Map<String, Object> flipCoin(String lobbyId) {
        if (!lobbyMeta.containsKey(lobbyId)) {
            throw new IllegalArgumentException("Lobby not found");
        }

        String result = Math.random() < 0.5 ? "Heads" : "Tails";

        Map<String, Object> response = Map.of(
                "lobbyId", lobbyId,
                "result", result
        );

        // Broadcast to all players in this lobby
        broker.convertAndSend("/topic/lobby/" + lobbyId + "/coin", response);

        return response;
    }
    
    public boolean deleteLobby(String lobbyId, String providedToken) {
        Map<String, Object> lobby = lobbyMeta.get(lobbyId);
        if (lobby == null) return false;

        String realToken = (String) lobby.get("ownerToken");
        if (!Objects.equals(realToken, providedToken)) {
            return false; // not allowed
        }
    	
    	playersByLobby.remove(lobbyId);
        lobbyMeta.remove(lobbyId);
        gameServices.remove(lobbyId);

        // Notify all subscribers that lobby is gone
        broker.convertAndSend("/topic/lobby/" + lobbyId + "/deleted",
                Map.of("message", "Lobby deleted", "id", lobbyId));

        // Also refresh lobby list for everyone
        broker.convertAndSend("/topic/lobby", getAllLobbies());
        
        return true;
    }
    
    public Map<String, Object> cancelRole(String lobbyId, int slot) {
        Map<Integer, String> slots = playersByLobby.get(lobbyId);
        if (slots == null) throw new IllegalArgumentException("Lobby not found");

        slots.put(slot, null); // free up the slot
        Map<String, Object> lobby = lobbyMeta.get(lobbyId);
        lobby.put("players", new HashMap<>(slots));

        broker.convertAndSend("/topic/lobby/" + lobbyId, lobby);
        return lobby;
    }

    public Map<String, Object> leaveLobby(String lobbyId, String playerName) {
        Map<Integer, String> slots = playersByLobby.get(lobbyId);
        if (slots == null) throw new IllegalArgumentException("Lobby not found");

        slots.replaceAll((s, v) -> playerName.equals(v) ? null : v); // clear if matching

        Map<String, Object> lobby = lobbyMeta.get(lobbyId);
        lobby.put("players", new HashMap<>(slots));

        broker.convertAndSend("/topic/lobby/" + lobbyId, lobby);
        return lobby;
    }

    /**
     * Tick all active games once per second.
     */
    @Scheduled(fixedRate = 1000)
    public void tickGames() {
        for (GameService game : gameServices.values()) {
            game.tick();
        }
    }
}
