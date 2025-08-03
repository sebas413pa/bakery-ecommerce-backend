package org.wms.controller.purchases;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.wms.dto.purchases.DateRangeDto;
import org.wms.dto.purchases.PurchaseBillDto;
import org.wms.dto.purchases.PurchaseDto;
import org.wms.dto.purchases.PurchaseRequestDto;
import org.wms.model.purchases.Purchase;
import org.wms.service.purchases.PurchaseService;
import org.wms.util.ApiResponse;
import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/purchases")
public class PurchaseController {
    @Autowired
    private PurchaseService purchaseService;
    @GetMapping("/list")
    public ResponseEntity<?> listAll() {
        List<PurchaseBillDto> list = purchaseService.listAll();
        return ResponseEntity.ok(new ApiResponse<>("Purchases found",list));
    }
    @GetMapping("/listById/{idPurchase}")
    public ResponseEntity<?> listById(@PathVariable Integer idPurchase){
        Optional<PurchaseDto> purchase = purchaseService.listById(idPurchase);

        if(purchase.isPresent()){
            return ResponseEntity.ok(new ApiResponse<>("Purchase found", purchase.get()));
        }
        else {
            return ResponseEntity.status(404).body(new ApiResponse<>("Purchase not foud"));
        }
    }
    @PostMapping("/create")
    public ResponseEntity<?> create(@RequestBody PurchaseRequestDto dto) {
        try {
            PurchaseBillDto responseDto = purchaseService.create(dto);
            return ResponseEntity.ok(new ApiResponse<>("Purchase created successfully", responseDto));
        } catch (RuntimeException e) {
            if (e.getMessage().equals("Provider not found")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Provider not found")
                );
            }
            if (e.getMessage().equals("Product not found")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Product not found")
                );
            }
            if (e.getMessage().equals("User not found")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("User not found")
                );
            }
            if (e.getMessage().equals("The total and the details don't match")) {
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("The total and the details don't match")
                );
            }

            return ResponseEntity.badRequest().body(
                    new ApiResponse<>("Failed to create purchase")
            );
        }
    }
    @PostMapping("/reportByDates")
    public ResponseEntity<?> reportByDateRange(@RequestBody DateRangeDto range){
        List<PurchaseBillDto> report = purchaseService.getReportByDateRange(
                range.getStartDate(), range.getEndDate());
        return ResponseEntity.ok(new ApiResponse<>("Report generated", report));
    }

    @PutMapping("/deactivate/{idPurchase}")
    public ResponseEntity<?> deactivate(@PathVariable Integer idPurchase){
        try{
            purchaseService.deactivate((idPurchase));
            return ResponseEntity.ok(new ApiResponse<>("Purchase deactivated successfully"));
        } catch(RuntimeException e){
            if(e.getMessage().equals("Purchase not found")){
                return ResponseEntity.status(404).body(
                        new ApiResponse<>("Purchase not found")
                );
            }
            return ResponseEntity.badRequest().body(
              new ApiResponse<>("Failed to deactivate purchase")
            );
        }
    }


}
