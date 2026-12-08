
package com.library.digital.controller;

import com.library.digital.dto.CategoryRequest;
import com.library.digital.entity.Category;
import com.library.digital.service.CategoryService;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/categories")
public class CategoryController {

    private final CategoryService categoryService;

    public CategoryController(CategoryService categoryService) {
        this.categoryService = categoryService;
    }

    @GetMapping
    public String listCategories(Model model) {
        model.addAttribute("categories",
                categoryService.getAllActiveCategories());

        return "admin/categories/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {
        model.addAttribute("categoryRequest", new CategoryRequest());

        return "admin/categories/form";
    }

    @PostMapping
    public String createCategory(
            @Valid @ModelAttribute("categoryRequest") CategoryRequest request,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            return "admin/categories/form";
        }

        try {
            Category category = new Category();
            category.setName(request.getName());
            category.setDescription(request.getDescription());

            categoryService.createCategory(category);

            redirectAttributes.addFlashAttribute(
                    "success", "Category created successfully.");

            return "redirect:/admin/categories";

        } catch (IllegalArgumentException exception) {
            model.addAttribute("error", exception.getMessage());
            return "admin/categories/form";
        }
    }

    @GetMapping("/edit/{id}")
    public String showEditForm(
            @PathVariable Long id,
            Model model) {

        Category category = categoryService.getCategoryById(id);

        CategoryRequest request = new CategoryRequest();
        request.setName(category.getName());
        request.setDescription(category.getDescription());

        model.addAttribute("categoryRequest", request);
        model.addAttribute("categoryId", id);

        return "admin/categories/form";
    }

    @PostMapping("/edit/{id}")
    public String updateCategory(
            @PathVariable Long id,
            @Valid @ModelAttribute("categoryRequest") CategoryRequest request,
            BindingResult result,
            RedirectAttributes redirectAttributes,
            Model model) {

        if (result.hasErrors()) {
            model.addAttribute("categoryId", id);
            return "admin/categories/form";
        }

        try {
            Category updatedCategory = new Category();
            updatedCategory.setName(request.getName());
            updatedCategory.setDescription(request.getDescription());

            categoryService.updateCategory(id, updatedCategory);

            redirectAttributes.addFlashAttribute(
                    "success", "Category updated successfully.");

            return "redirect:/admin/categories";

        } catch (IllegalArgumentException exception) {
            model.addAttribute("categoryId", id);
            model.addAttribute("error", exception.getMessage());
            return "admin/categories/form";
        }
    }

    @PostMapping("/deactivate/{id}")
    public String deactivateCategory(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        categoryService.deactivateCategory(id);

        redirectAttributes.addFlashAttribute(
                "success", "Category deactivated successfully.");

        return "redirect:/admin/categories";
    }
}
