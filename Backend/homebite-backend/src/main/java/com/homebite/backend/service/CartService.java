
package com.homebite.backend.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.homebite.backend.dto.CartRequestDTO;
import com.homebite.backend.dto.CartResponseDTO;
import com.homebite.backend.entity.Cart;
import com.homebite.backend.repository.CartRepository;
import com.homebite.backend.repository.UserRepository;

@Service
public class CartService {

    private final CartRepository cartRepository;
    private final UserRepository userRepository;

    public CartService(CartRepository cartRepository,
                       UserRepository userRepository) {
        this.cartRepository = cartRepository;
        this.userRepository = userRepository;
    }

    private CartResponseDTO convertToDTO(Cart cart) {
        CartResponseDTO dto = new CartResponseDTO();

        dto.setCartId(cart.getCartId());
        dto.setUserId(cart.getUserId());
        dto.setCreatedAt(cart.getCreatedAt());
        dto.setUpdatedAt(cart.getUpdatedAt());

        return dto;
    }

    @Transactional
    public CartResponseDTO createCart(CartRequestDTO request) {

        if (!userRepository.existsById(request.getUserId())) {
            throw new ResponseStatusException(
                HttpStatus.NOT_FOUND, "User not found");
        }

        if (cartRepository.existsByUserId(request.getUserId())) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT, "Cart already exists for this user");
        }

        Cart cart = new Cart();
        cart.setUserId(request.getUserId());

        return convertToDTO(cartRepository.save(cart));
    }

    public List<CartResponseDTO> getAllCarts() {
        return cartRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public CartResponseDTO getCartById(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cart not found"));

        return convertToDTO(cart);
    }

    public CartResponseDTO getCartByUserId(Long userId) {
        Cart cart = cartRepository.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cart not found for this user"));

        return convertToDTO(cart);
    }

    @Transactional
    public void deleteCart(Long cartId) {
        Cart cart = cartRepository.findById(cartId)
                .orElseThrow(() -> new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Cart not found"));

        cartRepository.delete(cart);
    }
}
