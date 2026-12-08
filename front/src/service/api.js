import axios from 'axios';


const api = axios.create({
     baseURL: 'http://localhost:8081/api', 
  headers: {
    'Content-Type': 'application/json',
  },
});

api.interceptors.request.use(
    (config) =>{
        try {
      const sessionData = sessionStorage.getItem("session_user");
      const token = sessionData ? JSON.parse(sessionData)?.token : null;

      if (token) {
        config.headers.Authorization = `Bearer ${token}`;
      }
    } catch (error) {
      console.error("No se pudo leer la sesión:", error);
      sessionStorage.removeItem("session_user");
    }
    return config;
    },
    (error) =>{
        return Promise.reject(error)
    }
);
export default api;
