package org.wms.service.purchases;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cglib.core.Local;
import org.springframework.stereotype.Service;
import org.wms.dto.purchases.PurchaseBillDto;
import org.wms.dto.purchases.PurchaseDetailDto;
import org.wms.dto.purchases.PurchaseDto;
import org.wms.dto.purchases.PurchaseRequestDto;
import org.wms.model.movements.Product;
import org.wms.model.purchases.Provider;
import org.wms.model.purchases.Purchase;
import org.wms.model.purchases.PurchaseBill;
import org.wms.model.purchases.PurchaseDetail;
import org.wms.repository.movements.ProductRepository;
import org.wms.repository.purchases.ProviderRepository;
import org.wms.repository.purchases.PurchaseBillRepository;
import org.wms.repository.purchases.PurchaseDetailRepository;
import org.wms.repository.purchases.PurchaseRepository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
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
    @Autowired
    private PurchaseBillRepository purchaseBillRepository;

    public List<PurchaseBillDto> listAll() {
        return purchaseBillRepository.findAll()
                .stream()
                .filter(PurchaseBill::getStatus)
                .map(PurchaseBillDto::new)
                .toList();
    }
    public Optional<PurchaseDto> listById(Integer idPurchase){
        return purchaseRepository.findById(idPurchase).map(PurchaseDto::new);
    }

    public List<PurchaseBillDto> getReportByDateRange(LocalDateTime startDate, LocalDateTime endDate){
        List<PurchaseBill> bills = purchaseBillRepository.findByIssueDateBetween(startDate, endDate);
        return bills.stream()
                .sorted(Comparator.comparing(PurchaseBill::getIssueDate))
                .map(PurchaseBillDto::new)
                .toList();
    }

    @Transactional
    public PurchaseBillDto create(PurchaseRequestDto dto){
        Provider provider = providerRepository.findById(dto.getIdProvider())
                .orElseThrow(()->new RuntimeException("Provider not found"));


        BigDecimal calculatedTotal = dto.getDetails().stream()
                .map(detail -> detail.getUnitPrice().multiply(BigDecimal.valueOf(detail.getAmount())))
                .reduce(BigDecimal.ZERO,BigDecimal::add);

        if (dto.getTotalAmount().compareTo(calculatedTotal) != 0) {
            throw new RuntimeException((""));
        }

        Purchase newPurchase = new Purchase();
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

        PurchaseBill bill = new PurchaseBill();
        bill.setSeries(dto.getSeries());
        bill.setBillNumber(dto.getBillNumber());
        bill.setIssueDate(dto.getIssueDate());
        bill.setBillTotal(dto.getTotalAmount());
        bill.setStatus(true);
        bill.setCreatedAt(LocalDateTime.now());
        bill.setUpdatedAt(LocalDateTime.now());
        bill.setPurchase(savedPurchase);
        PurchaseBill savedBill = purchaseBillRepository.save(bill);


        return new PurchaseBillDto(savedBill);
    }

    public void deactivate(Integer idPurchase) {
        Purchase deactivatedPurchase = purchaseRepository.findById(idPurchase)
                .orElseThrow(()-> new RuntimeException("Purchase not found"));
        deactivatedPurchase.setStatus(false);
        deactivatedPurchase.setUpdatedAt(java.time.LocalDateTime.now());

        purchaseRepository.save(deactivatedPurchase);
    }
      

}
