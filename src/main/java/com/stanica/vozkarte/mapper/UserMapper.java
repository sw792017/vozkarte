package com.stanica.vozkarte.mapper;

import com.stanica.vozkarte.dto.RegisterUserDTO;
import com.stanica.vozkarte.dto.UserDTO;
import com.stanica.vozkarte.entity.User;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static com.stanica.vozkarte.service.impl.AuthService.hashPassword;

public class UserMapper {


    public static UserDTO userToUserDto(User user){
        return new UserDTO(
                user.getId(),
                user.getEmail(),
                user.getRole(),
                user.getFirstName(),
                user.getLastName(),
                user.getDateOfBirth(),
                user.getPhone(),
                user.getVerified()
        );
    }

    public static User userDtoToUser(UserDTO user){
        return new User(
                user.getId(),
                user.getEmail(),
                null,
                user.getRole(),
                user.getFirstName(),
                user.getLastName(),
                user.getDateOfBirth(),
                user.getPhone(),
                user.getVerified()
        );
    }

    public static User registerUserDtoToUser(RegisterUserDTO user, String role){
        return new User(
                null,
                user.getEmail(),
                hashPassword(user.getPassword()),
                role,
                user.getFirstName(),
                user.getLastName(),
                user.getDateOfBirth(),
                user.getPhone(),
                false
        );
    }

    public static RegisterUserDTO userToRegisterUserDto(User user) {
        return new RegisterUserDTO(
                user.getEmail(),
                null,
                user.getFirstName(),
                user.getLastName(),
                user.getDateOfBirth(),
                user.getPhone()
        );
    }
}
