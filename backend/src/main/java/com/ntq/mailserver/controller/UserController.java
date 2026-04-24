package com.ntq.mailserver.controller;

import com.ntq.mailserver.dto.UsersDTO;
import com.ntq.mailserver.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping
    public ResponseEntity<UsersDTO> createUser(@Valid @RequestBody UsersDTO usersDTO) {
        UsersDTO createdUser = userService.createUser(usersDTO);
        return new ResponseEntity<>(createdUser, HttpStatus.CREATED);
    }

    @PutMapping("/{refId}")
    public ResponseEntity<UsersDTO> updateUser(@PathVariable String refId,
                                               @RequestBody UsersDTO usersDTO) {
        UsersDTO updatedUser = userService.updateUser(refId, usersDTO);
        return new ResponseEntity<>(updatedUser, HttpStatus.OK);
    }

    @DeleteMapping("/{userId}")
    public ResponseEntity<Void> deleteUser(@PathVariable Integer userId) {
        userService.deleteUser(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UsersDTO> getUserById(@PathVariable Integer userId) {
        UsersDTO user = userService.getUserById(userId);
        return new ResponseEntity<>(user, HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<Page<UsersDTO>> getAllUsers(Pageable pageable) {
        Page<UsersDTO> users = userService.getAllUsers(pageable);
        return new ResponseEntity<>(users, HttpStatus.OK);
    }

    @GetMapping("/{userId}/office-manager")
    public ResponseEntity<UsersDTO> getOfficeManagerByUserId(@PathVariable Integer userId) {
        try {
            UsersDTO managerDTO = userService.getOfficeManagerByUserId(userId);
            return new ResponseEntity<>(managerDTO, HttpStatus.OK);
        } catch (RuntimeException e) {
            return new ResponseEntity<>(null, HttpStatus.BAD_REQUEST);
        }
    }
}