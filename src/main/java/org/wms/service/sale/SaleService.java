package org.wms.service.sale;

import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.wms.dto.sale.SaleBillDto;
import org.wms.dto.sale.SaleDetailDto;
import org.wms.dto.sale.SaleDto;
import org.wms.model.client.Client;
import org.wms.model.movements.Product;
import org.wms.model.sale.SaleDetail;
import org.wms.model.sale.Invoice;
import org.wms.model.inventory.Sale;
import org.wms.repository.discount.DiscountRepository;
import org.wms.repository.movements.ProductRepository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SaleService {

    @Autowired
    private org.wms.repository.inventory.SaleRepository saleRepository;

    @Autowired
    private org.wms.repository.client.ClientRepository clientRepository;

    @Autowired
    private ProductRepository productRepository;

    @Autowired
    private DiscountRepository discountRepository;

    @Autowired
    private org.wms.repository.sale.SaleDetailRepository saleDetailRepository;

    @Autowired
    private InvoiceService invoiceService;

    public List<SaleDto> listAll() {
        return saleRepository.findAll()
                .stream()
                .filter(Sale::getStatus)
                .map(SaleDto::new)
                .toList();
    }

    public Optional<SaleDto> listById(Long idSale) {
        return saleRepository.findById(idSale).map(SaleDto::new);
    }

    @Transactional
    public SaleBillDto create(SaleDto dto) {
        Client client = clientRepository.findById(dto.getIdClient())
                .orElseThrow(() -> new RuntimeException("Client not found"));

        Sale newSale = new Sale();
        newSale.setSaleDate(dto.getSaleDate());
        newSale.setStatus(true);
        newSale.setCreatedAt(LocalDateTime.now());
        newSale.setUpdatedAt(LocalDateTime.now());
        newSale.setClient(client);

        List<SaleDetail> details = new ArrayList<>();
        BigDecimal total = BigDecimal.ZERO;

        for (SaleDetailDto detailDto : dto.getDetails()) {
            Product product = productRepository.findById(detailDto.getIdProduct())
                    .orElseThrow(() -> new RuntimeException("Product not found"));

            Integer amount = detailDto.getAmount();
            BigDecimal unitPrice = detailDto.getUnitPrice();


            BigDecimal discountAmount = BigDecimal.ZERO;
            var optionalDiscount = discountRepository.findBestActiveDiscount(product, amount);

            if (optionalDiscount.isPresent()) {
                var discount = optionalDiscount.get();
                BigDecimal percentage = discount.getPorcentaje().divide(BigDecimal.valueOf(100));
                discountAmount = unitPrice.multiply(BigDecimal.valueOf(amount)).multiply(percentage);
            }

            SaleDetail detail = new SaleDetail();
            detail.setSale(newSale);
            detail.setProduct(product);
            detail.setAmount(amount);
            detail.setUnitPrice(unitPrice);
            detail.setDiscount(discountAmount);
            detail.setStatus(true);
            detail.setCreatedAt(LocalDateTime.now());
            detail.setUpdatedAt(LocalDateTime.now());

            total = total.add(unitPrice.multiply(BigDecimal.valueOf(amount)).subtract(discountAmount));
            details.add(detail);
        }

        newSale.setTotal(total);
        Sale savedSale = saleRepository.save(newSale);
        saleDetailRepository.saveAll(details);
        savedSale.setDetails(details);

        Invoice invoice = invoiceService.createInvoiceFromSale(savedSale);

        return new SaleBillDto(savedSale, invoice);
    }

    public void deactivate(Long idSale) {
        Sale sale = saleRepository.findById(idSale)
                .orElseThrow(() -> new RuntimeException("Sale not found"));
        sale.setStatus(false);
        sale.setUpdatedAt(LocalDateTime.now());

        saleRepository.save(sale);
    }


    public List<SaleDto> findSalesByDateRange(LocalDateTime startDate, LocalDateTime endDate) {
        List<Sale> sales = saleRepository.findBySaleDateBetween(startDate, endDate)
                .stream()
                .filter(Sale::getStatus)  // Sólo activas
                .collect(Collectors.toList());

        return sales.stream()
                .map(SaleDto::new)
                .collect(Collectors.toList());
    }
}
