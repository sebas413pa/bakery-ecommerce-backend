package org.wms.dto;

import org.wms.model.Product;

import java.math.BigDecimal;

public class PurchaseDetailDto {
    private Integer idProduct;
    private Integer amount;
    private BigDecimal unitPrice;

    public Integer getIdProduct() {
        return idProduct;
    }

    public void setIdProduct(Integer idProduct) {
        this.idProduct = idProduct;
    }

    public Integer getAmount() {
        return amount;
    }

    public void setAmount(Integer amount) {
        this.amount = amount;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }
}
