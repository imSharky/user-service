package com.scaler.userservice.controllers;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.scaler.userservice.dtos.CreateRoleRequestDto;
import com.scaler.userservice.models.Role;
import com.scaler.userservice.services.RoleService;

@RestController
@RequestMapping("/roles")
public class RoleController {
	private RoleService roleService;

	public RoleController(RoleService roleService) {
		this.roleService = roleService;
	}

	@PostMapping
	public ResponseEntity<Role> createRole(@RequestBody CreateRoleRequestDto request){
		Role role = roleService.createRole(request.getName());
		return new ResponseEntity<>(role, HttpStatus.OK);
	}
}