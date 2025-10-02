package com.backend.backend.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.*;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.DestinationVariable;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.SendTo;

import com.backend.backend.model.*;
import com.backend.backend.service.*;

@Controller
@RequestMapping("/lobby")
public class LobbyController {
    private final LobbyService lobbyService;

    public LobbyController(LobbyService lobbyService) {
        this.lobbyService = lobbyService;
    }

    @PostMapping
    public ResponseEntity<Map<String, Object>> createLobby(@RequestBody CreateLobbyRequest req) {
        String lobbyId = lobbyService.createLobby(req.getLobbyName(), req.getLobbyTheme());
        return ResponseEntity.ok(lobbyService.getLobbyInfo(lobbyId));
    }

    @GetMapping
    public ResponseEntity<Collection<Map<String, Object>>> getLobbies() {
        return ResponseEntity.ok(lobbyService.getAllLobbies());
    }

    @GetMapping("/{id}")
    public ResponseEntity<Map<String, Object>> getLobby(@PathVariable String id) {
        return ResponseEntity.ok(lobbyService.getLobbyInfo(id));
    }
    
    @PostMapping("/{lobbyId}/join")
    public ResponseEntity<Map<String, Object>> joinLobby(
            @PathVariable String lobbyId,
            @RequestBody JoinRequest req) {

        String name = req.getPlayerName();
        int slot = req.getSlot();

        return ResponseEntity.ok(lobbyService.joinLobby(lobbyId, name, slot));
    }
    
    @MessageMapping("/lobby/{lobbyId}/confirmedAction")
    @SendTo("/topic/lobby/{lobbyId}/actions")
    public void handleConfirmedAction(@DestinationVariable String lobbyId, PlayerAction action) {
        GameService game = lobbyService.getGameService(lobbyId);
        if (game != null) {
            game.processAction(action);
        }
    }

    @MessageMapping("/lobby/{lobbyId}/selectedAction")
    @SendTo("/topic/lobby/{lobbyId}/actions")
    public void handleSelectedAction(@DestinationVariable String lobbyId, PlayerAction action) {
        GameService game = lobbyService.getGameService(lobbyId);
        if (game != null) {
            game.setPlayerAction(action);
        }
    }
    
    @MessageMapping("/lobby/{lobbyId}/joinSocket")
    public void onSocketJoin(@DestinationVariable String lobbyId) {
        GameService game = lobbyService.getGameService(lobbyId);
        if (game != null) {
            game.broadcast(); // force send full state again
        }
    }
    
    @PostMapping("/{lobbyId}/cancel/{slot}")
    public ResponseEntity<Map<String, Object>> cancelRole(
            @PathVariable String lobbyId,
            @PathVariable int slot) {
        return ResponseEntity.ok(lobbyService.cancelRole(lobbyId, slot));
    }

    @PostMapping("/{lobbyId}/leave")
    public ResponseEntity<Map<String, Object>> leave(@PathVariable String lobbyId, @RequestBody Map<String, String> req) {
        return ResponseEntity.ok(lobbyService.leaveLobby(lobbyId, req.get("playerName")));
    }
    
    @GetMapping("/{lobbyId}/flip")
    public ResponseEntity<Map<String, Object>> flipCoin(@PathVariable String lobbyId) {
        return ResponseEntity.ok(lobbyService.flipCoin(lobbyId));
    }
    
    @MessageMapping("/lobby/{lobbyId}/flip")
    public ResponseEntity<Map<String, Object>> flipCoinWithWebSocket(@DestinationVariable String lobbyId) {
    	return ResponseEntity.ok(lobbyService.flipCoin(lobbyId));
    }
    
    @MessageMapping("/lobby/{lobbyId}/startDraft")
    public void startGame(@DestinationVariable String lobbyId){
    	lobbyService.startGame(lobbyId);
    }
    
    @PostMapping("/{lobbyId}/delete")
    public ResponseEntity<?> deleteLobby(
            @PathVariable String lobbyId,
            @RequestBody Map<String, String> req) {

        String providedToken = req.get("ownerToken");
        if (providedToken == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Missing token"));
        }

        boolean deleted = lobbyService.deleteLobby(lobbyId, providedToken);
        if (!deleted) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(Map.of("error", "Not lobby owner or lobby not found"));
        }

        return ResponseEntity.ok(Map.of("deleted", true));
    }

}
