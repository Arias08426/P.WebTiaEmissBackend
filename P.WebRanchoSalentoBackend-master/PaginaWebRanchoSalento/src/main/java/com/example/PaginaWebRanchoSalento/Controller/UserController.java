package com.example.PaginaWebRanchoSalento.Controller;

import com.example.PaginaWebRanchoSalento.dto.Response;
import com.example.PaginaWebRanchoSalento.service.interfac.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private IUserService userService;

    // Antes requería ADMIN. Ahora abierto.
    @GetMapping("/all")
    public ResponseEntity<Response> getAllUsers() {
        Response response = userService.getAllUsers();
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/get-by-id/{userId}")
    public ResponseEntity<Response> getUserById(@PathVariable("userId") String userId) {
        Response response = userService.getUserById(userId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    // Antes requería ADMIN. Ahora abierto.
    @DeleteMapping("/delete/{userId}")
    public ResponseEntity<Response> deleteUser(@PathVariable("userId") String userId) {
        Response response = userService.deleteUser(userId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    // Sustitución de get-logged-in-profile-info:
    // Ahora el cliente debe mandar el email: /users/get-logged-in-profile-info?email=correo@algo.com
    @GetMapping("/get-logged-in-profile-info")
    public ResponseEntity<Response> getLoggedInUserProfile(@RequestParam(name = "email", required = false) String email) {
        Response response = new Response();
        if (email == null || email.isBlank()) {
            response.setStatusCode(400);
            response.setMessage("Missing 'email' query parameter");
            return ResponseEntity.status(response.getStatusCode()).body(response);
        }
        response = userService.getMyInfo(email);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }

    @GetMapping("/get-user-bookings/{userId}")
    public ResponseEntity<Response> getUserBookingHistory(@PathVariable("userId") String userId) {
        Response response = userService.getUserBookingHistory(userId);
        return ResponseEntity.status(response.getStatusCode()).body(response);
    }
}