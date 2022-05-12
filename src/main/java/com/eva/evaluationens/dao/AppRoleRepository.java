package com.eva.evaluationens.dao;


import java.util.List;


import org.springframework.data.jpa.repository.JpaRepository;

import com.eva.evaluationens.entities.AppRole;


public interface AppRoleRepository extends JpaRepository<AppRole, String> {
	AppRole findByAppRoleName(String appRoleName);
}
