package com.scaler.userservice.dtos;

import java.util.HashSet;
import java.util.Set;

import com.scaler.userservice.models.Role;
import com.scaler.userservice.models.User;

public class UserDto {
	private String email;
	private Set<Role> roles = new HashSet<>();
	//we are not sending password to userdto bcos we don't want password to external client so not private string password
	public static UserDto from(User user) {
		UserDto userDto = new UserDto();
		userDto.setEmail(user.getEmail());
        userDto.setRoles(user.getRoles());
		return userDto;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public Set<Role> getRoles() {
		return roles;
	}

	public void setRoles(Set<Role> roles) {
		this.roles = roles;
	}
}