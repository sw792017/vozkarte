package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.dto.RegisterUserDTO;
import com.stanica.vozkarte.entity.User;
import com.stanica.vozkarte.exception.EmailAlreadyExistsException;
import com.stanica.vozkarte.exception.ResourceNotFoundException;
import com.stanica.vozkarte.mapper.UserMapper;
import com.stanica.vozkarte.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collection;

@Service
public class AuthService implements UserDetailsService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Autowired
    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Korisnik nije pronađen"));

        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(user.getRole()));

        return new org.springframework.security.core.userdetails.User(user.getEmail(), user.getPassword(), authorities);
    }

    public RegisterUserDTO createUser(RegisterUserDTO userDTO) {
        if (userRepository.existsByEmail(userDTO.getEmail())) {
            throw new EmailAlreadyExistsException("Email već postoji.");
        }

        String hashedPassword = passwordEncoder.encode(userDTO.getPassword());

        User user = UserMapper.registerUserDtoToUser(userDTO, "ROLE_USER", hashedPassword);

        User savedUser = userRepository.save(user);

        return UserMapper.userToRegisterUserDto(savedUser);
    }
}