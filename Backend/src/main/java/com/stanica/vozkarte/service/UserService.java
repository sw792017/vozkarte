package com.stanica.vozkarte.service;

import com.stanica.vozkarte.dto.LoginDTO;
import com.stanica.vozkarte.dto.RegisterUserDTO;
import com.stanica.vozkarte.dto.UserDTO;
import com.stanica.vozkarte.entity.Role;
import com.stanica.vozkarte.entity.User;

public interface UserService {
    RegisterUserDTO createUser(RegisterUserDTO userDTO);
    RegisterUserDTO createAdmin(RegisterUserDTO userDTO);
    UserDTO getUserById(Long id);
    UserDTO getUserByEmail(String email);

    User findUserById(Long id);

    User findUserByEmail(String email);

    UserDTO updateUser(Long id, UserDTO userDTO);
    UserDTO verifyUser(Long id);

    String verify(LoginDTO user, Role role);
}
