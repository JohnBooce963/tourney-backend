package com.backend.backend.model;

import java.sql.Blob;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

@Entity
public class Squad {
	
	@Id
	private String squad_id;
	private String squad_name;
	private int squad_theme;
	private Blob squad_img;
	
	public String getSquad_id() {
		return squad_id;
	}
	public void setSquad_id(String squad_id) {
		this.squad_id = squad_id;
	}
	public String getSquad_name() {
		return squad_name;
	}
	public void setSquad_name(String squad_name) {
		this.squad_name = squad_name;
	}
	public int getSquad_theme() {
		return squad_theme;
	}
	public void setSquad_theme(int squad_theme) {
		this.squad_theme = squad_theme;
	}
	public Blob getSquad_img() {
		return squad_img;
	}
	public void setSquad_img(Blob squad_img) {
		this.squad_img = squad_img;
	}
	
	@Override
	public String toString() {
		return "Squad [squad_id=" + squad_id + ", squad_name=" + squad_name + ", squad_theme=" + squad_theme
				+ ", squad_img=" + squad_img + "]";
	}
	
	

}
