package com.scaler.userservice.services;

import org.springframework.stereotype.Service;

import com.scaler.userservice.models.Role;
import com.scaler.userservice.repositories.RoleRepository;

@Service
public class RoleService {
	private RoleRepository roleRepository;

	public RoleService(RoleRepository roleRepository) {
		this.roleRepository = roleRepository;
	}

	public Role createRole(String name){
		Role role = new Role();
		role.setRole(name);
		return roleRepository.save(role);
	}
}