package com.yunus.service;

import com.yunus.dto.AuthRequestDTO;
import com.yunus.model.Role;
import com.yunus.model.User;
import com.yunus.repository.RoleRepository;
import com.yunus.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.codec.AbstractSingleValueEncoder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import com.yunus.model.Role.RoleName;

@Service
public class UserService {

    @Autowired
    private BCryptPasswordEncoder encoder;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private UserRepository userRepository;

    public User saveUser(AuthRequestDTO requestDTO) {

        User user = new User();
        user.setUsername(requestDTO.getUsername());
        user.setSurname(requestDTO.getSurname());
        user.setPassword(encoder.encode(requestDTO.getPassword()));

        Role userRole = roleRepository.findByName(RoleName.USER)
                .orElseThrow(() -> new RuntimeException("Error: Role is not found."));

        user.getRoles().add(userRole);

        return userRepository.save(user);
    }

}
