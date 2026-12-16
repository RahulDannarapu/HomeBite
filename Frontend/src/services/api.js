
const API_BASE_URL = '/api';

// Central API helper: automatically attaches JWT authentication
async function apiFetch(url, options = {}) {
  const token = sessionStorage.getItem('token');

  const headers = new Headers(options.headers || {});

  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  // IMPORTANT: fetch must be lowercase
  return fetch(url, {
    ...options,
    headers
  });
}

// ==============================
// CATEGORIES AND DISHES
// ==============================

export async function getCategories() {
  const response = await apiFetch(`${API_BASE_URL}/categories`);

  if (!response.ok) {
    throw new Error('Failed to fetch categories');
  }

  return response.json();
}

export async function getDishes() {
  const response = await apiFetch(`${API_BASE_URL}/dishes`);

  if (!response.ok) {
    throw new Error('Failed to fetch dishes');
  }

  return response.json();
}
const data = await getDishes();
console.log("HOME BITE DISH DATA:", data);

// ==============================
// USER AUTHENTICATION
// ==============================

// Register a new customer
export async function registerUser(userData) {
  const response = await apiFetch(`${API_BASE_URL}/users/register`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(userData)
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Registration failed. Please try again.'
    );
  }

  return data;
}

// Login customer
export async function loginUser(loginData) {
  const response = await apiFetch(`${API_BASE_URL}/users/login`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(loginData)
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Invalid email or password.'
    );
  }

  return data;
}

// Update customer profile
export async function updateUser(userId, userData) {
  const response = await apiFetch(
    `${API_BASE_URL}/users/${userId}`,
    {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(userData)
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Failed to update profile.'
    );
  }

  return data;
}

// ==============================
// CUSTOMER ORDERS
// ==============================

// Get customer orders
export async function getCustomerOrders(customerId) {
  const response = await apiFetch(
    `${API_BASE_URL}/orders/customer/${customerId}`
  );

  if (!response.ok) {
    throw new Error('Failed to fetch your orders.');
  }

  return response.json();
}

// Place an order
export async function placeOrder(orderData) {
  const response = await apiFetch(`${API_BASE_URL}/orders`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(orderData)
  });

  if (!response.ok) {
    const errorText = await response.text();
    throw new Error(errorText || 'Unable to place order.');
  }

  return response.json();
}

// Get order items
export async function getOrderItems(orderId) {
  const response = await apiFetch(
    `${API_BASE_URL}/orders/${orderId}/items`
  );

  if (!response.ok) {
    throw new Error('Unable to load order items.');
  }

  return response.json();
}

// Cancel a customer order
export async function cancelOrder(orderId, customerId) {
  const response = await apiFetch(
    `${API_BASE_URL}/orders/${orderId}/cancel?customerId=${customerId}`,
    {
      method: 'PUT'
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to cancel order.'
    );
  }

  return data;
}

// ==============================
// CART
// ==============================

// Get customer's cart
export async function getCustomerCart(userId) {
  const response = await apiFetch(
    `${API_BASE_URL}/carts/user/${userId}`
  );

  if (!response.ok) {
    if (response.status === 404) {
      return null;
    }

    throw new Error('Failed to fetch customer cart.');
  }

  return response.json();
}

// Create a new cart
export async function createCart(userId) {
  const response = await apiFetch(`${API_BASE_URL}/carts`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ userId })
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Failed to create cart.'
    );
  }

  return data;
}

// Add an item to cart
export async function addCartItem(cartId, dishId, quantity = 1) {
  const response = await apiFetch(`${API_BASE_URL}/cart-items`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({
      cartId,
      dishId,
      quantity,
      specialInstructions: ''
    })
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Failed to add item to cart.'
    );
  }

  return data;
}

// Get items in cart
export async function getCartItems(cartId) {
  const response = await apiFetch(
    `${API_BASE_URL}/cart-items/cart/${cartId}`
  );

  if (!response.ok) {
    throw new Error('Failed to fetch cart items.');
  }

  return response.json();
}

// Update cart item quantity
export async function updateCartItem(
  cartItemId,
  cartId,
  dishId,
  quantity
) {
  const response = await apiFetch(
    `${API_BASE_URL}/cart-items/${cartItemId}`,
    {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({
        cartId,
        dishId,
        quantity,
        specialInstructions: ''
      })
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Failed to update cart item.'
    );
  }

  return data;
}

// Remove cart item
export async function deleteCartItem(cartItemId) {
  const response = await apiFetch(
    `${API_BASE_URL}/cart-items/${cartItemId}`,
    {
      method: 'DELETE'
    }
  );

  if (!response.ok) {
    throw new Error('Failed to remove cart item.');
  }
}

// ==============================
// CUSTOMER ADDRESSES
// ==============================

// Get all saved addresses for a customer
export async function getCustomerAddresses(userId) {
  const response = await apiFetch(
    `${API_BASE_URL}/addresses/user/${userId}`
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Failed to fetch saved addresses.'
    );
  }

  return data;
}

// Add a new customer address
export async function createAddress(addressData) {
  const response = await apiFetch(`${API_BASE_URL}/addresses`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(addressData)
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Failed to save address.'
    );
  }

  return data;
}

// ==============================
// DELIVERY SLOTS
// ==============================

// Get active delivery slots
export async function getActiveDeliverySlots() {
  const response = await apiFetch(
    `${API_BASE_URL}/delivery-slots/active`
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Failed to fetch delivery slots.'
    );
  }

  return data;
}

// ==============================
// DELIVERY TRACKING
// ==============================

// Get delivery tracking details for an order
export async function getOrderTracking(orderId) {
  const response = await apiFetch(
    `${API_BASE_URL}/delivery-tracking/order/${orderId}`
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to load delivery tracking.'
    );
  }

  return data;
}

// ==============================
// CATEGORY MANAGEMENT
// ==============================

// Add a new category
export async function addCategory(categoryData) {
  const response = await apiFetch(`${API_BASE_URL}/categories`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(categoryData)
  });

  if (!response.ok) {
    throw new Error('Unable to add category.');
  }

  return response.json();
}

// Update an existing category
export async function updateCategory(categoryId, categoryData) {
  const response = await apiFetch(
    `${API_BASE_URL}/categories/${categoryId}`,
    {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(categoryData)
    }
  );

  if (!response.ok) {
    throw new Error('Unable to update category.');
  }

  return response.json();
}

// Delete a category
export async function deleteCategory(categoryId) {
  const response = await apiFetch(
    `${API_BASE_URL}/categories/${categoryId}`,
    {
      method: 'DELETE'
    }
  );

  if (!response.ok) {
    throw new Error('Unable to delete category.');
  }

  return true;
}

// ==============================
// DISH MANAGEMENT
// ==============================

// Add a new dish
export async function addDish(dishData) {
  const response = await apiFetch(`${API_BASE_URL}/dishes`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(dishData)
  });

  if (!response.ok) {
    throw new Error('Unable to add dish.');
  }

  return response.json();
}

// Update an existing dish
export async function updateDish(dishId, dishData) {
  const response = await apiFetch(
    `${API_BASE_URL}/dishes/${dishId}`,
    {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(dishData)
    }
  );

  if (!response.ok) {
    throw new Error('Unable to update dish.');
  }

  return response.json();
}

// Delete a dish
export async function deleteDish(dishId) {
  const response = await apiFetch(
    `${API_BASE_URL}/dishes/${dishId}`,
    {
      method: 'DELETE'
    }
  );

  if (!response.ok) {
    throw new Error('Unable to delete dish.');
  }

  return true;
}

// ==============================
// PAYMENTS
// ==============================

// Create a payment record
export async function createPayment(paymentData) {
  const response = await apiFetch(`${API_BASE_URL}/payments`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify(paymentData)
  });

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to create payment.'
    );
  }

  return data;
}

// Confirm mock payment result
export async function confirmMockPayment(paymentId, success) {
  const response = await apiFetch(
    `${API_BASE_URL}/payments/${paymentId}/mock-confirm`,
    {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify({ success })
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to process mock payment.'
    );
  }

  return data;
}

// ==============================
// ADMIN - ORDERS AND USERS
// ==============================

// Get all orders for Admin Dashboard
export async function getAllOrders() {
  const response = await apiFetch(`${API_BASE_URL}/orders`);

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to fetch all orders.'
    );
  }

  return data;
}

// Update order status
export async function updateOrderStatus(orderId, status) {
  const response = await apiFetch(
    `${API_BASE_URL}/orders/${orderId}/status?status=${encodeURIComponent(status)}`,
    {
      method: 'PUT'
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to update order status.'
    );
  }

  return data;
}

// Get all users
export async function getAllUsers() {
  const response = await apiFetch(`${API_BASE_URL}/users`);

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to fetch users.'
    );
  }

  return data;
}

// ==============================
// DELIVERY PARTNERS
// ==============================

// Assign a delivery partner to an order
export async function createDeliveryAssignment(assignmentData) {
  const response = await apiFetch(
    `${API_BASE_URL}/delivery-assignments`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(assignmentData)
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to assign delivery partner.'
    );
  }

  return data;
}

// Register a delivery partner from Admin Dashboard
export async function registerDeliveryPartner(partnerData) {
  const response = await apiFetch(
    `${API_BASE_URL}/users/admin/register-delivery-partner`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(partnerData)
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to register delivery partner.'
    );
  }

  return data;
}

// Get deliveries assigned to a delivery partner
export async function getPartnerAssignments(partnerId) {
  const response = await apiFetch(
    `${API_BASE_URL}/delivery-assignments/partner/${partnerId}`
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to fetch assigned deliveries.'
    );
  }

  return data;
}

// Update delivery assignment status
export async function updateDeliveryAssignmentStatus(
  assignmentId,
  status,
  rejectionReason = ''
) {
  const params = new URLSearchParams({ status });

  if (rejectionReason) {
    params.append('rejectionReason', rejectionReason);
  }

  const response = await apiFetch(
    `${API_BASE_URL}/delivery-assignments/${assignmentId}/status?${params}`,
    {
      method: 'PUT'
    }
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error || 'Unable to update delivery status.'
    );
  }

  return data;
}

// Get all delivery assignments for Admin monitoring
export async function getAllDeliveryAssignments() {
  const response = await apiFetch(
    `${API_BASE_URL}/delivery-assignments`
  );

  const data = await response.json();

  if (!response.ok) {
    throw new Error(
      data.message || data.error ||
      'Unable to fetch delivery assignments.'
    );
  }

  return data;
}
