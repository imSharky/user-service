package com.scaler.userservice.models;

import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.ManyToOne;

@Entity
public class Session extends BaseModel {
	private String token;
	private Date expiringAt;
	@ManyToOne
	private User user;
	@Enumerated(EnumType.ORDINAL)
	private SessionStatus sessionStatus;

	public SessionStatus getSessionStatus() {
		return sessionStatus;
	}

	public void setSessionStatus(SessionStatus sessionStatus) {
		this.sessionStatus = sessionStatus;
	}

	public User getUser() {
		return user;
	}

	public void setUser(User user) {
		this.user = user;
	}

	public Date getExpiringAt() {
		return expiringAt;
	}

	public void setExpiringAt(Date expiringAt) {
		this.expiringAt = expiringAt;
	}

	public String getToken() {
		return token;
	}

	public void setToken(String token) {
		this.token = token;
	}

}