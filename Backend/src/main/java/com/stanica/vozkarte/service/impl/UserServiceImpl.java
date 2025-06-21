package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.LoginDTO;
import com.stanica.vozkarte.dto.RegisterUserDTO;
import com.stanica.vozkarte.dto.UserDTO;
import com.stanica.vozkarte.entity.Role;
import com.stanica.vozkarte.entity.User;
import com.stanica.vozkarte.exception.EmailAlreadyExistsException;
import com.stanica.vozkarte.exception.ResourceNotFoundException;
import com.stanica.vozkarte.mapper.UserMapper;
import com.stanica.vozkarte.repository.UserRepository;
import com.stanica.vozkarte.security.JWTService;
import com.stanica.vozkarte.service.UserService;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService {

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    AuthenticationManager authenticationManager;
    @Autowired
    JWTService jwtService;


    @Override
    public RegisterUserDTO createUser(RegisterUserDTO userDTO) {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Email već postoji.");
        }

        // Hash lozinke
        String hashedPassword = passwordEncoder.encode(userDTO.getPassword());

        // Napravi User entitet sa hashovanom lozinkom i enum rolom
        User user = UserMapper.registerUserDtoToUser(userDTO, "ROLE_USER", hashedPassword);

        User savedUser = userRepository.save(user);

        return UserMapper.userToRegisterUserDto(savedUser);
    }

    @Override
    public RegisterUserDTO createAdmin(RegisterUserDTO userDTO) {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Email već postoji.");
        }

        String hashedPassword = passwordEncoder.encode(userDTO.getPassword());

        User user = UserMapper.registerUserDtoToUser(userDTO, "ROLE_ADMIN", hashedPassword);

        User savedUser = userRepository.save(user);

        return UserMapper.userToRegisterUserDto(savedUser);
    }

    @Override
    public UserDTO getUserById(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Korisnik sa id " + id.toString() + " ne postoji"));
        return UserMapper.userToUserDto(user);
    }

    @Override
    public UserDTO getUserByEmail(String email) {
        User user = userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Korisnik sa mejlom " + email + " ne postoji"));
        return UserMapper.userToUserDto(user);
    }

    @Override
    public User findUserById(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Korisnik sa id " + id.toString() + " ne postoji"));
    }

    @Override
    public User findUserByEmail(String email) {
        return userRepository.findByEmail(email).orElseThrow(() -> new ResourceNotFoundException("Korisnik sa mejlom " + email + " ne postoji"));
    }

    @Override
    public UserDTO updateUser(Long id, UserDTO userDTO) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Korisnik sa id " + id.toString() + " ne postoji"));

        user.setEmail(userDTO.getEmail());
        user.setPhone(userDTO.getPhone());
        user.setFirstName(userDTO.getFirstName());
        user.setLastName(userDTO.getLastName());
        user.setDateOfBirth(userDTO.getDateOfBirth());

        userRepository.save(user);

        return UserMapper.userToUserDto(user);
    }

    @Override
    public UserDTO verifyUser(Long id) {
        User user = userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Korisnik sa id " + id.toString() + " ne postoji"));

        user.setVerified(true);

        userRepository.save(user);

        return UserMapper.userToUserDto(user);
    }

    @Override
    public String verify(LoginDTO user, Role role) {
        Authentication authentication =
                authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(user.getEmail(), user.getPassword()));
        if(authentication.isAuthenticated())
            return jwtService.generateToken(user.getEmail(), role);
        return "fail";
    }
}
