
package com.homebite.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.homebite.backend.dto.InvoiceRequestDTO;
import com.homebite.backend.dto.InvoiceResponseDTO;
import com.homebite.backend.entity.Invoice;
import com.homebite.backend.repository.InvoiceRepository;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class InvoiceService {

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final UserRepository userRepository;

    public InvoiceService(
            InvoiceRepository invoiceRepository,
            OrderRepository orderRepository,
            UserRepository userRepository) {
        this.invoiceRepository = invoiceRepository;
        this.orderRepository = orderRepository;
        this.userRepository = userRepository;
    }

    @Transactional
    public InvoiceResponseDTO createInvoice(InvoiceRequestDTO request) {

        var order = orderRepository.findById(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!userRepository.existsById(request.getCustomerId())) {
            throw new RuntimeException("Customer not found");
        }

        if (!order.getCustomerId().equals(request.getCustomerId())) {
            throw new RuntimeException("Order does not belong to this customer");
        }

        if (invoiceRepository.existsByOrderId(request.getOrderId())) {
            throw new RuntimeException("Invoice already exists for this order");
        }

        BigDecimal subtotal = request.getSubtotal();
        BigDecimal deliveryCharge = request.getDeliveryCharge() == null
                ? BigDecimal.ZERO : request.getDeliveryCharge();
        BigDecimal discountAmount = request.getDiscountAmount() == null
                ? BigDecimal.ZERO : request.getDiscountAmount();

        BigDecimal totalAmount = subtotal.add(deliveryCharge).subtract(discountAmount);

        if (totalAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Invoice total cannot be negative");
        }

        Invoice invoice = new Invoice();

        invoice.setInvoiceNumber(generateInvoiceNumber());
        invoice.setOrderId(request.getOrderId());
        invoice.setCustomerId(request.getCustomerId());
        invoice.setSubtotal(subtotal);
        invoice.setDeliveryCharge(deliveryCharge);
        invoice.setDiscountAmount(discountAmount);
        invoice.setTotalAmount(totalAmount);
        invoice.setPdfUrl(request.getPdfUrl());

        Invoice savedInvoice = invoiceRepository.save(invoice);

        return convertToResponse(savedInvoice);
    }

    public List<InvoiceResponseDTO> getAllInvoices() {
        return invoiceRepository.findAll()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    public InvoiceResponseDTO getInvoiceById(Long id) {
        Invoice invoice = invoiceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        return convertToResponse(invoice);
    }

    public InvoiceResponseDTO getInvoiceByNumber(String invoiceNumber) {
        Invoice invoice = invoiceRepository.findByInvoiceNumber(invoiceNumber)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        return convertToResponse(invoice);
    }

    public InvoiceResponseDTO getInvoiceByOrderId(Long orderId) {
        Invoice invoice = invoiceRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Invoice not found"));

        return convertToResponse(invoice);
    }

    public List<InvoiceResponseDTO> getInvoicesByCustomerId(Long customerId) {
        return invoiceRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private String generateInvoiceNumber() {
        return "HB-" + UUID.randomUUID().toString()
                .replace("-", "").substring(0, 12).toUpperCase();
    }

    private InvoiceResponseDTO convertToResponse(Invoice invoice) {
        InvoiceResponseDTO response = new InvoiceResponseDTO();

        response.setId(invoice.getId());
        response.setInvoiceNumber(invoice.getInvoiceNumber());
        response.setOrderId(invoice.getOrderId());
        response.setCustomerId(invoice.getCustomerId());
        response.setSubtotal(invoice.getSubtotal());
        response.setDeliveryCharge(invoice.getDeliveryCharge());
        response.setDiscountAmount(invoice.getDiscountAmount());
        response.setTotalAmount(invoice.getTotalAmount());
        response.setInvoiceDate(invoice.getInvoiceDate());
        response.setPdfUrl(invoice.getPdfUrl());

        return response;
    }
}
