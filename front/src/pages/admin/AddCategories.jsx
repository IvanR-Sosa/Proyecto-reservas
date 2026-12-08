import React, { useState } from "react";
import "./AddProduct.css";
import { createCategory } from "../../service/ApiHotel";

const AddCategories = ({ onAdd }) => {
  const [category, setCategory] = useState({
    tittle: "",
    description: "",
    imgUrl: "",
  });
  const [errors, setErrors] = useState({});
  const [success, setSuccess] = useState("");

  const handleChange = (e) => {
    const { name, value } = e.target;
    setCategory((prevData) => ({
      ...prevData,
      [name]: value,
    }));
    setErrors((previous) => ({ ...previous, [name]: "" }));
    setSuccess("");
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setErrors({});
    setSuccess("");
    try {
     
      await onAdd(category);
      alert("Categoria cargada exitosamente");
      setCategory({
        tittle: "",
        description: "",
        imgUrl: "",
      });
    } catch (error) {
      console.error("Error en la carga de la categoria");
      alert("No se pudo crear la categoria");
    }
    
  };
  return (
    <div className="add-admin">
      <h2>Agregar Categoria</h2>
      <form onSubmit={handleSubmit}>
        <label>
          Titulo{" "}
          <input
            type="text"
            name="tittle"
            value={category.tittle}
            onChange={handleChange}
            placeholder="Ingrese el titulo de la nueva categoria"
          />
        </label>
        {errors.tittle &&(
            <p role="alert">{errors.tittle}</p>
        )}

        <label>
          Descripcion:{" "}
          <textarea
            name="description"
            value={category.description}
            onChange={handleChange}
            placeholder="Ingrese una breve descripcion de la nueva categoria"
            rows="3"
          />
        </label>
        {errors.description &&(
            <p role="alert">{errors.description}</p>
        )}

        <label>
          Imagen de Referencia:{" "}
          <input
            type="text"
            name="imgUrl"
            value={category.imgUrl}
            onChange={handleChange}
            placeholder="Ingrese la URL de la imagenescogida"
          />
        </label>
        {errors.imgUrl &&(
            <p role="alert">{errors.imgUrl}</p>
        )}
        {errors.general &&(
            <p role="alert">{errors.general}</p>
        )}

        <button type="submit" className="btn-add">
          Crear
        </button>
      </form>
    </div>
  );
};

export default AddCategories;
