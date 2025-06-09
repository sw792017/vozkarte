package com.stanica.vozkarte.controller;

import com.stanica.vozkarte.dto.LoginDTO;
import com.stanica.vozkarte.dto.RegisterUserDTO;
import com.stanica.vozkarte.dto.UserDTO;
import com.stanica.vozkarte.entity.User;
import com.stanica.vozkarte.service.UserService;
import com.stanica.vozkarte.service.impl.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.AllArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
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

    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO, HttpServletResponse response, HttpServletRequest request) {
        try {
            User user = userService.findUserByEmail(loginDTO.getEmail());

            if (passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
                // Stavljamo podatke u JSESSIONID cookie
                HttpSession session = request.getSession(true);
                session.setAttribute("userId", user.getId());
                session.setAttribute("role", user.getRole());

                List<SimpleGrantedAuthority> authorities = List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole()));
                UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(user.getEmail(), null, authorities);
                SecurityContextHolder.getContext().setAuthentication(auth);

                return ResponseEntity.ok("Uspješan login");
            } else {
                return new ResponseEntity<>("Pogrešan email ili lozinka", HttpStatus.UNAUTHORIZED);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> createUser(@RequestBody RegisterUserDTO userDTO) {
        try {
            RegisterUserDTO savedUser = userService.createUser(userDTO);
            return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
        }catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PostMapping("/registerAdmin")
    public ResponseEntity<?> createAdmin(@RequestBody RegisterUserDTO userDTO) {
        try{
            RegisterUserDTO savedUser = userService.createAdmin(userDTO);
            return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
        }catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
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
