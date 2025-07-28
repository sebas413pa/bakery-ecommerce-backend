package org.wms.dto;
import org.wms.model.Purchase;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class PurchaseDto {
    private Integer idPurchase;
    private String invoiceNumber;
    private LocalDate  purchaseDate;
    private BigDecimal totalAmount;
    private Integer idProvider;
    private List<PurchaseDetailDto> details;

    public PurchaseDto() {

    }

    public PurchaseDto(Purchase purchase) {
        this.idPurchase = purchase.getIdPurchase();
        this.invoiceNumber = purchase.getInvoiceNumber();
        this.purchaseDate = purchase.getPurchaseDate();
        this.totalAmount = purchase.getTotalAmount();
        this.idProvider = purchase.getProvider().getIdProvider();
        if (purchase.getDetails() != null) {
            this.details = purchase.getDetails().stream()
                    .map(detail -> {
                        PurchaseDetailDto dto = new PurchaseDetailDto();
                        dto.setIdProduct(detail.getProduct().getIdProduct());
                        dto.setAmount(detail.getAmount());
                        dto.setUnitPrice(detail.getUnitPrice());
                        return dto;
                    })
                    .toList();
        }

    }

    public Integer getIdPurchase() {
        return idPurchase;
    }

    public void setIdPurchase(Integer idPurchase) {
        this.idPurchase = idPurchase;
    }

    public String getInvoiceNumber() {
        return invoiceNumber;
    }

    public void setInvoiceNumber(String invoiceNumber) {
        this.invoiceNumber = invoiceNumber;
    }

    public LocalDate getPurchaseDate() {
        return purchaseDate;
    }

    public void setPurchaseDate(LocalDate purchaseDate) {
        this.purchaseDate = purchaseDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public Integer getIdProvider() {
        return idProvider;
    }

    public void setIdProvider(Integer idProvider) {
        this.idProvider = idProvider;
    }

    public List<PurchaseDetailDto> getDetails() {
        return details;
    }

    public void setDetails(List<PurchaseDetailDto> details) {
        this.details = details;
    }
}
