package com.scaler.userservice.dtos;

import java.util.List;

import com.scaler.userservice.models.Role;

public class SetUserRolesRequestDto {
	private List<Long> roleIds;

	public List<Long> getRoleIds() {
		return roleIds;
	}

	public void setRoleIds(List<Long> roleIds) {
		this.roleIds = roleIds;
	}
}