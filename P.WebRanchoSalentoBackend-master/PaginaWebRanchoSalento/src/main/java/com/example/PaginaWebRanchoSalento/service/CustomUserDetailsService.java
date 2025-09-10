package com.example.PaginaWebRanchoSalento.service;

import com.example.PaginaWebRanchoSalento.exception.OurException;
import com.example.PaginaWebRanchoSalento.model.User;
import com.example.PaginaWebRanchoSalento.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomUserDetailsService {

    @Autowired
    private UserRepository userRepository;

    // Nuevo método (renombrado) para obtener usuario por email
    public User loadUserByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new OurException("Usuario no encontrado"));
    }
}