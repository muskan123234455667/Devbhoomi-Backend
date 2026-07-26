package net.codejava.service.admin.category;

import net.codejava.dto.CategoryDto;
import net.codejava.entity.Category;

import java.util.List;

public interface CategoryService {
    CategoryDto createCategory(CategoryDto categoryDto);
    List<Category> getAllCategory();
}