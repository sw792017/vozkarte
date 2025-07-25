package com.stanica.vozkarte.controller;

import com.stanica.vozkarte.dto.LoginDTO;
import com.stanica.vozkarte.dto.LoginResponseDTO;
import com.stanica.vozkarte.dto.RegisterUserDTO;
import com.stanica.vozkarte.dto.UserDTO;
import com.stanica.vozkarte.entity.User;

import com.stanica.vozkarte.exception.EmailAlreadyExistsException;
import com.stanica.vozkarte.mapper.UserMapper;
import com.stanica.vozkarte.repository.UserRepository;
import com.stanica.vozkarte.service.UserService;
import com.stanica.vozkarte.service.impl.AuthService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.AllArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
import static com.stanica.vozkarte.service.impl.UserServiceImpl.hideEmail;

@AllArgsConstructor
@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private PasswordEncoder passwordEncoder;
    private final UserRepository userRepository;

    private UserService userService;
/*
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
*/
    @GetMapping("/logout")//verujem da ima na 2 logout-a. jedan je ovde a drugi u mislim auth nesto ili nzm
    public ResponseEntity<?> logout(HttpServletRequest request) {
        request.getSession().invalidate(); // Briše sesiju
        SecurityContextHolder.clearContext(); // Briše autentifikaciju iz konteksta
        return ResponseEntity.ok().body(new HashMap<String, String>() {{
            put("message", "Uspješan logout");
        }});
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO loginDTO, HttpServletRequest request) {
        try {
            User user = userService.findUserByEmail(loginDTO.getEmail());
            if (passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
                String jwt = userService.verify(loginDTO, user.getRole());

                LoginResponseDTO responseDTO = new LoginResponseDTO();
                responseDTO.setToken(jwt);
                responseDTO.setIme(user.getFirstName());
                responseDTO.setPrezime(user.getLastName());
                responseDTO.setRole(user.getRole().name());
                return new ResponseEntity<>(responseDTO, HttpStatus.OK);//vrati JWT token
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

    @PreAuthorize("hasRole('ADMIN')")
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
    @PostMapping("/registerConductor")
    public ResponseEntity<?> createConductor(@Valid @RequestBody RegisterUserDTO userDTO, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return ResponseEntity.badRequest().body(bindingResult.getAllErrors());
        }
        try {
            RegisterUserDTO savedUser = userService.createConductor(userDTO);
            return new ResponseEntity<>(savedUser, HttpStatus.CREATED);
        } catch (EmailAlreadyExistsException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).body(e.getMessage());
        }
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/users")
    public Page<User> getAllUsers(@RequestParam int page, @RequestParam int size) {
        Pageable pageable = PageRequest.of(page, size);
        return userRepository.findAll(pageable);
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

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('CONDUCTOR')")
    @GetMapping("/getMe")
    public ResponseEntity<?> getMe(HttpServletRequest request) {
        try {
            User user = userService.getMe(request);
            user.setId(null);// ne saljemo korisniku
            user.setEmail(hideEmail(user.getEmail()));// pokazujemo samo deo mejla
            return ResponseEntity.ok(UserMapper.userToUserDto(user));
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('CONDUCTOR')")
    @GetMapping("/getMeSafe")
    public ResponseEntity<?> getMeSafe(HttpServletRequest request) {
        try {
            User user = userService.getMe(request);
            user.setId(null);// ne saljemo korisniku
            //user.setEmail(hideEmail(user.getEmail()));// posto trazi mail
            return ResponseEntity.ok(UserMapper.userToUserDto(user));
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }

    @PreAuthorize("hasRole('USER') or hasRole('ADMIN') or hasRole('CONDUCTOR')")
    @PostMapping("/updateMe")
    public ResponseEntity<?> updateUser(@Valid @RequestBody UserDTO userDTO,  HttpServletRequest request) {
        try {
            User user = userService.getMe(request);
            UserDTO updatedUser = userService.updateUser(user.getId(), userDTO);  // Logika za ažuriranje
            return ResponseEntity.ok(updatedUser);
        } catch (Exception e) {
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
