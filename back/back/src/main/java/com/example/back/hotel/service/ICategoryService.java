package com.example.back.hotel.service;

import com.example.back.hotel.controller.CategoryRequest;
import com.example.back.hotel.entities.Category;

import java.util.List;

public interface ICategoryService {

    List<Category> getAllCategories();
    Category getCategoryById(Long id);
    Category getCategoryByTitle(String title);
    Category saveCategory(CategoryRequest category);
    Category updateCategory(Long id, CategoryRequest request);
    void deleteCategory(Long id);
}
