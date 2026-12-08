package com.example.back.hotel.controller;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Builder
@Data

public class CategoryRequest {
    @NotBlank(message = "Titulo de la categoria es requerido")
    @Size(max = 100, message = "Maximo 100 caracteres para el nombre")
    private String tittle;
    @NotBlank(message = "La descripcion de la categoria es obligatoria")
    @Size(max = 500, message = "Maximo 500 caracteres para su descripcion")
    private String description;
    @NotBlank(message = "Url para imagen de referencia requerida")
    private String imgUrl;
}
