package com.backend.backend.model;

public class PlayerAction{
	private String player; 
	private String type;
	private String character;
	private String squad;
	
	public PlayerAction(String player, String type, String character, String squad) {
		super();
		this.player = player;
		this.type = type;
		this.character = character;
		this.squad = squad;
	}
	
	public String getPlayer() {
		return player;
	}
	public void setPlayer(String player) {
		this.player = player;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}
	public String getCharacter() {
		return character;
	}
	public void setCharacter(String character) {
		this.character = character;
	}
	public String getSquad() {
		return squad;
	}
	public void setSquad(String squad) {
		this.squad = squad;
	}
	
	
	
	
	
	
}
