package org.wms.controller.movements;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.wms.dto.movements.CategoryDto;
import org.wms.model.movements.Category;
import org.wms.service.movements.CategoryService;
import org.wms.util.ApiResponse;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        List<CategoryDto> list = categoryService.listAll();
        return ResponseEntity.ok(new ApiResponse<>("Categories found", list));
    }

    @GetMapping("/listById/{idCategory}")
    public ResponseEntity<?> listById(@PathVariable Integer idCategory) {
        Optional<CategoryDto> category = categoryService.listById(idCategory);

        if (category.isPresent()) {
            return ResponseEntity.ok(new ApiResponse<>("Category found", category.get()));
        } else {
            return ResponseEntity.status(404).body(new ApiResponse<>("Category not found"));
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody CategoryDto dto) {
        try {
            Category newCategory = categoryService.create(dto);
            CategoryDto responseDto = new CategoryDto(newCategory);
            return ResponseEntity.ok(new ApiResponse<>("Category created successfully", responseDto));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to create category")
            );
        }
    }

    @PutMapping("/update/{idCategory}")
    public ResponseEntity<?> update(@PathVariable Integer idCategory, @RequestBody CategoryDto dto) {
        try {
            Category updated = categoryService.update(idCategory, dto);
            CategoryDto responseDto = new CategoryDto(updated);
            return ResponseEntity.ok(new ApiResponse<>("Category updated successfully", responseDto));
        } catch (RuntimeException e) {
            if ("Category not found".equals(e.getMessage())) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Category not found")
                );
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to update category")
            );
        }
    }

    @PutMapping("/deactivate/{idCategory}")
    public ResponseEntity<?> deactivate(@PathVariable Integer idCategory) {
        try {
            categoryService.deactivate(idCategory);
            return ResponseEntity.ok(new ApiResponse<>("Category deactivated successfully"));
        } catch (RuntimeException e) {
            if ("Category not found".equals(e.getMessage())) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Category not found")
                );
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to deactivate category")
            );
        }
    }
}
