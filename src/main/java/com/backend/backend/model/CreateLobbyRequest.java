package com.backend.backend.model;

public class CreateLobbyRequest {
	private String lobbyName;
	private int lobbyTheme;
	
	public String getLobbyName() {
		return lobbyName;
	}
	public void setLobbyName(String lobbyName) {
		this.lobbyName = lobbyName;
	}
	public int getLobbyTheme() {
		return lobbyTheme;
	}
	public void setLobbyTheme(int lobbyTheme) {
		this.lobbyTheme = lobbyTheme;
	}
	
	
}
