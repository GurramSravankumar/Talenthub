package com.sk.talenthub.profile.service;

import java.util.List;

import com.sk.talenthub.profile.dto.AddressRequest;
import com.sk.talenthub.profile.entity.Address;
import com.sk.talenthub.profile.enums.AddressType;
import com.sk.talenthub.user.entity.User;

public interface AddressService {
	
	Address getMyAddress(User user,AddressType type);
	
	List<Address> getMyAddresses(User user);
	
	

	Address saveMyAddress(User user, AddressRequest request);

	void deleteMyAddress(User user, AddressType type);

}
