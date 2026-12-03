package com.sk.talenthub.profile.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.sk.talenthub.profile.entity.Address;
import com.sk.talenthub.profile.entity.Profile;
import com.sk.talenthub.profile.enums.AddressType;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {
	
	Optional<Address> findByProfileAndType(Profile profile, AddressType type);
	
	List<Address> findByProfile(Profile profile);
	

}
