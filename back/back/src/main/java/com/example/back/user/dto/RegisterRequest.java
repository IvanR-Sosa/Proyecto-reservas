package com.example.back.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank(message = "El nombre es obligatorio")
    private String name;
    @NotBlank(message = "El apellido es obligatorio")
    private String lastName;
    @NotBlank(message = "El correo es obligatorio")
    @Email(message = "El fomato de correo es invalido")
    private String email;
    @NotBlank(message = "La contraseña es obligatoria")
    @Size(min=8,message = "la contraseña de tener minimo 8 caracteres")
    private String password;
}
