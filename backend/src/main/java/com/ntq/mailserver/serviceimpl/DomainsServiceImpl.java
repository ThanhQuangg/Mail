package com.ntq.mailserver.service.impl;

import com.ntq.mailserver.dto.DomainsDTO;
import com.ntq.mailserver.entity.Domains;
import com.ntq.mailserver.repository.DomainRepository;
import com.ntq.mailserver.service.DomainService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class DomainsServiceImpl implements DomainService {

    @Autowired
    private DomainRepository domainsRepository;

    @Override
    public DomainsDTO createDomain(DomainsDTO domainsDTO) {
        // Kiểm tra domain đã tồn tại chưa
        if (domainsRepository.existsByDomainName(domainsDTO.getDomainName())) {
            throw new RuntimeException("Domain name already exists");
        }

        // Chuyển DTO thành entity
        Domains domain = new Domains();
        domain.setDomainName(domainsDTO.getDomainName());
        domain.setIsActive(domainsDTO.getIsActive() != null ? domainsDTO.getIsActive() : true); // Mặc định active
        domain.setCreatedAt(LocalDateTime.now());

        // Lưu vào database
        Domains savedDomain = domainsRepository.save(domain);

        // Chuyển entity thành DTO để trả về
        return toDTO(savedDomain);
    }

    @Override
    public void deleteDomain(Integer domainId) {
        // Kiểm tra domain có tồn tại không
        Domains domain = domainsRepository.findById(domainId)
                .orElseThrow(() -> new RuntimeException("Domain not found with ID: " + domainId));

        // Xóa domain
        domainsRepository.delete(domain);
    }

    @Override
    public List<DomainsDTO> getAllDomains() {
        return domainsRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public DomainsDTO getDomainById(Integer domainId) {
        Domains domain = domainsRepository.findById(domainId)
                .orElseThrow(() -> new RuntimeException("Domain not found with ID: " + domainId));
        return toDTO(domain);
    }

    // Phương thức ánh xạ entity sang DTO
    private DomainsDTO toDTO(Domains domain) {
        DomainsDTO dto = new DomainsDTO();
        dto.setDomainId(domain.getDomainId());
        dto.setDomainName(domain.getDomainName());
        dto.setIsActive(domain.getIsActive());
        // Nếu muốn gửi createdAt
        // dto.setCreatedAt(domain.getCreatedAt().toString());
        return dto;
    }
}