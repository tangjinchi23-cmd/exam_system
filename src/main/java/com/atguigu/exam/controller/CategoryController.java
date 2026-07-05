package com.atguigu.exam.controller;

import com.atguigu.exam.common.Result;
import com.atguigu.exam.entity.Category;
import com.atguigu.exam.service.CategoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * Category controller - handles HTTP requests related to question category management
 * Includes CRUD of categories, tree structure display, and other features
 */
@Slf4j
@RestController  // REST controller, returns JSON data
@RequestMapping("/api/categories")  // Category API path prefix
@Tag(name = "Category Management", description = "Question-category-related operations, including CRUD of categories, tree structure management, and more")  // Swagger API group
@CrossOrigin
public class CategoryController {

    @Autowired
    private CategoryService categoryService;
    /**
     * Get the category list (including question counts)
     * @return the category list data
     */
    @GetMapping  // Handle GET requests
    @Operation(summary = "Get the category list", description = "Get the list of all question categories, including the question count under each category")  // API description
    public Result<List<Category>> getCategories() {
        List<Category> categories = categoryService.findCategoryList();
        log.info("get category list successfully, size: {}", categories.size());
        return Result.success(categories);

    }

    /**
     * Get the category tree structure
     * @return the category tree data
     */
    @GetMapping("/tree")  // Handle GET requests
    @Operation(summary = "Get the category tree structure", description = "Get the hierarchical tree structure of question categories, used for the front-end tree component")  // API description
    public Result<List<Category>> getCategoryTree() {
        List<Category> categoryTree = categoryService.findCategoryTree();
        log.info("get category tree successfully, size: {}", categoryTree.size());
        return Result.success(categoryTree);

    }

    /**
     * Add a category
     * @param category the category object
     * @return the operation result
     */
    @PostMapping  // Handle POST requests
    @Operation(summary = "Add a new category", description = "Create a new question category, supporting a parent category to build a hierarchical structure")  // API description
    public Result<Void> addCategory(@RequestBody Category category) {
        categoryService.saveCategory(category);
        log.info("add category successfully, name: {}", category.getName());
        return Result.success(null);
    }

    /**
     * Update a category
     * @param category the category object
     * @return the operation result
     */
    @PutMapping  // Handle PUT requests
    @Operation(summary = "Update category information", description = "Modify the name, description, sort order, and other information of a category")  // API description
    public Result<Void> updateCategory(@RequestBody Category category) {
        categoryService.updateCategory(category);
        log.info("update category successfully, id: {}", category.getId());
        return Result.success(null);
    }

    /**
     * Delete a category
     * @param id the category ID
     * @return the operation result
     */
    @DeleteMapping("/{id}")  // Handle DELETE requests
    @Operation(summary = "Delete a category", description = "Delete the specified question category. Note: before deleting, ensure there are no questions under the category")  // API description
    public Result<Void> deleteCategory(
            @Parameter(description = "Category ID") @PathVariable Long id) {
        categoryService.removeCategory(id);
        log.info("delete category successfully, id: {}", id);
        return Result.success(null);
    }
}
