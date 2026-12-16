
package com.homebite.backend.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.homebite.backend.dto.CartItemRequestDTO;
import com.homebite.backend.dto.CartItemResponseDTO;
import com.homebite.backend.service.CartItemService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/cart-items")
public class CartItemController {

    private final CartItemService cartItemService;

    public CartItemController(CartItemService cartItemService) {
        this.cartItemService = cartItemService;
    }

    @PostMapping
    public ResponseEntity<CartItemResponseDTO> addCartItem(
            @Valid @RequestBody CartItemRequestDTO request) {

        return new ResponseEntity<>(
                cartItemService.addCartItem(request),
                HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<CartItemResponseDTO>> getAllCartItems() {
        return ResponseEntity.ok(cartItemService.getAllCartItems());
    }

    @GetMapping("/{cartItemId}")
    public ResponseEntity<CartItemResponseDTO> getCartItemById(
            @PathVariable Long cartItemId) {

        return ResponseEntity.ok(
                cartItemService.getCartItemById(cartItemId));
    }

    @GetMapping("/cart/{cartId}")
    public ResponseEntity<List<CartItemResponseDTO>> getCartItemsByCartId(
            @PathVariable Long cartId) {

        return ResponseEntity.ok(
                cartItemService.getCartItemsByCartId(cartId));
    }

    @PutMapping("/{cartItemId}")
    public ResponseEntity<CartItemResponseDTO> updateCartItem(
            @PathVariable Long cartItemId,
            @Valid @RequestBody CartItemRequestDTO request) {

        return ResponseEntity.ok(
                cartItemService.updateCartItem(cartItemId, request));
    }

    @DeleteMapping("/{cartItemId}")
    public ResponseEntity<Void> deleteCartItem(
            @PathVariable Long cartItemId) {

        cartItemService.deleteCartItem(cartItemId);
        return ResponseEntity.noContent().build();
    }
}
