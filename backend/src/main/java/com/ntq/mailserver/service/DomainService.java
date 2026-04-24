package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.DomainsDTO;

import java.util.List;

public interface DomainService {
    // Thêm domain mới
    DomainsDTO createDomain(DomainsDTO domainsDTO);

    // Xóa domain theo ID
    void deleteDomain(Integer domainId);

    // Lấy tất cả domain
    List<DomainsDTO> getAllDomains();

    // Lấy domain theo ID
    DomainsDTO getDomainById(Integer domainId);
}