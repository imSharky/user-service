package com.scaler.userservice.dtos;

public class LogoutRequestDto {
	private String token;
	private Long userId;
	//why both token & userId just if 2 people having the same token so that it logs out the correct session

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

	public Long getUserId() {
		return userId;
	}

	public void setUserId(Long userId) {
		this.userId = userId;
	}
}