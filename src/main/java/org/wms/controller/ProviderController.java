package org.wms.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.wms.dto.ProviderDto;
import org.wms.model.Provider;
import org.wms.service.ProviderService;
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
        return ResponseEntity.ok(new ApiResponse<>(200, "Providers found", list));
    }

    @GetMapping("listById/{idProvider}")
    public ResponseEntity<?> listById(@PathVariable Integer idProvider) {
        Optional<Provider> provider = providerService.listById(idProvider);

        if (provider.isPresent()) {
            return ResponseEntity.ok(new ApiResponse<>(200, "Provider found", provider.get()));
        } else {
            return ResponseEntity.status(404).body(new ApiResponse<>(404, "Providers not found"));
        }
    }

    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody ProviderDto dto) {
        try {
            Provider newProvider = providerService.create(dto);
            return ResponseEntity.ok(new ApiResponse<>(200, "Provider created successfully", newProvider));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>(400, "Failed to create provider")
            );
        }
    }

    @PutMapping("/update/{idProvider}")
    public ResponseEntity<?> update(@PathVariable Integer idProvider, @RequestBody ProviderDto dto) {
        try {
            Provider updatedProvider = providerService.update(idProvider, dto);
            return ResponseEntity.ok(new ApiResponse<>(200, "Provider updated successfully", updatedProvider));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Provider not found")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>(404, "Provider not found")
                );
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>(400, "Failed to update provider")
            );
        }
    }

    @PutMapping("/deactivate/{idProvider}")
    public ResponseEntity<?> deactivate(@PathVariable Integer idProvider) {
        try {
            providerService.deactivate(idProvider);
            return ResponseEntity.ok(new ApiResponse<>(200, "Provider deactivated successfully"));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Provider not found")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>(404, "Provider not found")
                );
            }
            return ResponseEntity.badRequest().body(
                    new ApiResponse<>(400, "Failed to deactivate provider")
            );
        }
    }
}