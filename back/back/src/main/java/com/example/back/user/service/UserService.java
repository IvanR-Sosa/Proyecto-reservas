package com.example.back.user.service;

import com.example.back.user.dto.UserResponse;
import com.example.back.user.entity.Role;
import com.example.back.user.entity.User;
import com.example.back.user.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional(readOnly = true)
    public List<UserResponse> findAll() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::new)
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserResponse findById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Usuario no encontrado"));
        return new UserResponse(user);
    }

    @Transactional(readOnly = true)
    public UserResponse findByUsername(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(()->new RuntimeException("Usuario no encontrado"));
        return new UserResponse(user);
    }
    @Transactional(readOnly = true)
    public UserResponse findByEmail(String email) {
        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
        return new UserResponse(user);
    }

    @Transactional
    public UserResponse update(Long id, User userU){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Usuario no encontrado"));
        user.setName(userU.getName());
        user.setLastName(userU.getLastName());

        User userUpdated = userRepository.save(user);
        return  new UserResponse(userUpdated);
    }

    @Transactional
    public void delete(Long id) {
        User userDelete = userRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Usuario no encontrado"));
        if(userRepository.countByRole(Role.ADMIN)<=1 && userDelete.getRole().equals(Role.ADMIN)){
            throw new RuntimeException("No se puede elminar al unico administrador");
        }
        userRepository.deleteById(id);

    }

    @Transactional
    public UserResponse updateRole(Long id, String newRole, Long requesterId){
        User user = userRepository.findById(id)
                .orElseThrow(()-> new RuntimeException("Usuario no encontrado"));
        Role role;
        try {
            role = Role.valueOf(newRole.trim().toUpperCase());
        }catch (IllegalArgumentException | NullPointerException e){
            throw new RuntimeException("Rol Invalido " + newRole);
        }
        Boolean removingAdmin =
                user.getRole() == Role.ADMIN && role != Role.ADMIN;
        if(removingAdmin && id.equals(requesterId)){
            throw new IllegalArgumentException("No puedes quitar tu propio rol de Administrador");
        }
        if(removingAdmin && userRepository.countByRole(Role.ADMIN)<=1){
            throw new IllegalArgumentException("No puedes quitar el ultimo rol de Administrador ");
        }
        user.setRole(role);
        User updatedUser = userRepository.save(user);
        return  new UserResponse(updatedUser);
    }

    @Transactional
    public void changePassword(Long id, String newPassword) {

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Usuario no encontrado con ID: " + id));

        String encryptedPassword = passwordEncoder.encode(newPassword);
        user.setPassword(encryptedPassword);
        userRepository.saveAndFlush(user);

    }
}
