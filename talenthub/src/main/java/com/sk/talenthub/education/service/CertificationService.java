package com.sk.talenthub.education.service;

import java.util.List;

import com.sk.talenthub.education.dto.CertificationRequest;
import com.sk.talenthub.education.entity.Certification;
import com.sk.talenthub.user.entity.User;

public interface CertificationService {
	
	Certification creatioCertification(CertificationRequest certificationRequest, User user) ;
	
	Certification updateCertification(Long certificationId, CertificationRequest certificationRequest, User user) ;
	
	Certification getCertificationById(Long certificationId, User user) ;
	
	List<Certification> getAllCertifications(User user) ;
	
	void deleteCertification(Long certificationId, User user) ;

}
