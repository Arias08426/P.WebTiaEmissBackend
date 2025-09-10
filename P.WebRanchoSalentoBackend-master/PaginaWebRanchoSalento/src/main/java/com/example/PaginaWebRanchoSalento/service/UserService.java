package com.example.PaginaWebRanchoSalento.service;

import com.example.PaginaWebRanchoSalento.dto.LoginRequest;
import com.example.PaginaWebRanchoSalento.dto.Response;
import com.example.PaginaWebRanchoSalento.dto.UserDTO;
import com.example.PaginaWebRanchoSalento.exception.OurException;
import com.example.PaginaWebRanchoSalento.model.User;
import com.example.PaginaWebRanchoSalento.repository.UserRepository;
import com.example.PaginaWebRanchoSalento.service.interfac.IUserService;
import com.example.PaginaWebRanchoSalento.util.Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Versión simplificada SIN Spring Security ni JWT.
 * - Las contraseñas se guardan tal cual llegan (INSEGURO en producción).
 * - No se genera token.
 * - No se valida autenticación más allá de comparar email/contraseña en login.
 */
@Service
public class UserService implements IUserService {

    @Autowired
    private UserRepository userRepository;

    @Override
    public Response register(User user) {
        Response response = new Response();
        try {
            if (user.getRole() == null || user.getRole().isBlank()) {
                user.setRole("USER");
            }
            if (userRepository.existsByEmail(user.getEmail())) {
                throw new OurException("El email " + user.getEmail() + " ya existe");
            }

            // ADVERTENCIA: Guardar password plano es inseguro (solo para pruebas).
            // Si deseas un hash simple sin Spring Security, podrías usar:
            // user.setPassword(Integer.toHexString(user.getPassword().hashCode()));
            User savedUser = userRepository.save(user);

            UserDTO userDTO = Utils.mapUserEntityToUserDTO(savedUser);
            response.setStatusCode(200);
            response.setUser(userDTO);
            response.setMessage("Registro exitoso");
        } catch (OurException e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error durante el registro: " + e.getMessage());
        }
        return response;
    }

    @Override
    public Response login(LoginRequest loginRequest) {
        Response response = new Response();
        try {
            User user = userRepository.findByEmail(loginRequest.getEmail())
                    .orElseThrow(() -> new OurException("Usuario no encontrado"));

            // Comparación directa (INSEGURO - solo pruebas)
            if (!user.getPassword().equals(loginRequest.getPassword())) {
                throw new OurException("Credenciales inválidas");
            }

            response.setStatusCode(200);
            response.setRole(user.getRole());
            response.setMessage("Login exitoso");
            // Ya no hay token ni expirationTime
            // response.setToken(null);
            // response.setExpirationTime(null);
        } catch (OurException e) {
            response.setStatusCode(400);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error durante el login: " + e.getMessage());
        }
        return response;
    }

    @Override
    public Response getAllUsers() {
        Response response = new Response();
        try {
            List<User> userList = userRepository.findAll();
            List<UserDTO> dtoList = Utils.mapUserListEntityToUserListDTO(userList);
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setUserList(dtoList);
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error obteniendo usuarios: " + e.getMessage());
        }
        return response;
    }

    @Override
    public Response getUserBookingHistory(String userId) {
        Response response = new Response();
        try {
            User user = userRepository.findById(Long.valueOf(userId))
                    .orElseThrow(() -> new OurException("Usuario no encontrado"));
            UserDTO dto = Utils.mapUserEntityToUserDTOPlusUserBookingsAndRoom(user);
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setUser(dto);
        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error obteniendo historial: " + e.getMessage());
        }
        return response;
    }

    @Override
    public Response deleteUser(String userId) {
        Response response = new Response();
        try {
            userRepository.findById(Long.valueOf(userId))
                    .orElseThrow(() -> new OurException("Usuario no encontrado"));
            userRepository.deleteById(Long.valueOf(userId));
            response.setStatusCode(200);
            response.setMessage("successful");
        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error eliminando usuario: " + e.getMessage());
        }
        return response;
    }

    @Override
    public Response getUserById(String userId) {
        Response response = new Response();
        try {
            User user = userRepository.findById(Long.valueOf(userId))
                    .orElseThrow(() -> new OurException("Usuario no encontrado"));
            UserDTO dto = Utils.mapUserEntityToUserDTO(user);
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setUser(dto);
        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error obteniendo usuario: " + e.getMessage());
        }
        return response;
    }

    @Override
    public Response getMyInfo(String email) {
        Response response = new Response();
        try {
            User user = userRepository.findByEmail(email)
                    .orElseThrow(() -> new OurException("Usuario no encontrado"));
            UserDTO dto = Utils.mapUserEntityToUserDTO(user);
            response.setStatusCode(200);
            response.setMessage("successful");
            response.setUser(dto);
        } catch (OurException e) {
            response.setStatusCode(404);
            response.setMessage(e.getMessage());
        } catch (Exception e) {
            response.setStatusCode(500);
            response.setMessage("Error obteniendo info: " + e.getMessage());
        }
        return response;
    }
}