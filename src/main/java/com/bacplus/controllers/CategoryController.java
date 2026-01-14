package com.bacplus.controllers;
import java.util.List;
import com.bacplus.models.Category;

public class CategoryController {
    private CategoryDAO categoryDAO;
    
    public CategoryController() {
        this.categoryDAO = new CategoryDAO();
    }

    public void addCategory(String categoryName) {
        Category existingCategory = categoryDAO.getCategoryByName(categoryName);
        if (existingCategory == null) {
            Category newCategory = new Category(categoryName);
            categoryDAO.saveCategory(newCategory);
        } else {
            System.out.println("Category already exists: " + categoryName);
        }
    }

    public void deleteCategory(Long categoryId) {
        categoryDAO.deleteCategory(categoryId);
    }

    public void renameCategory(Long categoryId, String newName) {
        Category category = categoryDAO.getCategoryById(categoryId);
        if (category != null) {
            category.setName(newName);
            categoryDAO.updateCategory(category);
        }
    }

    public List<Category> getAllCategories() {
        return categoryDAO.getAllCategories();
    }

    public Category getCategoryById(Long id) {
        return categoryDAO.getCategoryById(id);
    }

    public Category getCategoryByName(String name) {
        return categoryDAO.getCategoryByName(name);
    }
}