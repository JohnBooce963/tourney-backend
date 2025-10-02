package com.backend.backend.model;

public class OperatorDTO {
	private String char_name;
	private String char_alt_name;
	private int char_rarity;
	private String char_class;
	private int char_playable;
	private String char_img;
	
	public OperatorDTO() {
		
	}
	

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
	public String getChar_img() {
		return char_img;
	}
	public void setChar_img(String char_img) {
		this.char_img = char_img;
	}
	@Override
	public String toString() {
		return "OperatorDTO [char_name=" + char_name + ", char_alt_name=" + char_alt_name + ", char_rarity="
				+ char_rarity + ", char_class=" + char_class + ", char_playable=" + char_playable + ", char_img=" + char_img + "]";
	}
	
	
}
