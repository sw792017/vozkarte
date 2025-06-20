package com.stanica.vozkarte.controller;

import com.stanica.vozkarte.dto.LoginDTO;
import com.stanica.vozkarte.dto.RegisterUserDTO;
import com.stanica.vozkarte.dto.UserDTO;
import com.stanica.vozkarte.entity.User;
<<<<<<< Updated upstream
=======
import com.stanica.vozkarte.exception.EmailAlreadyExistsException;
import com.stanica.vozkarte.repository.UserRepository;
>>>>>>> Stashed changes
import com.stanica.vozkarte.service.UserService;
import com.stanica.vozkarte.service.impl.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.*;

import static com.stanica.vozkarte.service.impl.AuthService.passwordEncoder;

@AllArgsConstructor
@RestController
@RequestMapping("/api/user")
public class UserController {
<<<<<<< Updated upstream

=======
    @Autowired
    private PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;
>>>>>>> Stashed changes
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        try {
            User user = userService.findUserByEmail(loginDTO.getEmail());

            if (passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
                HttpSession session = request.getSession(true);
                session.setAttribute("userId", user.getId());
                session.setAttribute("role", user.getRole());

                UserDTO userDTO = userService.getUserById(user.getId()); // napravi DTO sa osnovnim podacima
                return ResponseEntity.ok(userDTO);
            } else {
                return new ResponseEntity<>("Pogrešan email ili lozinka", HttpStatus.UNAUTHORIZED);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/logout")//verujem da ima na 2 logout-a. jedan je ovde a drugi u mislim auth nesto ili nzm
    public ResponseEntity<?> logout(HttpServletRequest request) {
        request.getSession().invalidate(); // Briše sesiju
        SecurityContextHolder.clearContext(); // Briše autentifikaciju iz konteksta
        return ResponseEntity.ok("Uspješan logout");
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        try {
            User user = userService.findUserByEmail(loginDTO.getEmail());
            if (passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
                return new ResponseEntity<>(userService.verify(loginDTO), HttpStatus.OK);//vrati JWT token
            } else {
                return new ResponseEntity<>("Pogrešan email ili lozinka", HttpStatus.UNAUTHORIZED);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> createUser(@Valid @RequestBody RegisterUserDTO userDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        try {
            RegisterUserDTO savedUser = userService.createUser(userDTO);
            return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
        } catch (EmailAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PostMapping("/registerAdmin")
    public ResponseEntity<?> createAdmin(@Valid @RequestBody RegisterUserDTO userDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        try {
            RegisterUserDTO savedUser = userService.createAdmin(userDTO);
            return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
        } catch (EmailAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public ResponseEntity<?> getUser(@PathVariable("id") Long id) {
        try{
            UserDTO userDTO = userService.getUserById(id);
            return ResponseEntity.ok(userDTO);
        }catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<?> verifyUser(@RequestBody Long id) {
        try{
            UserDTO userDTO = userService.verifyUser(id);
            return ResponseEntity.ok(userDTO);
        }catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }




    @GetMapping("/debug-session")
    public ResponseEntity<?> debugSession(HttpSession session) {
        Map<String, Object> sessionAttributes = new HashMap<>();
        Enumeration<String> attributeNames = session.getAttributeNames();

        while (attributeNames.hasMoreElements()) {
            String attributeName = attributeNames.nextElement();
            Object attributeValue = session.getAttribute(attributeName);
            sessionAttributes.put(attributeName, attributeValue);
        }

        return ResponseEntity.ok(sessionAttributes);
    }
}
