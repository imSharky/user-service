package com.scaler.userservice.dtos;

public class ValidateTokenRequestDto {
	private Long userId;
	private String token;
	//validates if there's a token in my db for this particular userId that is not expiry

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}
}