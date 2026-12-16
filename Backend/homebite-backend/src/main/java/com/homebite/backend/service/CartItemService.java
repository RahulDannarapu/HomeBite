
package com.homebite.backend.service;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.CartItemRequestDTO;
import com.homebite.backend.dto.CartItemResponseDTO;
import com.homebite.backend.entity.Cart;
import com.homebite.backend.entity.CartItem;
import com.homebite.backend.entity.Dish;
import com.homebite.backend.repository.CartItemRepository;
import com.homebite.backend.repository.CartRepository;
import com.homebite.backend.repository.DishRepository;

@Service
public class CartItemService {

    private final CartItemRepository cartItemRepository;
    private final CartRepository cartRepository;
    private final DishRepository dishRepository;

    public CartItemService(CartItemRepository cartItemRepository,
                           CartRepository cartRepository,
                           DishRepository dishRepository) {
        this.cartItemRepository = cartItemRepository;
        this.cartRepository = cartRepository;
        this.dishRepository = dishRepository;
    }

    private CartItemResponseDTO convertToDTO(CartItem item) {

        CartItemResponseDTO dto = new CartItemResponseDTO();

        dto.setCartItemId(item.getCartItemId());
        dto.setCartId(item.getCartId());
        dto.setDishId(item.getDishId());

        dishRepository.findById(item.getDishId())
                .ifPresent(dish -> dto.setDishName(dish.getDishName()));

        dto.setQuantity(item.getQuantity());
        dto.setUnitPrice(item.getUnitPrice());

        BigDecimal totalPrice = item.getUnitPrice()
                .multiply(BigDecimal.valueOf(item.getQuantity()));

        dto.setTotalPrice(totalPrice);
        dto.setSpecialInstructions(item.getSpecialInstructions());
        dto.setCreatedAt(item.getCreatedAt());
        dto.setUpdatedAt(item.getUpdatedAt());

        return dto;
    }

    private Cart validateCart(Long cartId) {

        return cartRepository.findById(cartId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cart not found"));
    }

    private Dish validateDish(Long dishId) {

        Dish dish = dishRepository.findById(dishId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Dish not found"));

        if (!Boolean.TRUE.equals(dish.getIsAvailable())) {
            throw new ResponseStatusException(
                HttpStatus.BAD_REQUEST, "Dish is currently unavailable");
        }

        return dish;
    }

    @Transactional
    public CartItemResponseDTO addCartItem(CartItemRequestDTO request) {

        validateCart(request.getCartId());
        Dish dish = validateDish(request.getDishId());

        CartItem item = new CartItem();

        item.setCartId(request.getCartId());
        item.setDishId(request.getDishId());
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(dish.getPrice());
        item.setSpecialInstructions(request.getSpecialInstructions());

        CartItem savedItem = cartItemRepository.save(item);

        return convertToDTO(savedItem);
    }

    public List<CartItemResponseDTO> getAllCartItems() {

        return cartItemRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CartItemResponseDTO getCartItemById(Long cartItemId) {

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cart item not found"));

        return convertToDTO(item);
    }

    public List<CartItemResponseDTO> getCartItemsByCartId(Long cartId) {

        validateCart(cartId);

        return cartItemRepository.findByCartId(cartId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Transactional
    public CartItemResponseDTO updateCartItem(
            Long cartItemId, CartItemRequestDTO request) {

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cart item not found"));

        validateCart(request.getCartId());
        Dish dish = validateDish(request.getDishId());

        item.setCartId(request.getCartId());
        item.setDishId(request.getDishId());
        item.setQuantity(request.getQuantity());
        item.setUnitPrice(dish.getPrice());
        item.setSpecialInstructions(request.getSpecialInstructions());

        return convertToDTO(cartItemRepository.save(item));
    }

    @Transactional
    public void deleteCartItem(Long cartItemId) {

        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cart item not found"));

        cartItemRepository.delete(item);
    }
}
