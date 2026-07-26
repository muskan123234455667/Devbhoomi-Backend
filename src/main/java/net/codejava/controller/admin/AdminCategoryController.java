package net.codejava.controller.admin;

import net.codejava.dto.CategoryDto;
import net.codejava.entity.Category;
import net.codejava.service.admin.category.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:4200")
public class AdminCategoryController {

    private final CategoryService categoryService;

    @PostMapping("/category")
    public ResponseEntity<CategoryDto> createCategory(
            @RequestBody CategoryDto categoryDto) {

        CategoryDto createdCategory =
                categoryService.createCategory(categoryDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdCategory);
    }
    @GetMapping("/categories")
    public ResponseEntity<List<Category>> getAllCategory(){
        return ResponseEntity.ok(categoryService.getAllCategory());
    }
}
