package com.example.back.hotel.service;

import com.example.back.hotel.controller.HotelDTO;
import com.example.back.hotel.entities.Category;
import com.example.back.hotel.entities.Features;
import com.example.back.hotel.entities.Hotel;
import com.example.back.hotel.repository.CategoryRepository;
import com.example.back.hotel.repository.FeatureRepository;
import com.example.back.hotel.repository.HotelRepository;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class HotelServiceImpl implements IHotelService {


   final private FeatureRepository featureRepository;
    //Inyeccion de categoria
    private final CategoryRepository categoryRepository;
    private final HotelRepository hotelRepository;

    public HotelServiceImpl(FeatureRepository featureRepository, CategoryRepository categoryRepository, HotelRepository hotelRepository) {
        this.featureRepository = featureRepository;
        this.categoryRepository = categoryRepository;
        this.hotelRepository = hotelRepository;
    }

    @Override
    public List<Hotel> findAll() {
        return (List<Hotel>) hotelRepository.findAll();
    }

    @Override
    public List<HotelDTO> findAllDTO() {
        List<Hotel> hotels = new ArrayList<>();
        hotelRepository.findAll().forEach(hotels::add);
        return hotels
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Hotel> findbyId(Long id) {
        return hotelRepository.findById(id);
    }

    @Override
    public HotelDTO finByIdDTO(Long id) {
        Hotel hotel = hotelRepository.findById(id)
                .orElseThrow(()->new RuntimeException("Hotel No encontrado"));
        return mapToDto(hotel);
    }

    @Override
    @Transactional
    public void save(HotelDTO hotelDTO) {
        String name = hotelDTO.getName()==null ?"":hotelDTO.getName().trim();
        Boolean duplicate;
        if(hotelDTO.getName()==null){
            duplicate=hotelRepository.existsByNameIgnoreCase(name);
        }else{
            duplicate = hotelRepository.existsByNameIgnoreCaseAndIdNot(name,hotelDTO.getId());
        }
        if(duplicate){
            throw new IllegalArgumentException(" Hotel Ya existe" + name );
        }
        /*
        Esta parte sera la base para editar el objeto ya que tuve algunos inconvenientes de duplicdo
        de la ruta de las imagenes al hacer el update
         */
        if (hotelDTO.getId() != null){
            //Buscamos el registro en la bd
            Hotel hotelExist = hotelRepository.findById(hotelDTO.getId())
                    .orElseThrow(()->new RuntimeException("Hotel No encontrado"));

            //Hacemos el mapeo del HotelDTO a entidad
            Hotel hotel = mapToHotel(hotelDTO);
            hotel.setId(hotelDTO.getId());
            //Esta URL servira para los condicionales y evitar los duplicados
            String baseURL = "http://localhost:8081/uploads/";
            //Acontinuacion haremos que no se duplique la ruta en caso de no editar mainIMG
            if(hotelDTO.getMainImg()==null){
                //Caso que react envie null
                hotel.setMainImg(hotelExist.getMainImg());
            } else if (hotelDTO.getMainImg().startsWith(baseURL)) {
                String cleanImg = hotelDTO.getMainImg().replace(baseURL, "");
                hotel.setMainImg(cleanImg);
            }

            //logica para othersImg
            if (hotelDTO.getOthersImg()==null){
                hotel.setOthersImg(hotelExist.getOthersImg());
            }else{
                //Si vienen Urls viejas o mezcladas las limpiamos
                List<String> cleanListImg =new ArrayList<>();
                for (String img : hotelDTO.getOthersImg()){
                    if(img.startsWith(baseURL)){
                        cleanListImg.add(img.replace(baseURL,""));
                    }else{
                        cleanListImg.add(img);
                    }
                }
                hotel.setOthersImg(cleanListImg);
            }
            //llamamos al metodo que me permite settear las features
            hotel.setFeatures(processFeatures(hotelDTO.getFeatures()));
            //Asignamos la categoria en caso de actualizacion
            hotel.setCategory(findCategoryEntity(hotelDTO.getCategoryId()));
            hotelRepository.save(hotel);
        }else{
        Hotel hotel = mapToHotel(hotelDTO);
        //llamamos al metodo que me permite settear las features
        hotel.setFeatures(processFeatures(hotelDTO.getFeatures()));
        //Asignamos categoria para el caso de la creacion
            hotel.setCategory(findCategoryEntity(hotelDTO.getCategoryId()));
        hotelRepository.save(hotel);
        }
    }

    @Override
    public void deleteById(Long id) {
        hotelRepository.deleteById(id);
    }

    @Override
    public List<HotelDTO> topHotels() {
        List<HotelDTO> topList = new ArrayList<>(findAllDTO());
        topList.sort(Comparator.comparing(HotelDTO::getGoodAverage,
                Comparator.nullsLast(Double::compare))
                .reversed());
        return topList.stream()
                .limit(5)
                .collect(Collectors.toList());
    }


    private HotelDTO mapToDto(Hotel hotel){

        String baseUrl ="http://localhost:8081/uploads/";
        String mainImgUrl =(hotel.getMainImg() != null) ? baseUrl + hotel.getMainImg() : null;

        List<String> othersImgUrl = new ArrayList<>();
        if (hotel.getOthersImg() != null) {
            for (String img : hotel.getOthersImg()) {
                othersImgUrl.add(baseUrl + img);
            }
        }
        //Lista para que pueda mostrar las Features
        List<String> featuresNames = new ArrayList<>();
        if (hotel.getFeatures() != null) {
            featuresNames = hotel.getFeatures().stream()
                    .map(Features::getIconKey)
                    .collect(Collectors.toList());
        }
        //Extraccion segura de la categoria
        Long categoryId = null;
        Category categoryDto = null;

        if (hotel.getCategory() != null) {
            categoryId = hotel.getCategory().getId();
            // Solo buscamos en la BD si realmente existe el ID
            categoryDto = categoryRepository.findById(categoryId).orElse(null);
        }
        return HotelDTO.builder()
                .id(hotel.getId())
                .name(hotel.getName())
                .description(hotel.getDescription())
                .goodAverage(hotel.getGoodAverage())
                .price(hotel.getPrice())
                .route(hotel.getRoute())
                .mainImg(mainImgUrl)
                .othersImg(othersImgUrl)
                .features(featuresNames)
                //Agregamos los campos de la categoria
                .categoryId(categoryId)
                .category(categoryDto)
                .build();
    }
    private Hotel mapToHotel (HotelDTO hotelDTO){
        return Hotel.builder()
                .name(hotelDTO.getName())
                .description(hotelDTO.getDescription())
                .goodAverage(hotelDTO.getGoodAverage())
                .price(hotelDTO.getPrice())
                .route(hotelDTO.getRoute())
                .mainImg(hotelDTO.getMainImg())
                .othersImg(hotelDTO.getOthersImg())
                .build();
    }

    //Metodo para manejar las Features
    private List<Features>  processFeatures (List<String> featuresList ){
        List<Features> featuresReturn = new ArrayList<>();
        if (featuresList != null){
            for (String name : featuresList){
                String cleanName = name.trim();
                Features featureDB = featureRepository.findByIconKey(cleanName);

                if (featureDB != null){//caso que si exista
                    featuresReturn.add(featureDB);
                }else{
                    //Si no existe creo el registro en la bd de Features y ese es el que voy a usar
                    Features newfeature = new Features();
                    newfeature.setIconKey(cleanName);
                    //Ahora creamos la feature guardada
                    Features saveFeature = featureRepository.save(newfeature);
                    featuresReturn.add(saveFeature);
                }
            }
        }
        //con esto ya me asegure que el Hotel tenga una lista de Features como en la entidad
        return featuresReturn;
    }

    //metodo helper para buscar limpiamente la categoria
    private Category findCategoryEntity (Long categoryId){
        if (categoryId == null){
            return null;
        }
        //llamada al metodo del CategoryRepository
        return categoryRepository.findById(categoryId)
                .orElseThrow(()->new RuntimeException("Category No encontrado"));
    }
}
