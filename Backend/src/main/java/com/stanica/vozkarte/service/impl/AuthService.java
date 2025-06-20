package com.stanica.vozkarte.service.impl;

import com.stanica.vozkarte.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    @Autowired
    private UserRepository userRepository;

    public static final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    public static String hashPassword(String password) {
        return passwordEncoder.encode(password);
    }
<<<<<<< Updated upstream
}
=======


    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Korisnik nije pronađen"));

        Collection<SimpleGrantedAuthority> authorities = new ArrayList<>();
        authorities.add(new SimpleGrantedAuthority(user.getRole().name()));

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
>>>>>>> Stashed changes
