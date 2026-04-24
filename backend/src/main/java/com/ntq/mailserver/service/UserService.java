package com.ntq.mailserver.service;

import com.ntq.mailserver.dto.UsersDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserService {
    UsersDTO createUser(UsersDTO usersDTO);
    UsersDTO updateUser(String refId, UsersDTO usersDTO);
    void deleteUser(Integer userId);
    UsersDTO getUserById(Integer userId);
    Page<UsersDTO> getAllUsers(Pageable pageable);
    UsersDTO getOfficeManagerByUserId(Integer userId); // Thêm phương thức mới
    UsersDTO getMyOfficeManager();
    UsersDTO findByRefId(String refId);
}