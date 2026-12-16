
package com.homebite.backend.service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.OrderRequestDTO;
import com.homebite.backend.dto.OrderResponseDTO;
import com.homebite.backend.entity.Cart;
import com.homebite.backend.entity.CartItem;
import com.homebite.backend.entity.Dish;
import com.homebite.backend.entity.KitchenSettings;
import com.homebite.backend.entity.Order;
import com.homebite.backend.entity.OrderItem;
import com.homebite.backend.repository.AddressRepository;
import com.homebite.backend.repository.CartItemRepository;
import com.homebite.backend.repository.CartRepository;
import com.homebite.backend.repository.DishRepository;
import com.homebite.backend.repository.KitchenSettingsRepository;
import com.homebite.backend.repository.OrderItemRepository;
import com.homebite.backend.repository.OrderRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final OrderItemRepository orderItemRepository;
    private final CartRepository cartRepository;
    private final CartItemRepository cartItemRepository;
    private final UserRepository userRepository;
    private final AddressRepository addressRepository;
    private final DishRepository dishRepository;
    private final KitchenSettingsRepository kitchenSettingsRepository;
    private final DeliverySlotService deliverySlotService;

    public OrderService(
            OrderRepository orderRepository,
            OrderItemRepository orderItemRepository,
            CartRepository cartRepository,
            CartItemRepository cartItemRepository,
            UserRepository userRepository,
            AddressRepository addressRepository,
            DishRepository dishRepository,
            KitchenSettingsRepository kitchenSettingsRepository,
            DeliverySlotService deliverySlotService) {

        this.orderRepository = orderRepository;
        this.orderItemRepository = orderItemRepository;
        this.cartRepository = cartRepository;
        this.cartItemRepository = cartItemRepository;
        this.userRepository = userRepository;
        this.addressRepository = addressRepository;
        this.dishRepository = dishRepository;
        this.kitchenSettingsRepository = kitchenSettingsRepository;
        this.deliverySlotService = deliverySlotService;
    }

    private String generateOrderNumber() {
        return "HB-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 12)
                .toUpperCase();
    }

    private OrderResponseDTO convertToDTO(Order order) {

        OrderResponseDTO dto = new OrderResponseDTO();

        dto.setId(order.getId());
        dto.setOrderNumber(order.getOrderNumber());
        dto.setCustomerId(order.getCustomerId());
        dto.setDeliveryPartnerId(order.getDeliveryPartnerId());
        dto.setDeliveryAddressId(order.getDeliveryAddressId());
        dto.setDeliverySlotId(order.getDeliverySlotId());
        dto.setOrderType(order.getOrderType());
        dto.setStatus(order.getStatus());
        dto.setItemTotal(order.getItemTotal());
        dto.setDeliveryCharge(order.getDeliveryCharge());
        dto.setDiscountAmount(order.getDiscountAmount());
        dto.setDeliveryTip(order.getDeliveryTip());
        dto.setTotalAmount(order.getTotalAmount());
        dto.setCouponId(order.getCouponId());
        dto.setDeliveryInstructions(order.getDeliveryInstructions());
        dto.setPreferredSlot(order.getPreferredSlot());
        dto.setEstimatedDeliveryTime(order.getEstimatedDeliveryTime());
        dto.setCreatedAt(order.getCreatedAt());
        dto.setUpdatedAt(order.getUpdatedAt());

        return dto;
    }

    private OrderResponseDTO createOrderFromCart(OrderRequestDTO request) {

        if (!userRepository.existsById(request.getCustomerId())) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer not found");
        }

        KitchenSettings kitchenSettings =
                kitchenSettingsRepository.findById(1L)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Kitchen settings not found"));

        if (!Boolean.TRUE.equals(kitchenSettings.getIsOpen())) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Kitchen is currently closed");
        }

        if (!Boolean.TRUE.equals(kitchenSettings.getAcceptsOrders())) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Kitchen is currently not accepting orders");
        }

        if (request.getCouponId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Coupon processing is not implemented yet");
        }

        if (request.getOrderType() == Order.OrderType.HOME_DELIVERY) {

            if (request.getDeliveryAddressId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Delivery address is required for home delivery");
            }

            addressRepository.findByAddressIdAndUserId(
                    request.getDeliveryAddressId(),
                    request.getCustomerId()
            ).orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer delivery address not found"));

            if (request.getDeliverySlotId() == null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Delivery slot is required for home delivery");
            }
        }

        if (request.getOrderType() == Order.OrderType.SELF_PICKUP) {

            if (request.getDeliveryAddressId() != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Self pickup does not require a delivery address");
            }

            if (request.getDeliverySlotId() != null) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        "Self pickup does not require a delivery slot");
            }
        }

        Cart cart = cartRepository.findByUserId(request.getCustomerId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Customer cart not found"));

        List<CartItem> cartItems =
                cartItemRepository.findByCartId(cart.getCartId());

        if (cartItems.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Cart is empty");
        }

        BigDecimal itemTotal = BigDecimal.ZERO;
        List<OrderItem> orderItems = new ArrayList<>();

        for (CartItem cartItem : cartItems) {

            Dish dish = dishRepository.findById(cartItem.getDishId())
                    .orElseThrow(() -> new ResponseStatusException(
                            HttpStatus.NOT_FOUND,
                            "Dish not found"));

            if (!Boolean.TRUE.equals(dish.getIsAvailable())) {
                throw new ResponseStatusException(
                        HttpStatus.BAD_REQUEST,
                        dish.getDishName() + " is currently unavailable");
            }

            BigDecimal unitPrice = dish.getPrice();

            BigDecimal lineTotal = unitPrice.multiply(
                    BigDecimal.valueOf(cartItem.getQuantity()));

            itemTotal = itemTotal.add(lineTotal);

            OrderItem orderItem = new OrderItem();

            orderItem.setDishId(dish.getDishId());
            orderItem.setDishName(dish.getDishName());
            orderItem.setQuantity(cartItem.getQuantity());
            orderItem.setUnitPrice(unitPrice);
            orderItem.setItemTotal(lineTotal);
            orderItem.setCustomizationDetails(null);

            orderItems.add(orderItem);
        }

        BigDecimal minimumOrderAmount =
                kitchenSettings.getMinimumOrderAmount();

        if (itemTotal.compareTo(minimumOrderAmount) < 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Minimum order amount is Rs. "
                            + minimumOrderAmount
                            + ". Your cart total is Rs. "
                            + itemTotal);
        }

        BigDecimal deliveryCharge = BigDecimal.ZERO;

        BigDecimal deliveryTip = request.getDeliveryTip() == null
                ? BigDecimal.ZERO
                : request.getDeliveryTip();

        BigDecimal discountAmount = BigDecimal.ZERO;

        BigDecimal totalAmount = itemTotal
                .add(deliveryCharge)
                .subtract(discountAmount)
                .add(deliveryTip);

        // Reserve delivery slot before saving the order.
        // The reservation participates in the same transaction.
        if (request.getOrderType() == Order.OrderType.HOME_DELIVERY) {
            deliverySlotService.reserveSlot(request.getDeliverySlotId());
        }

        Order order = new Order();

        order.setOrderNumber(generateOrderNumber());
        order.setCustomerId(request.getCustomerId());
        order.setDeliveryAddressId(request.getDeliveryAddressId());
        order.setDeliverySlotId(request.getDeliverySlotId());
        order.setOrderType(request.getOrderType());
        order.setStatus(Order.OrderStatus.PENDING);
        order.setItemTotal(itemTotal);
        order.setDeliveryCharge(deliveryCharge);
        order.setDiscountAmount(discountAmount);
        order.setDeliveryTip(deliveryTip);
        order.setTotalAmount(totalAmount);
        order.setDeliveryInstructions(request.getDeliveryInstructions());
        order.setPreferredSlot(request.getPreferredSlot());

        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : orderItems) {
            item.setOrderId(savedOrder.getId());
        }

        orderItemRepository.saveAll(orderItems);

        cartItemRepository.deleteAll(cartItems);

        return convertToDTO(savedOrder);
    }

    @Transactional
    public OrderResponseDTO placeOrder(OrderRequestDTO request) {
        return createOrderFromCart(request);
    }

    public List<OrderResponseDTO> getAllOrders() {

        return orderRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public OrderResponseDTO getOrderById(Long orderId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        return convertToDTO(order);
    }

    public OrderResponseDTO getOrderByNumber(String orderNumber) {

        Order order = orderRepository.findByOrderNumber(orderNumber)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        return convertToDTO(order);
    }

    public List<OrderResponseDTO> getOrdersByCustomerId(Long customerId) {

        if (!userRepository.existsById(customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Customer not found");
        }

        return orderRepository.findByCustomerId(customerId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderResponseDTO> getOrdersByStatus(
            Order.OrderStatus status) {

        return orderRepository.findByStatus(status)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public List<OrderItem> getOrderItems(Long orderId) {

        if (!orderRepository.existsById(orderId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found");
        }

        return orderItemRepository.findByOrderId(orderId);
    }

    @Transactional
    public OrderResponseDTO cancelOrder(Long orderId, Long customerId) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        if (!order.getCustomerId().equals(customerId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "You cannot cancel another customer's order");
        }

        if (order.getStatus() != Order.OrderStatus.PENDING
                && order.getStatus() != Order.OrderStatus.ACCEPTED) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Order cannot be cancelled at this stage");
        }

        order.setStatus(Order.OrderStatus.CANCELLED);

        // Release reserved capacity when a home-delivery order is cancelled.
        if (order.getDeliverySlotId() != null) {
            deliverySlotService.releaseSlot(order.getDeliverySlotId());
        }

        Order updatedOrder = orderRepository.save(order);

        return convertToDTO(updatedOrder);
    }

    // Update order status using controlled transition rules.
    @Transactional
    public OrderResponseDTO updateOrderStatus(
            Long orderId,
            Order.OrderStatus newStatus) {

        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Order not found"));

        Order.OrderStatus currentStatus = order.getStatus();

        boolean validTransition = false;

        if (currentStatus == Order.OrderStatus.PENDING) {

            validTransition =
                    newStatus == Order.OrderStatus.ACCEPTED
                    || newStatus == Order.OrderStatus.REJECTED;

        } else if (currentStatus == Order.OrderStatus.ACCEPTED) {

            validTransition =
                    newStatus == Order.OrderStatus.PREPARING;

        } else if (currentStatus == Order.OrderStatus.PREPARING) {

            if (order.getOrderType() == Order.OrderType.SELF_PICKUP) {

                validTransition =
                        newStatus == Order.OrderStatus.READY_FOR_PICKUP;

            } else if (order.getOrderType() == Order.OrderType.HOME_DELIVERY) {

                validTransition =
                        newStatus == Order.OrderStatus.OUT_FOR_DELIVERY;
            }

        } else if (currentStatus == Order.OrderStatus.READY_FOR_PICKUP
                || currentStatus == Order.OrderStatus.OUT_FOR_DELIVERY) {

            validTransition =
                    newStatus == Order.OrderStatus.DELIVERED;
        }

        if (!validTransition) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid order status transition from "
                            + currentStatus + " to " + newStatus);
        }

        order.setStatus(newStatus);

        // Release reserved capacity if the kitchen rejects the order.
        if (newStatus == Order.OrderStatus.REJECTED
                && order.getDeliverySlotId() != null) {

            deliverySlotService.releaseSlot(order.getDeliverySlotId());
        }

        Order updatedOrder = orderRepository.save(order);

        return convertToDTO(updatedOrder);
    }
}
