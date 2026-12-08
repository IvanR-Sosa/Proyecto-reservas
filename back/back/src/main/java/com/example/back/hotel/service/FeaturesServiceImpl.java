package com.example.back.hotel.service;

import com.example.back.hotel.entities.Features;
import com.example.back.hotel.repository.FeatureRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class FeaturesServiceImpl implements IFeaturesService {
     final private FeatureRepository featureRepository;

    public FeaturesServiceImpl(FeatureRepository featureRepository) {
        this.featureRepository = featureRepository;
    }


    @Override
    public List<Features> getAllFeatures() {
        return (List<Features>) featureRepository.findAll();
    }

    @Override
    public Features findByName(String name) {
        return featureRepository.findByIconKey(name);
    }

    @Override
    public Optional<Features> findById(Long id) {
        return featureRepository.findById(id);
    }

    @Override
    public void saveFeatures(String name) {
        if(name!=null && !name.trim().isEmpty()){
            String cleanName = name.trim();
            Features features = featureRepository.findByIconKey(cleanName);
            if(features==null){
                Features newfeatures = new Features();
                newfeatures.setIconKey(cleanName);
                featureRepository.save(newfeatures);
            }
        }
    }

    @Override
    public void deleteFeatures(Long id) {
        featureRepository.deleteById(id);
    }
}
