
const API_BASE_URL = 'https://homebite-r5o7.onrender.com/api';

// ==============================
// CENTRAL API HELPER
// ==============================

async function apiFetch(url, options = {}) {
  const token = sessionStorage.getItem('token');

  const headers = new Headers(options.headers || {});

  if (token) {
    headers.set('Authorization', `Bearer ${token}`);
  }

  try {
    const response = await fetch(url, {
      ...options,
      headers
    });

    return response;
  } catch (error) {
    console.error('API NETWORK ERROR:', url, error);
    throw new Error('Unable to connect to HomeBite server. Please try again.');
  }
}

// Read response safely
async function readResponse(response) {
  const text = await response.text();

  if (!text) return null;

  try {
    return JSON.parse(text);
  } catch {
    return text;
  }
}

// Extract backend error message
function getErrorMessage(data, fallback) {
  if (typeof data === 'string' && data.trim()) {
    return data;
  }

  return data?.message || data?.error || fallback;
}

// ==============================
// CATEGORIES AND DISHES
// ==============================

export async function getCategories() {
  const response = await apiFetch(`${API_BASE_URL}/categories`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Failed to fetch categories. Status: ${response.status}`));
  }

  return data;
}

export async function getDishes() {
  const response = await apiFetch(`${API_BASE_URL}/dishes`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Failed to fetch dishes. Status: ${response.status}`));
  }

  return data;
}

// ==============================
// USER AUTHENTICATION
// ==============================

// Send OTP for new customer registration
export async function registerUser(userData) {
  const response = await apiFetch(
    `${API_BASE_URL}/users/register/send-otp`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(userData)
    }
  );

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to send verification OTP.'));
  }

  return data;
}

// Verify OTP and complete customer registration
export async function verifyRegistrationOtp(verificationData) {
  const response = await apiFetch(
    `${API_BASE_URL}/users/register/verify-otp`,
    {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(verificationData)
    }
  );

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'OTP verification failed.'));
  }

  return data;
}

// Login
export async function loginUser(loginData) {
  const response = await apiFetch(`${API_BASE_URL}/users/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(loginData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Invalid email or password.'));
  }

  return data;
}

// Update customer profile
export async function updateUser(userId, userData) {
  const response = await apiFetch(`${API_BASE_URL}/users/${userId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(userData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Failed to update profile. Status: ${response.status}`));
  }

  return data;
}

// ==============================
// CUSTOMER ORDERS
// ==============================

export async function getCustomerOrders(customerId) {
  const response = await apiFetch(`${API_BASE_URL}/orders/customer/${customerId}`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Failed to fetch your orders. Status: ${response.status}`));
  }

  return data;
}

export async function placeOrder(orderData) {
  const response = await apiFetch(`${API_BASE_URL}/orders`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(orderData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Unable to place order. Status: ${response.status}`));
  }

  return data;
}

export async function getOrderItems(orderId) {
  const response = await apiFetch(`${API_BASE_URL}/orders/${orderId}/items`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Unable to load order items. Status: ${response.status}`));
  }

  return data;
}

export async function cancelOrder(orderId, customerId) {
  const response = await apiFetch(
    `${API_BASE_URL}/orders/${orderId}/cancel?customerId=${customerId}`,
    { method: 'PUT' }
  );

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to cancel order.'));
  }

  return data;
}

// ==============================
// CART
// ==============================

export async function getCustomerCart(userId) {
  const url = `${API_BASE_URL}/carts/user/${userId}`;

  console.log('GET CUSTOMER CART:', url);

  const response = await apiFetch(url);
  const data = await readResponse(response);

  console.log('GET CART STATUS:', response.status);
  console.log('GET CART RESPONSE:', data);

  if (response.status === 404) {
    console.log('No existing cart found for user:', userId);
    return null;
  }

  if (!response.ok) {
    throw new Error(
      getErrorMessage(data, `Failed to fetch customer cart. Status: ${response.status}`)
    );
  }

  return data;
}

export async function createCart(userId) {
  console.log('CREATING CART FOR USER:', userId);

  const response = await apiFetch(`${API_BASE_URL}/carts`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ userId })
  });

  const data = await readResponse(response);

  console.log('CREATE CART STATUS:', response.status);
  console.log('CREATE CART RESPONSE:', data);

  if (!response.ok) {
    throw new Error(
      getErrorMessage(data, `Failed to create cart. Status: ${response.status}`)
    );
  }

  return data;
}

export async function addCartItem(cartId, dishId, quantity = 1) {
  console.log('ADDING CART ITEM:', { cartId, dishId, quantity });

  const response = await apiFetch(`${API_BASE_URL}/cart-items`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      cartId,
      dishId,
      quantity,
      specialInstructions: ''
    })
  });

  const data = await readResponse(response);

  console.log('ADD CART ITEM STATUS:', response.status);
  console.log('ADD CART ITEM RESPONSE:', data);

  if (!response.ok) {
    throw new Error(
      getErrorMessage(data, `Failed to add item to cart. Status: ${response.status}`)
    );
  }

  return data;
}

export async function getCartItems(cartId) {
  const response = await apiFetch(`${API_BASE_URL}/cart-items/cart/${cartId}`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Failed to fetch cart items. Status: ${response.status}`));
  }

  return data;
}

export async function updateCartItem(cartItemId, cartId, dishId, quantity) {
  const response = await apiFetch(`${API_BASE_URL}/cart-items/${cartItemId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({
      cartId,
      dishId,
      quantity,
      specialInstructions: ''
    })
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Failed to update cart item. Status: ${response.status}`));
  }

  return data;
}

export async function deleteCartItem(cartItemId) {
  const response = await apiFetch(`${API_BASE_URL}/cart-items/${cartItemId}`, {
    method: 'DELETE'
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Failed to remove cart item. Status: ${response.status}`));
  }

  return true;
}

// ==============================
// CUSTOMER ADDRESSES
// ==============================

export async function getCustomerAddresses(userId) {
  const response = await apiFetch(`${API_BASE_URL}/addresses/user/${userId}`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Failed to fetch saved addresses. Status: ${response.status}`));
  }

  return data;
}

export async function createAddress(addressData) {
  const response = await apiFetch(`${API_BASE_URL}/addresses`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(addressData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Failed to save address.'));
  }

  return data;
}

// ==============================
// DELIVERY SLOTS
// ==============================

export async function getActiveDeliverySlots() {
  const response = await apiFetch(`${API_BASE_URL}/delivery-slots/active`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Failed to fetch delivery slots. Status: ${response.status}`));
  }

  return data;
}

// ==============================
// DELIVERY TRACKING
// ==============================

export async function getOrderTracking(orderId) {
  const response = await apiFetch(`${API_BASE_URL}/delivery-tracking/order/${orderId}`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, `Unable to load delivery tracking. Status: ${response.status}`));
  }

  return data;
}

// ==============================
// CATEGORY MANAGEMENT
// ==============================

export async function addCategory(categoryData) {
  const response = await apiFetch(`${API_BASE_URL}/categories`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(categoryData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to add category.'));
  }

  return data;
}

export async function updateCategory(categoryId, categoryData) {
  const response = await apiFetch(`${API_BASE_URL}/categories/${categoryId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(categoryData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to update category.'));
  }

  return data;
}

export async function deleteCategory(categoryId) {
  const response = await apiFetch(`${API_BASE_URL}/categories/${categoryId}`, {
    method: 'DELETE'
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to delete category.'));
  }

  return true;
}

// ==============================
// DISH MANAGEMENT
// ==============================

export async function addDish(dishData) {
  const response = await apiFetch(`${API_BASE_URL}/dishes`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(dishData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to add dish.'));
  }

  return data;
}

export async function updateDish(dishId, dishData) {
  const response = await apiFetch(`${API_BASE_URL}/dishes/${dishId}`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(dishData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to update dish.'));
  }

  return data;
}

export async function deleteDish(dishId) {
  const response = await apiFetch(`${API_BASE_URL}/dishes/${dishId}`, {
    method: 'DELETE'
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to delete dish.'));
  }

  return true;
}

// ==============================
// PAYMENTS
// ==============================

export async function createPayment(paymentData) {
  const response = await apiFetch(`${API_BASE_URL}/payments`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(paymentData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to create payment.'));
  }

  return data;
}

export async function confirmMockPayment(paymentId, success) {
  const response = await apiFetch(`${API_BASE_URL}/payments/${paymentId}/mock-confirm`, {
    method: 'PUT',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ success })
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to process mock payment.'));
  }

  return data;
}

// ==============================
// ADMIN - ORDERS AND USERS
// ==============================

export async function getAllOrders() {
  const response = await apiFetch(`${API_BASE_URL}/orders`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to fetch all orders.'));
  }

  return data;
}

export async function updateOrderStatus(orderId, status) {
  const response = await apiFetch(
    `${API_BASE_URL}/orders/${orderId}/status?status=${encodeURIComponent(status)}`,
    { method: 'PUT' }
  );

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to update order status.'));
  }

  return data;
}

export async function getAllUsers() {
  const response = await apiFetch(`${API_BASE_URL}/users`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to fetch users.'));
  }

  return data;
}

// ==============================
// DELIVERY PARTNERS
// ==============================

export async function createDeliveryAssignment(assignmentData) {
  const response = await apiFetch(`${API_BASE_URL}/delivery-assignments`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(assignmentData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to assign delivery partner.'));
  }

  return data;
}

export async function registerDeliveryPartner(partnerData) {
  const response = await apiFetch(`${API_BASE_URL}/users/admin/register-delivery-partner`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(partnerData)
  });

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to register delivery partner.'));
  }

  return data;
}

export async function getPartnerAssignments(partnerId) {
  const response = await apiFetch(`${API_BASE_URL}/delivery-assignments/partner/${partnerId}`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to fetch assigned deliveries.'));
  }

  return data;
}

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
    { method: 'PUT' }
  );

  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to update delivery status.'));
  }

  return data;
}

export async function getAllDeliveryAssignments() {
  const response = await apiFetch(`${API_BASE_URL}/delivery-assignments`);
  const data = await readResponse(response);

  if (!response.ok) {
    throw new Error(getErrorMessage(data, 'Unable to fetch delivery assignments.'));
  }

  return data;
}
