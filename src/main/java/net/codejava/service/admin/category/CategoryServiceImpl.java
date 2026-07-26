package net.codejava.service.admin.category;

import net.codejava.dto.CategoryDto;
import net.codejava.entity.Category;
import net.codejava.repository.CategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;

    @Override
    public CategoryDto createCategory(CategoryDto categoryDto) {
        Category category = new Category();
        category.setName(categoryDto.getName());
        category.setDescription(categoryDto.getDescription());

        Category saved = categoryRepository.save(category);

        // return DTO (best practice)
        CategoryDto response = new CategoryDto();
        response.setId(saved.getId());
        response.setName(saved.getName());
        response.setDescription(saved.getDescription());

        return response;
    }
    public List<Category> getAllCategory(){
        return categoryRepository.findAll();
    }
}