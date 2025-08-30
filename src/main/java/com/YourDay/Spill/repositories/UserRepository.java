package com.YourDay.Spill.repositories;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.YourDay.Spill.entities.User;
import com.YourDay.Spill.enums.UserRole;

@Repository
public interface UserRepository extends JpaRepository<User,Long>{
	
	Optional<User> findFirstByEmail(String username);

	Optional<User> findByUserRole(UserRole userRole);

}
