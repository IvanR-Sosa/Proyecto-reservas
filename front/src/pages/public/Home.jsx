import React, { useContext, useEffect, useMemo, useState } from "react";
import "./Home.css";
import Hotels from "../hotel/Hotels";
import { getAll, getAllCategories, getTopHotels } from "../../service/ApiHotel";
import Pagination from "../../Components/Pagination";
import { getAllIcons, getIconByKey } from "../../utils/IconList";
import { AuthContext } from "../../auth/AuthContext";
import { Link, useNavigate } from "react-router-dom";

const shuffleArray = (array) => {
  const shuffled = [...array];
  for (let i = shuffled.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [shuffled[i], shuffled[j]] = [shuffled[j], shuffled[i]];
  }
  return shuffled;
};

const Home = () => {
  const [listHotels, setListHotels] = useState([]);
  const [topHotels, setTopHotels] = useState([]);
  const [categories, setCategories] = useState([]); // trayendo las categorias para el filtro
  const [loadingHome, setLoadingHome] = useState(false);

  const [selectedFilter, setSelectedFilter] = useState("name");
  const [filterId, setfilterId] = useState("");
  const [filterName, setfilterName] = useState("");
  const [filterRoute, setfilterRoute] = useState("");
  const [filterTag, setFilterTag] = useState([]);

  const [currentPage, setCurrentPage] = useState(1);
  const [filterCategories, setFilterCategories] = useState([]);
  //--------LLamada al contexto global para modificar y usarlo al llamar al admin si corresponde
  const { user } = useContext(AuthContext);
  const navigate = useNavigate();
  //--------------------------------------------------------------------------------------------

  //--------------------- useEffect para Filtro de categorias ----------------------
  useEffect(() => {
    const loadCategories = async () => {
      try {
        const data = await getAllCategories();
        setCategories(data);
      } catch (error) {
        console.error("Error al cargar las categorias--> ", error);
      }
    };
    loadCategories();
  }, []);

  const fetchHotels = async () => {
    setLoadingHome(true);
    try {
      const allData = await getAll();
      const dataTop = await getTopHotels();
      setTopHotels(dataTop);
      // Verificamos que filtro se activo y en base a eso filtramos desde allData
      if (selectedFilter === "id" && filterId.trim() !== "") {
        // Forzamos que ambos lados sean strings o números para evitar fallos de tipo
        const filtered = allData.filter(
          (h) => String(h.id) === String(filterId),
        );
        setListHotels(filtered);
      } else if (selectedFilter === "name" && filterName.trim() !== "") {
        const filtered = allData.filter((h) =>
          String(h.name).toLowerCase().includes(filterName.toLowerCase()),
        );
        setListHotels(filtered);
      } else if (selectedFilter === "route" && filterRoute.trim() !== "") {
        const filtered = allData.filter((h) =>
          String(h.route).toLowerCase().includes(filterRoute.toLowerCase()),
        );
        setListHotels(filtered);
      } else if (selectedFilter === "tags" && filterTag.length > 0) {
        const filtered = allData.filter((hotel) => {
          const hotelTags = hotel.features || [];
          //el every me va asegurar que traiga solo los que tengan todos los tags elegidos
          return filterTag.every((tag) => hotelTags.includes(tag));
        });
        setListHotels(filtered);
      } else if (selectedFilter === "category" && filterCategories.length > 0) {
        const selectedIds = filterCategories.map(String);
        const filtered = allData.filter((h) =>
          selectedIds.includes(String(h.category?.id)),
        );
        setListHotels(filtered);
      } else {
        // Si no hay filtro, mostramos todos
        setListHotels(shuffleArray(allData));
      }
      setCurrentPage(1);
    } catch (error) {
    } finally {
      setLoadingHome(false);
    }
  };

  //creacion metodos para filtrar
  const handleSearch = async (e) => {
    e.preventDefault(); // Detiene la recarga de la pantalla
    await fetchHotels(); // Ejecuta el filtrado
  };
  //--------------------SELECION DE CATEGORIAS--------------
  const toggleCategory = (categoryId) => {
    const id = String(categoryId);
    setFilterCategories((prev) =>
      prev.includes(id)
        ? prev.filter((selectedId) => selectedId !== id)
        : [...prev, id],
    );
    setCurrentPage(1);
  };
  //-----------------LIMPIAR LAS CATEGORIAS Y MOSTRAR TODOS LOS HOTELES
  const clearCategoryFilter = async () => {
    setFilterCategories([]);
    setCurrentPage(1);
    try {
      setLoadingHome(true);
      const allData = await getAll();
      setListHotels(shuffleArray(allData));
    } catch (error) {
      console.error("Error al cargar los hoteles::> ", error);
    } finally {
      setLoadingHome(false);
    }
  };

  //Creacion de las constantes para paginacion
  const itemsPerPage = 5; //puede variar a gusto
  const finalIndex = currentPage * itemsPerPage;
  const firstIndex = finalIndex - itemsPerPage;
  //Lista rebanada
  let paginatedHotels = useMemo(() => {
    return listHotels.slice(firstIndex, finalIndex);
  }, [listHotels, firstIndex, finalIndex]);
  //---------------------------------------------------

  //Creacion de lo necesario para el filtro por caracteristica o "tags"
  const toggleTag = (tagKey) => {
    setFilterTag((prevTags) => {
      if (prevTags.includes(tagKey)) {
        return prevTags.filter((tag) => tag !== tagKey);
      } else {
        return [...prevTags, tagKey];
      }
    });
  };
  useEffect(() => {
    fetchHotels();
  }, []);

  return (
    <div className="home">
      {user && user.rol === "ADMIN" && (
        <div className="admin-panel">
          <Link
            className="btn-admin"
            to="/admin"
            onClick={() => navigate("/admin")}
          >
            Panel administrativo
          </Link>
        </div>
      )}
      <section className="search-home">
        <form onSubmit={handleSearch}>
          <label htmlFor="search-type">Buscar por:</label>
          <div className="areas-search">
            <select
              id="search-type"
              value={selectedFilter}
              onChange={(event) => {
                setSelectedFilter(event.target.value);
                setCurrentPage(1);
              }}
            >
              <option value="name">Nombre</option>
              <option value="id">ID</option>
              <option value="route">Ruta</option>
              <option value="tags">Servicios</option>
              
            </select>

            {selectedFilter === "id" && (
              <input
                type="text"
                placeholder="ID"
                value={filterId}
                onChange={(event) => setfilterId(event.target.value)}
              />
            )}

            {selectedFilter === "name" && (
              <input
                type="text"
                placeholder="Nombre"
                value={filterName}
                onChange={(event) => setfilterName(event.target.value)}
              />
            )}

            {selectedFilter === "route" && (
              <input
                type="text"
                placeholder="Ruta"
                value={filterRoute}
                onChange={(event) => setfilterRoute(event.target.value)}
              />
            )}
          </div>
          {selectedFilter === "tags" && (
            <div className="tags-filter-container">
              <p className="tags-title">Selecciona los servicios</p>

              <div className="tags-grid">
                {getAllIcons().map((item) => {
                  const IconComponent = getIconByKey(item.iconKey);
                  const isSelected = filterTag.includes(item.iconKey);

                  return (
                    <label
                      className={`tag-item ${isSelected ? "active" : ""}`}
                      key={item.iconKey}
                    >
                      <input
                        type="checkbox"
                        checked={isSelected}
                        onChange={() => toggleTag(item.iconKey)}
                      />
                      <span className="tag-content">
                        {IconComponent && <IconComponent />}
                        {item.iconKey}
                      </span>
                    </label>
                  );
                })}
              </div>
            </div>
          )}
          
          <button type="submit">Buscar</button>
        </form>
      </section>
      <section className="tags-grid category-container">
        <h2>Categorías</h2>

        {categories.length === 0 ? (
          <p>No hay categorías disponibles.</p>
        ) : (
          <div className="categories-home-grid">
            {categories.map((category) => {
              const id = String(category.id);
              const isSelected = filterCategories.includes(id);

              return (
                <label
                  className={`tag-item ${isSelected ? "active" : ""}`}
                  key={category.id}
                >
                  <input
                    type="checkbox"
                    checked={isSelected}
                    onChange={() => {
                      setSelectedFilter("category");
                      toggleCategory(category.id);
                    }}
                  />

                  <span className="tag-content">{category.tittle}</span>
                </label>
              );
            })}
          </div>
        )}

        <div className="category-actions">
          <button
            className="btn-admin"
            type="button"
            onClick={fetchHotels}
            disabled={filterCategories.length === 0}
          >
            Aplicar categorías
          </button>

          <button
            className="btn-admin"
            type="button"
            onClick={clearCategoryFilter}
            disabled={filterCategories.length === 0}
          >
            Limpiar categorías
          </button>
        </div>
      </section>
      <section className="products-home">
        <h2>Hoteles disponibles</h2>

        <p>
          Mostrando {listHotels.length} Hoteles disponibles
        </p>

        {loadingHome ? (
          <p>Cargando hoteles...</p>
        ) : listHotels.length === 0 ? (
          <p>No se encontraron hoteles con los filtros seleccionados.</p>
        ) : (
          <Hotels dataList={paginatedHotels} />
        )}

        <Pagination
          currentPage={currentPage}
          setCurrentPage={setCurrentPage}
          itemsPerPage={itemsPerPage}
          totalItems={listHotels.length}
        />
      </section>
      <section className="top-products-home">
        <h2>El top de nuestros hoteles</h2>

        {loadingHome ? (
          <p>Cargando hoteles...</p>
        ) : (
          <Hotels dataList={topHotels} />
        )}
      </section>
    </div>
  );
};
export default Home;
