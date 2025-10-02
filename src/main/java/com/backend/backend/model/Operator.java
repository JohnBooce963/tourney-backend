package com.backend.backend.model;

import java.sql.Blob;

import jakarta.persistence.*;


@Entity
@Table(name = "OPERATOR")
public class Operator {
	
	@Id
	@Column(name="CHAR_NAME")
	private String char_name;
	
	@Column(name="CHAR_NAME_ALT")
	private String char_alt_name;
	
	@Column(name="CHAR_RARITY")
	private int char_rarity;
	
	@Column(name="CHAR_CLASS")
	private String char_class;
	
	@Column(name="CHAR_PLAYABLE")
	private int char_playable;
	
	@Column(name="CHAR_IMG")
	private Blob char_img;
	
	public String getChar_name() {
		return char_name;
	}
	public void setChar_name(String char_name) {
		this.char_name = char_name;
	}
	public String getChar_alt_name() {
		return char_alt_name;
	}
	public void setChar_alt_name(String char_alt_name) {
		this.char_alt_name = char_alt_name;
	}
	public int getChar_rarity() {
		return char_rarity;
	}
	public void setChar_rarity(int char_rarity) {
		this.char_rarity = char_rarity;
	}
	public String getChar_class() {
		return char_class;
	}
	public void setChar_class(String char_class) {
		this.char_class = char_class;
	}
	public int getChar_playable() {
		return char_playable;
	}
	public void setChar_playable(int char_playable) {
		this.char_playable = char_playable;
	}
	public Blob getChar_img() {
		return char_img;
	}
	public void setChar_img(Blob char_img) {
		this.char_img = char_img;
	}
	
	@Override
	public String toString() {
		return "Operator [char_name=" + char_name + ", char_alt_name=" + char_alt_name + ", char_rarity=" + char_rarity
				+ ", char_class=" + char_class + ", char_playable=" + char_playable + ", char_img=" + char_img + "]";
	}

	

	
	
	
	
	
	
}
