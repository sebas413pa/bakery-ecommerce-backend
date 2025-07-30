package org.wms.controller.purchases;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.wms.dto.purchases.ProviderDto;
import org.wms.model.purchases.Provider;
import org.wms.service.purchases.ProviderService;
import org.wms.util.ApiResponse;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/providers")
public class ProviderController {

    @Autowired
    private ProviderService providerService;

    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        List<ProviderDto> list = providerService.listAll();
        return ResponseEntity.ok(new ApiResponse<>("Providers found", list));
    }

    @GetMapping("listById/{idProvider}")
    public ResponseEntity<?> listById(@PathVariable Integer idProvider) {
        Optional<ProviderDto> provider = providerService.listById(idProvider);

        if (provider.isPresent()) {
            return ResponseEntity.ok(new ApiResponse<>("Provider found", provider.get()));
        } else {
            return ResponseEntity.status(404).body(new ApiResponse<>("Provider not found"));
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody ProviderDto dto) {
        try {
            Provider newProvider = providerService.create(dto);
            ProviderDto responseDto = new ProviderDto(newProvider);
            return ResponseEntity.ok(new ApiResponse<>("Provider created successfully", responseDto));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to create provider")
            );
        }
    }

    @PutMapping("/update/{idProvider}")
    public ResponseEntity<?> update(@PathVariable Integer idProvider, @RequestBody ProviderDto dto) {
        try {
            Provider updatedProvider = providerService.update(idProvider, dto);
            ProviderDto responseDto = new ProviderDto(updatedProvider);
            return ResponseEntity.ok(new ApiResponse<>("Provider updated successfully", responseDto));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Provider not found")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Provider not found")
                );
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to update provider")
            );
        }
    }

    @PutMapping("/deactivate/{idProvider}")
    public ResponseEntity<?> deactivate(@PathVariable Integer idProvider) {
        try {
            providerService.deactivate(idProvider);
            return ResponseEntity.ok(new ApiResponse<>("Provider deactivated successfully"));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Provider not found")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Provider not found")
                );
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to deactivate provider")
            );
        }
    }
}