package org.wms.controller.movements;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.wms.dto.movements.ProductDto;
import org.wms.model.movements.Product;
import org.wms.service.movements.ProductService;
import org.wms.util.ApiResponse;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    @Autowired
    private ProductService productService;
    @GetMapping("/list")
    public ResponseEntity<?> listAll(){
        List<ProductDto> list = productService.listAll();
        return ResponseEntity.ok(new ApiResponse<>("Products found", list));
    }
    @GetMapping("/catalog")
    public ResponseEntity<?> catalog(){
        List<ProductDto> list = productService.catalog();
        return ResponseEntity.ok(new ApiResponse<>("Products found", list));
    }
    @GetMapping("/listById/{idProduct}")
    public ResponseEntity<?> listById(@PathVariable Integer idProduct){
        Optional<ProductDto> product = productService.listById(idProduct);

        if(product.isPresent()){
            return ResponseEntity.ok(new ApiResponse<>("Product found",product));
        }
        else{
            return ResponseEntity.status(404).body(new ApiResponse<>("Product not found"));
        }
    }
    @PostMapping("/create")
    public ResponseEntity<?> createWithImage(
            @RequestPart("product") ProductDto dto,
            @RequestPart("image") MultipartFile imageFile
    ) {
        try {
            Product product = productService.create(dto, imageFile);
            return ResponseEntity.ok(new ApiResponse<>("Product created successfully", new ProductDto(product)));
        } catch (Exception e) {
            if(e.getMessage().equals("Category not found")){
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Category not found")
                );
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to create product"));
        }
    }
    @PutMapping("/update/{idProduct}")
    public ResponseEntity<?> updateWithImage(
            @PathVariable Integer idProduct,
            @RequestPart("product") ProductDto dto,
            @RequestPart(value = "image", required = false) MultipartFile imageFile
    ) {
        try {
            Product updatedProduct = productService.update(idProduct, dto, imageFile);
            ProductDto responseDto = new ProductDto(updatedProduct);
            return ResponseEntity.ok(new ApiResponse<>("Product updated successfully", responseDto));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Product not found")) {
                return ResponseEntity.status(404).body(new ApiResponse<>("Product not found"));
            }
            if (e.getMessage().equals("Category not found")) {
                return ResponseEntity.status(404).body(new ApiResponse<>("Category not found"));
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to update Product"));
        }
    }
    @PatchMapping("/deactivate/{idProduct}")
    public ResponseEntity<?> deactivate(@PathVariable Integer idProduct) {
        try {
            productService.deactivate(idProduct);
            return ResponseEntity.ok(new ApiResponse<>("Product deactivated successfully"));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Product not found")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Product not found")
                );
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to deactivate product")
            );
        }
    }
    @PatchMapping("/activate/{idProduct}")
    public ResponseEntity<?> activate(@PathVariable Integer idProduct) {
        try {
            productService.activate(idProduct);
            return ResponseEntity.ok(new ApiResponse<>("Product activated successfully"));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Product not found")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Product not found")
                );
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to activate product")
            );
        }
    }
}
