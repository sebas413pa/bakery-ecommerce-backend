package org.wms.service;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.wms.dto.ProviderDto;
import org.wms.dto.PurchaseDetailDto;
import org.wms.dto.PurchaseDto;
import org.wms.model.Product;
import org.wms.model.Provider;
import org.wms.model.Purchase;
import org.wms.model.PurchaseDetail;
import org.wms.repository.ProductRepository;
import org.wms.repository.ProviderRepository;
import org.wms.repository.PurchaseDetailRepository;
import org.wms.repository.PurchaseRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class PurchaseService {
    @Autowired
    private PurchaseRepository purchaseRepository;
    @Autowired
    private ProviderRepository providerRepository;
    @Autowired
    private PurchaseDetailRepository purchaseDetailRepository;
    @Autowired
    private ProductRepository productRepository;
    public List<PurchaseDto> listAll() {
        return purchaseRepository.findAll()
                .stream()
                .filter(Purchase::getStatus)
                .map(PurchaseDto::new)
                .toList();
    }
    public Optional<PurchaseDto> listById(Integer idPurchase){
        return purchaseRepository.findById(idPurchase).map(PurchaseDto::new);
    }
    @Transactional
    public Purchase create(PurchaseDto dto){
        Provider provider = providerRepository.findById(dto.getIdProvider())
                .orElseThrow(()->new RuntimeException("Provider not found"));


        BigDecimal calculatedTotal = dto.getDetails().stream()
                .map(detail -> detail.getUnitPrice().multiply(BigDecimal.valueOf(detail.getAmount())))
                .reduce(BigDecimal.ZERO,BigDecimal::add);

        if (dto.getTotalAmount().compareTo(calculatedTotal) != 0) {
            throw new RuntimeException((""));
        }

        Purchase newPurchase = new Purchase();
        newPurchase.setInvoiceNumber(dto.getInvoiceNumber());
        newPurchase.setPurchaseDate(dto.getPurchaseDate());
        newPurchase.setTotalAmount(dto.getTotalAmount());
        newPurchase.setProvider(provider);
        newPurchase.setStatus(true);
        newPurchase.setCreatedAt(LocalDateTime.now());
        newPurchase.setUpdatedAt(LocalDateTime.now());



        Purchase savedPurchase = purchaseRepository.save(newPurchase);

        List<PurchaseDetail> details = new ArrayList<>();
        for (PurchaseDetailDto detailDto : dto.getDetails()){
            PurchaseDetail detail = new PurchaseDetail();
            detail.setPurchase(savedPurchase);

            Product product = productRepository.findById(detailDto.getIdProduct())
                            .orElseThrow(()-> new RuntimeException("Product not found"));
            detail.setProduct(product);
            detail.setAmount(detailDto.getAmount());
            detail.setUnitPrice(detailDto.getUnitPrice());
            detail.setCreatedAt(LocalDateTime.now());
            detail.setUpdatedAt(LocalDateTime.now());
            details.add(detail);
        }
        purchaseDetailRepository.saveAll(details);
        savedPurchase.setDetails(details);
        return savedPurchase;
    }

    public void deactivate(Integer idPurchase) {
        Purchase deactivatedPurchase = purchaseRepository.findById(idPurchase)
                .orElseThrow(()-> new RuntimeException("Purchase not found"));
        deactivatedPurchase.setStatus(false);
        deactivatedPurchase.setUpdatedAt(java.time.LocalDateTime.now());

        purchaseRepository.save(deactivatedPurchase);
    }
      

}
