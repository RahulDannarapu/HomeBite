
import { useEffect, useState } from 'react';
import './App.css';
import Register from './components/Register';
import Login from './components/Login';
import CustomerDashboard from './components/CustomerDashboard';
import AdminDashboard from './components/AdminDashboard';
import DeliveryPartnerDashboard from './components/DeliveryPartnerDashboard';

import {
  getCategories,
  getDishes,
  getCustomerCart,
  createCart,
  getCartItems,
  addCartItem,
  updateCartItem,
  deleteCartItem,
  getCustomerAddresses,
  createAddress,
  getActiveDeliverySlots,
  placeOrder,
  createPayment,
  confirmMockPayment,
  updateUser
} from './services/api';

function mapBackendCartItem(item) {
  return {
    cartItemId: item.cartItemId,
    dishId: item.dishId,
    dishName: item.dishName,
    price: Number(item.unitPrice),
    quantity: item.quantity
  };
}

function App() {
  const [categories, setCategories] = useState([]);
  const [selectedCategory, setSelectedCategory] = useState(null);
  const [dishes, setDishes] = useState([]);
  const [cartItems, setCartItems] = useState([]);
  const [cartId, setCartId] = useState(null);
  const [cartLoading, setCartLoading] = useState(false);

  const [showCart, setShowCart] = useState(false);
  const [showRegister, setShowRegister] = useState(false);
  const [showLogin, setShowLogin] = useState(false);
  const [showDashboard, setShowDashboard] = useState(false);
  const [showCheckout, setShowCheckout] = useState(false);
  const [showAdminDashboard, setShowAdminDashboard] = useState(false);
  const [showDeliveryPartnerDashboard, setShowDeliveryPartnerDashboard] = useState(false);

  const [showProfile, setShowProfile] = useState(false);
  const [isEditingProfile, setIsEditingProfile] = useState(false);
  const [profileLoading, setProfileLoading] = useState(false);
  const [profileError, setProfileError] = useState('');
  const [profileSuccess, setProfileSuccess] = useState('');

  const [profileData, setProfileData] = useState({
    name: '',
    email: '',
    phone: ''
  });

  const [placedOrder, setPlacedOrder] = useState(null);
  const [orderType, setOrderType] = useState('SELF_PICKUP');

  const [addresses, setAddresses] = useState([]);
  const [selectedAddressId, setSelectedAddressId] = useState('');
  const [showAddressForm, setShowAddressForm] = useState(false);
  const [addressLoading, setAddressLoading] = useState(false);
  const [addressError, setAddressError] = useState('');

  const [deliverySlots, setDeliverySlots] = useState([]);
  const [selectedSlotId, setSelectedSlotId] = useState('');
  const [slotLoading, setSlotLoading] = useState(false);
  const [slotError, setSlotError] = useState('');

  const [searchTerm, setSearchTerm] = useState('');
  const [selectedDish, setSelectedDish] = useState(null);
  const [paymentMethod, setPaymentMethod] = useState('ONLINE');
  const [pendingPayment, setPendingPayment] = useState(null);
  const [paymentResult, setPaymentResult] = useState(null);
  const [selectedUpiApp, setSelectedUpiApp] = useState('GOOGLE_PAY');

  const [newAddress, setNewAddress] = useState({
    addressLabel: 'Home',
    recipientName: '',
    phone: '',
    addressLine: '',
    landmark: '',
    city: '',
    state: '',
    postalCode: '',
    isDefault: false
  });

  const [currentUser, setCurrentUser] = useState(() => {
  try {
    const savedUser = localStorage.getItem('homebiteUser');
    return savedUser ? JSON.parse(savedUser) : null;
  } catch (error) {
    localStorage.removeItem('homebiteUser');
    return null;
  }
});

  const [loadingCategories, setLoadingCategories] = useState(true);
  const [loadingDishes, setLoadingDishes] = useState(true);

  const [categoryError, setCategoryError] = useState('');
  const [dishError, setDishError] = useState('');
  const [cartError, setCartError] = useState('');

  // Return to homepage
  function goToHome() {
    setShowCart(false);
    setShowRegister(false);
    setShowLogin(false);
    setShowDashboard(false);
    setShowCheckout(false);
    setShowAdminDashboard(false);
    setShowProfile(false);
    setSelectedDish(null);
    setShowDeliveryPartnerDashboard(false);
  }

  // Logout and clear JWT authentication
  function handleLogout() {
  sessionStorage.removeItem('token');
  localStorage.removeItem('homebiteUser');

  setCurrentUser(null);
  setCartId(null);
  setCartItems([]);
  setCartError('');

  setShowProfile(false);
  setIsEditingProfile(false);

  goToHome();
}

  // Login and synchronize guest cart with backend cart
  async function handleLoginContinue(user) {
    setCurrentUser(user);
    setShowProfile(false);

    if (user.role === 'ADMIN') {
      setShowLogin(false);
      setShowRegister(false);
      setShowCart(false);
      setShowDashboard(false);
      setShowDeliveryPartnerDashboard(false);
      setShowAdminDashboard(true);
      return;
    }

    if (user.role === 'DELIVERY_PARTNER') {
      setShowLogin(false);
      setShowRegister(false);
      setShowCart(false);
      setShowDashboard(false);
      setShowAdminDashboard(false);
      setShowDeliveryPartnerDashboard(true);
      return;
    }

    setShowDeliveryPartnerDashboard(false);
    setShowAdminDashboard(false);
    setShowLogin(false);
    setShowRegister(false);
    setShowCart(false);
    setShowDashboard(true);
    setCartError('');

    try {
  console.log('Initializing cart for user:', user.id);

  let customerCart = await getCustomerCart(user.id);
  console.log('Existing cart response:', customerCart);

  if (!customerCart) {
    console.log('No cart found. Creating a new cart...');
    customerCart = await createCart(user.id);
    console.log('Created cart response:', customerCart);
  }

  console.log('Final cart ID:', customerCart?.cartId);

      const customerCartId = customerCart.cartId;
      setCartId(customerCartId);

      let backendItems = await getCartItems(customerCartId);

      for (const guestItem of cartItems) {
        const existingItem = backendItems.find(
          item => Number(item.dishId) === Number(guestItem.dishId)
        );

        if (existingItem) {
          const updatedItem = await updateCartItem(
            existingItem.cartItemId,
            customerCartId,
            existingItem.dishId,
            existingItem.quantity + guestItem.quantity
          );

          backendItems = backendItems.map(item =>
            item.cartItemId === existingItem.cartItemId
              ? updatedItem
              : item
          );
        } else {
          const addedItem = await addCartItem(
            customerCartId,
            guestItem.dishId,
            guestItem.quantity
          );

          backendItems = [...backendItems, addedItem];
        }
      }

      setCartItems(backendItems.map(mapBackendCartItem));
    } catch (error) {
      setCartError(error.message || 'Unable to synchronize your cart.');
    }
  }
  // Restore login session after page refresh
useEffect(() => {
  const token = sessionStorage.getItem('token');
  const savedUser = localStorage.getItem('homebiteUser');

  if (!token || !savedUser) {
    localStorage.removeItem('homebiteUser');
    return;
  }

  try {
    const user = JSON.parse(savedUser);

    if (!user?.id || !user?.role) {
      throw new Error('Invalid saved user');
    }

    handleLoginContinue(user);
  } catch (error) {
    sessionStorage.removeItem('token');
    localStorage.removeItem('homebiteUser');
    setCurrentUser(null);
  }
}, []);

  // Open My Profile
  const handleOpenProfile = () => {
    setProfileData({
      name: currentUser?.name || '',
      email: currentUser?.email || '',
      phone: currentUser?.phone || ''
    });

    setProfileError('');
    setProfileSuccess('');
    setIsEditingProfile(false);

    setShowProfile(true);
    setShowDashboard(false);
    setShowAdminDashboard(false);
    setShowDeliveryPartnerDashboard(false);
    setShowCart(false);
    setShowCheckout(false);
    setShowLogin(false);
    setShowRegister(false);
    setSelectedDish(null);
  };

  // Save profile changes
  const handleSaveProfile = async () => {
    if (!isEditingProfile || !currentUser?.id || profileLoading) {
      return;
    }

    setProfileLoading(true);
    setProfileError('');
    setProfileSuccess('');

    try {
      const updatedUser = await updateUser(currentUser.id, profileData);

      setCurrentUser(updatedUser);
localStorage.setItem('homebiteUser', JSON.stringify(updatedUser));

      setProfileData({
        name: updatedUser.name || '',
        email: updatedUser.email || '',
        phone: updatedUser.phone || ''
      });

      setIsEditingProfile(false);
      setProfileSuccess('Profile updated successfully!');
    } catch (error) {
      setProfileError(error.message || 'Failed to update profile.');
    } finally {
      setProfileLoading(false);
    }
  };

  // Handle profile input changes
  const handleProfileChange = (e) => {
    const { name, value } = e.target;

    setProfileData(previousData => ({
      ...previousData,
      [name]: value
    }));
  };

  // Add a dish to cart
  async function handleAddToCart(dish) {
    setCartError('');

    if (!currentUser) {
      setCartItems(currentItems => {
        const existingItem = currentItems.find(
          item => item.dishId === dish.dishId
        );

        if (existingItem) {
          return currentItems.map(item =>
            item.dishId === dish.dishId
              ? { ...item, quantity: item.quantity + 1 }
              : item
          );
        }

        return [
          ...currentItems,
          {
            dishId: dish.dishId,
            dishName: dish.dishName,
            price: Number(dish.price),
            quantity: 1
          }
        ];
      });

      return;
    }

    if (!cartId) {
      setCartError('Your cart is not ready. Please try again.');
      return;
    }

    try {
      const existingItem = cartItems.find(
        item => item.dishId === dish.dishId
      );

      if (existingItem) {
        const updatedItem = await updateCartItem(
          existingItem.cartItemId,
          cartId,
          dish.dishId,
          existingItem.quantity + 1
        );

        setCartItems(currentItems =>
          currentItems.map(item =>
            item.dishId === dish.dishId
              ? mapBackendCartItem(updatedItem)
              : item
          )
        );
      } else {
        const addedItem = await addCartItem(cartId, dish.dishId, 1);

        setCartItems(currentItems => [
          ...currentItems,
          mapBackendCartItem(addedItem)
        ]);
      }
    } catch (error) {
      setCartError(error.message || 'Unable to add this dish.');
    }
  }

  // Increase quantity
  async function increaseQuantity(dishId) {
    const item = cartItems.find(
      currentItem => currentItem.dishId === dishId
    );

    if (!item) return;

    if (!currentUser) {
      setCartItems(currentItems =>
        currentItems.map(currentItem =>
          currentItem.dishId === dishId
            ? { ...currentItem, quantity: currentItem.quantity + 1 }
            : currentItem
        )
      );

      return;
    }

    try {
      const updatedItem = await updateCartItem(
        item.cartItemId,
        cartId,
        item.dishId,
        item.quantity + 1
      );

      setCartItems(currentItems =>
        currentItems.map(currentItem =>
          currentItem.dishId === dishId
            ? mapBackendCartItem(updatedItem)
            : currentItem
        )
      );

      setCartError('');
    } catch (error) {
      setCartError(error.message || 'Unable to update quantity.');
    }
  }

  // Decrease quantity
  async function decreaseQuantity(dishId) {
    const item = cartItems.find(
      currentItem => currentItem.dishId === dishId
    );

    if (!item) return;

    if (!currentUser) {
      setCartItems(currentItems =>
        currentItems
          .map(currentItem =>
            currentItem.dishId === dishId
              ? { ...currentItem, quantity: currentItem.quantity - 1 }
              : currentItem
          )
          .filter(currentItem => currentItem.quantity > 0)
      );

      return;
    }

    try {
      if (item.quantity <= 1) {
        await deleteCartItem(item.cartItemId);

        setCartItems(currentItems =>
          currentItems.filter(
            currentItem => currentItem.dishId !== dishId
          )
        );
      } else {
        const updatedItem = await updateCartItem(
          item.cartItemId,
          cartId,
          item.dishId,
          item.quantity - 1
        );

        setCartItems(currentItems =>
          currentItems.map(currentItem =>
            currentItem.dishId === dishId
              ? mapBackendCartItem(updatedItem)
              : currentItem
          )
        );
      }

      setCartError('');
    } catch (error) {
      setCartError(error.message || 'Unable to update quantity.');
    }
  }

  // Remove item
  async function removeItem(dishId) {
    const item = cartItems.find(
      currentItem => currentItem.dishId === dishId
    );

    if (!item) return;

    if (!currentUser) {
      setCartItems(currentItems =>
        currentItems.filter(currentItem => currentItem.dishId !== dishId)
      );

      return;
    }

    try {
      await deleteCartItem(item.cartItemId);

      setCartItems(currentItems =>
        currentItems.filter(currentItem => currentItem.dishId !== dishId)
      );

      setCartError('');
    } catch (error) {
      setCartError(error.message || 'Unable to remove this item.');
    }
  }

  // Save a new delivery address
  async function handleSaveAddress(event) {
    event.preventDefault();
    setAddressError('');

    try {
      const savedAddress = await createAddress({
        ...newAddress,
        userId: currentUser.id
      });

      setAddresses(currentAddresses => [
        ...currentAddresses,
        savedAddress
      ]);

      setSelectedAddressId(String(savedAddress.addressId));
      setShowAddressForm(false);

      setNewAddress({
        addressLabel: 'Home',
        recipientName: '',
        phone: '',
        addressLine: '',
        landmark: '',
        city: '',
        state: '',
        postalCode: '',
        isDefault: false
      });
    } catch (error) {
      setAddressError(error.message || 'Unable to save address.');
    }
  }

  // Place order
  async function handlePlaceOrder() {
    if (!currentUser?.id) {
      alert('Please login before placing an order.');
      return;
    }

    if (cartItems.length === 0) {
      alert('Your cart is empty.');
      return;
    }

    if (orderType === 'HOME_DELIVERY') {
      if (!selectedAddressId) {
        alert('Please select a delivery address.');
        return;
      }

      if (!selectedSlotId) {
        alert('Please select a delivery slot.');
        return;
      }
    }

    const orderData = {
      customerId: currentUser.id,
      orderType,
      ...(orderType === 'HOME_DELIVERY' && {
        deliveryAddressId: Number(selectedAddressId),
        deliverySlotId: Number(selectedSlotId)
      })
    };

    setPaymentResult(null);

    try {
      const result = await placeOrder(orderData);

      if (paymentMethod === 'COD') {
        setCartItems([]);
        setPlacedOrder(result);
        setPendingPayment(null);
        setShowCheckout(false);
        return;
      }

      const payment = await createPayment({
        orderId: result.id,
        paymentMethod: 'ONLINE',
        amount: result.totalAmount
      });

      setCartItems([]);
      setPendingPayment(payment);
      setPlacedOrder(result);
      setShowCheckout(false);
    } catch (error) {
      alert(error.message || 'Unable to place order.');
    }
  }

  // Confirm a mock online payment
  async function handleMockPayment(success) {
    if (!pendingPayment?.id) {
      alert('Payment details not found. Please try again.');
      return;
    }

    try {
      const result = await confirmMockPayment(pendingPayment.id, success);
      setPaymentResult(result);
      setPendingPayment(null);
    } catch (error) {
      alert(error.message || 'Unable to process payment.');
    }
  }

  // Cart calculations
  const cartCount = cartItems.reduce(
    (total, item) => total + item.quantity,
    0
  );

  const cartTotal = cartItems.reduce(
    (total, item) => total + item.price * item.quantity,
    0
  );

  // Filter dishes
  const filteredDishes = dishes.filter(dish => {
    const matchesCategory =
      selectedCategory === null ||
      Number(dish.categoryId) === Number(selectedCategory);

    const matchesSearch =
      (dish.dishName || '')
        .toLowerCase()
        .includes(searchTerm.trim().toLowerCase());

    return matchesCategory && matchesSearch;
  });

  // Load categories and dishes
  useEffect(() => {
    async function loadCategories() {
      try {
        const data = await getCategories();
        setCategories(data.filter(category => category.isActive));
      } catch (err) {
        setCategoryError(err.message);
      } finally {
        setLoadingCategories(false);
      }
    }

    async function loadDishes() {
      try {
        const data = await getDishes();
        setDishes(data.filter(dish => dish.isAvailable));
      } catch (err) {
        setDishError(err.message);
      } finally {
        setLoadingDishes(false);
      }
    }

    loadCategories();
    loadDishes();
  }, []);

  // Load saved addresses
  useEffect(() => {
    async function loadAddresses() {
      if (
        !showCheckout ||
        orderType !== 'HOME_DELIVERY' ||
        !currentUser?.id
      ) {
        return;
      }

      setAddressLoading(true);
      setAddressError('');

      try {
        const data = await getCustomerAddresses(currentUser.id);
        setAddresses(data);

        const defaultAddress = data.find(address => address.isDefault);

        if (defaultAddress) {
          setSelectedAddressId(String(defaultAddress.addressId));
        } else if (data.length > 0) {
          setSelectedAddressId(String(data[0].addressId));
        } else {
          setSelectedAddressId('');
        }
      } catch (error) {
        setAddressError(error.message || 'Unable to load saved addresses.');
      } finally {
        setAddressLoading(false);
      }
    }

    loadAddresses();
  }, [showCheckout, orderType, currentUser]);

  // Load active delivery slots
  useEffect(() => {
    async function loadDeliverySlots() {
      if (!showCheckout || orderType !== 'HOME_DELIVERY') {
        return;
      }

      setSlotLoading(true);
      setSlotError('');

      try {
        const data = await getActiveDeliverySlots();

        const availableSlots = data.filter(
          slot => slot.isActive && slot.bookedOrders < slot.maxOrders
        );

        setDeliverySlots(availableSlots);
        setSelectedSlotId(
          availableSlots.length > 0 ? String(availableSlots[0].id) : ''
        );
      } catch (error) {
        setSlotError(error.message || 'Unable to load delivery slots.');
      } finally {
        setSlotLoading(false);
      }
    }

    loadDeliverySlots();
  }, [showCheckout, orderType]);

  // Payment and confirmation details
  const isHomeDelivery = placedOrder?.orderType === 'HOME_DELIVERY';

  const cashPaymentLabel = isHomeDelivery
    ? 'Cash on Delivery'
    : 'Cash on Pickup';

  const cashPaymentStatus = isHomeDelivery
    ? 'Pay on Delivery'
    : 'Pay on Pickup';

  return (
    <div className="app">
      {!showDashboard &&
        !showAdminDashboard &&
        !showDeliveryPartnerDashboard && (
          <header className="navbar">
            <a className="brand" href="#home" onClick={goToHome}>
              <span>
                Home<span className="brand-highlight">Bite</span>
              </span>
            </a>

            <nav className="nav-links">
              <a href="#home" onClick={goToHome}>Home</a>
              <a href="#categories" onClick={goToHome}>Categories</a>
              <a href="#dishes" onClick={goToHome}>Our Menu</a>
              <a href="#about" onClick={goToHome}>About Us</a>
            </nav>

            <div className="nav-actions">
              <button
                className="cart-button"
                onClick={() => {
                  setShowCart(true);
                  setShowProfile(false);
                  setShowRegister(false);
                  setShowLogin(false);
                  setSelectedDish(null);
                }}
              >
                Cart <span>{cartCount}</span>
              </button>

              {currentUser ? (
                <>
                  <button
                    className="login-button"
                    onClick={handleOpenProfile}
                  >
                    My Profile
                  </button>

                  <button
                    onClick={() => {
                      if (currentUser?.role === 'ADMIN') {
                        setShowAdminDashboard(true);
                        setShowDashboard(false);
                        setShowDeliveryPartnerDashboard(false);
                      } else if (currentUser?.role === 'DELIVERY_PARTNER') {
                        setShowAdminDashboard(false);
                        setShowDashboard(false);
                        setShowDeliveryPartnerDashboard(true);
                      } else {
                        setShowDashboard(true);
                        setShowAdminDashboard(false);
                        setShowDeliveryPartnerDashboard(false);
                      }
                    }}
                  >
                    My Dashboard
                  </button>
                </>
              ) : (
                <>
                  <button
                    className="login-button"
                    onClick={() => {
                      setShowCart(false);
                      setShowProfile(false);
                      setShowRegister(true);
                      setShowLogin(false);
                      setSelectedDish(null);
                    }}
                  >
                    Register
                  </button>

                  <button
                    className="login-button"
                    onClick={() => {
                      setShowCart(false);
                      setShowProfile(false);
                      setShowRegister(false);
                      setShowLogin(true);
                      setSelectedDish(null);
                    }}
                  >
                    Login
                  </button>
                </>
              )}
            </div>
          </header>
        )}

      {showLogin ? (
        <Login
          onRegisterClick={() => {
            setShowLogin(false);
            setShowRegister(true);
          }}
          onContinueClick={handleLoginContinue}
        />
      ) : showRegister ? (
        <Register
          onLoginClick={() => {
            setShowRegister(false);
            setShowLogin(true);
          }}
        />
      ) : showAdminDashboard ? (
        <AdminDashboard onLogout={handleLogout} />
      ) : showDeliveryPartnerDashboard ? (
        <DeliveryPartnerDashboard
          user={currentUser}
          onLogout={handleLogout}
        />
      ) : showDashboard ? (
        <CustomerDashboard
          user={currentUser}
          onOpenProfile={handleOpenProfile}
          onLogout={handleLogout}
          onBrowseMenu={goToHome}
        />
      ) : showProfile ? (
        <main className="profile-page">
          <div className="profile-card">
            <div className="profile-heading">
              <span className="eyebrow">YOUR ACCOUNT</span>
              <h1>My Profile</h1>
              <p>View and manage your personal information.</p>
            </div>

            {profileSuccess && (
              <p className="profile-success" role="status">
                {profileSuccess}
              </p>
            )}

            {profileError && (
              <p className="profile-error" role="alert">
                {profileError}
              </p>
            )}

            <div className="profile-form">
              <div className="profile-field">
                <label htmlFor="profile-name">Full Name</label>
                <input
                  id="profile-name"
                  type="text"
                  name="name"
                  value={profileData.name}
                  onChange={handleProfileChange}
                  disabled={!isEditingProfile || profileLoading}
                  required
                  maxLength={100}
                />
              </div>

              <div className="profile-field">
                <label htmlFor="profile-email">Email Address</label>
                <input
                  id="profile-email"
                  type="email"
                  name="email"
                  value={profileData.email}
                  onChange={handleProfileChange}
                  disabled={!isEditingProfile || profileLoading}
                  required
                  maxLength={120}
                />
              </div>

              <div className="profile-field">
                <label htmlFor="profile-phone">Phone Number</label>
                <input
                  id="profile-phone"
                  type="tel"
                  name="phone"
                  value={profileData.phone}
                  onChange={handleProfileChange}
                  disabled={!isEditingProfile || profileLoading}
                  required
                  maxLength={20}
                />
              </div>

              <div className="profile-actions">
                {!isEditingProfile ? (
                  <button
                    type="button"
                    className="checkout-button"
                    onClick={() => {
                      setProfileSuccess('');
                      setProfileError('');
                      setIsEditingProfile(true);
                    }}
                  >
                    Edit Profile
                  </button>
                ) : (
                  <>
                    <button
                      type="button"
                      className="checkout-button"
                      onClick={handleSaveProfile}
                      disabled={profileLoading}
                    >
                      {profileLoading ? 'Saving...' : 'Save Changes'}
                    </button>

                    <button
                      type="button"
                      className="continue-shopping"
                      disabled={profileLoading}
                      onClick={() => {
                        setProfileData({
                          name: currentUser?.name || '',
                          email: currentUser?.email || '',
                          phone: currentUser?.phone || ''
                        });

                        setProfileError('');
                        setProfileSuccess('');
                        setIsEditingProfile(false);
                      }}
                    >
                      Cancel
                    </button>
                  </>
                )}
              </div>
            </div>

            <button
              type="button"
              className="continue-shopping"
              onClick={() => {
                setShowProfile(false);
                setShowDashboard(currentUser?.role === 'CUSTOMER');
                setShowAdminDashboard(currentUser?.role === 'ADMIN');
                setShowDeliveryPartnerDashboard(currentUser?.role === 'DELIVERY_PARTNER');
              }}
            >
              Back to Dashboard
            </button>
          </div>
        </main>
      ) : pendingPayment ? (
        <main className="mock-payment-page">
          <section className="mock-payment-card">
            <span className="mock-payment-label">TEST PAYMENT</span>

            <h1>Complete Your Payment</h1>

            <p>
              This is a simulated payment screen for HomeBite development.
              No real money will be charged.
            </p>

            <div className="mock-payment-summary">
              <div className="mock-payment-row">
                <span>Order Type</span>
                <strong>{isHomeDelivery ? 'Home Delivery' : 'Self Pickup'}</strong>
              </div>

              {isHomeDelivery ? (
                <div className="mock-payment-detail">
                  <span>Delivery Address</span>
                  <p>
                    {(() => {
                      const address = addresses.find(
                        item =>
                          Number(item.addressId) ===
                          Number(placedOrder.deliveryAddressId)
                      );

                      return address
                        ? `${address.addressLine}, ${
                            address.landmark ? `${address.landmark}, ` : ''
                          }${address.city}, ${address.state} - ${address.postalCode}`
                        : 'Delivery address selected';
                    })()}
                  </p>
                </div>
              ) : (
                <div className="mock-payment-detail">
                  <span>Pickup Location</span>
                  <p>HomeBite Kitchen, NGO Colony, Ongole</p>
                </div>
              )}

              {isHomeDelivery && (
                <div className="mock-payment-row">
                  <span>Delivery Slot</span>
                  <strong>{placedOrder.preferredSlot || 'Selected delivery slot'}</strong>
                </div>
              )}

              <div className="mock-payment-breakdown">
                <div>
                  <span>Item Total</span>
                  <strong>₹{Number(placedOrder?.itemTotal || 0).toFixed(2)}</strong>
                </div>

                {isHomeDelivery && (
                  <div>
                    <span>Delivery Charge</span>
                    <strong>₹{Number(placedOrder?.deliveryCharge || 0).toFixed(2)}</strong>
                  </div>
                )}

                {Number(placedOrder?.discountAmount || 0) > 0 && (
                  <div>
                    <span>Discount</span>
                    <strong>-₹{Number(placedOrder.discountAmount).toFixed(2)}</strong>
                  </div>
                )}

                {Number(placedOrder?.deliveryTip || 0) > 0 && (
                  <div>
                    <span>Delivery Tip</span>
                    <strong>₹{Number(placedOrder.deliveryTip).toFixed(2)}</strong>
                  </div>
                )}
              </div>

              <div className="mock-payment-row">
                <span>Payment Reference</span>
                <strong>#{pendingPayment.id}</strong>
              </div>

              <div className="mock-payment-row">
                <span>Payment Method</span>
                <strong>{selectedUpiApp.replaceAll('_', ' ')}</strong>
              </div>

              <div className="mock-payment-total">
                <strong>Total to Pay</strong>
                <strong>₹{Number(pendingPayment.amount).toFixed(2)}</strong>
              </div>
            </div>

            <p className="mock-payment-instruction">Choose a test result</p>

            <button
              type="button"
              className="mock-payment-success-button"
              onClick={() => handleMockPayment(true)}
            >
              Simulate Successful Payment
            </button>

            <button
              type="button"
              className="mock-payment-failure-button"
              onClick={() => handleMockPayment(false)}
            >
              Simulate Failed Payment
            </button>

            <small>
              Testing only. No UPI app is opened. No real transaction occurs.
            </small>
          </section>
        </main>
      ) : placedOrder ? (
        <main className="order-confirmation-page">
          <div className="order-confirmation-card">
            <div className="confirmation-header">
              <div className="confirmation-success-icon">
                {paymentMethod === 'COD' || paymentResult?.paymentStatus === 'SUCCESS'
                  ? 'SUCCESS'
                  : paymentResult?.paymentStatus === 'FAILED'
                    ? 'FAILED'
                    : 'ORDER'}
              </div>

              <span className="confirmation-eyebrow">
                HOMEBITE ORDER CONFIRMATION
              </span>

              <h1>
                {paymentMethod === 'COD'
                  ? 'Your order is confirmed!'
                  : paymentResult?.paymentStatus === 'SUCCESS'
                    ? 'Payment successful!'
                    : paymentResult?.paymentStatus === 'FAILED'
                      ? 'Payment failed'
                      : 'Your order has been created'}
              </h1>

              <p>
                {paymentMethod === 'COD'
                  ? 'Thank you for choosing HomeBite. We are preparing your order.'
                  : paymentResult?.paymentStatus === 'SUCCESS'
                    ? 'Your payment has been recorded. Your order is awaiting kitchen acceptance.'
                    : paymentResult?.paymentStatus === 'FAILED'
                      ? 'Your payment could not be completed. Your order has not been paid.'
                      : 'Your order has been created. Complete the online payment to proceed.'}
              </p>
            </div>

            <div className="confirmation-order-number">
              <span>ORDER NUMBER</span>
              <strong>{placedOrder.orderNumber}</strong>
            </div>

            <div className="confirmation-summary">
              <h2>Order Summary</h2>

              <div className="confirmation-row">
                <span>Order Status</span>
                <strong>{placedOrder.status}</strong>
              </div>

              <div className="confirmation-row">
                <span>Order Type</span>
                <strong>{isHomeDelivery ? 'Home Delivery' : 'Self Pickup'}</strong>
              </div>

              <div className="confirmation-row">
                <span>Payment Method</span>
                <strong>
                  {paymentMethod === 'COD' ? cashPaymentLabel : 'Online Payment'}
                </strong>
              </div>

              <div className="confirmation-row">
                <span>Payment Status</span>
                <strong className="confirmation-payment-status">
                  {paymentMethod === 'COD'
                    ? cashPaymentStatus
                    : paymentResult?.paymentStatus || 'Pending'}
                </strong>
              </div>

              <div className="confirmation-divider"></div>

              <div className="confirmation-total">
                <span>Total Amount</span>
                <strong>₹{Number(placedOrder.totalAmount).toFixed(2)}</strong>
              </div>
            </div>

            <p className="confirmation-date">
              Ordered on{' '}
              {placedOrder.createdAt
                ? new Date(placedOrder.createdAt).toLocaleString('en-IN')
                : 'Just now'}
            </p>

            <div className="confirmation-actions">
              <button
                className="confirmation-primary-button"
                onClick={() => {
                  setPlacedOrder(null);
                  setShowDashboard(true);
                  setShowAdminDashboard(false);
                  setShowDeliveryPartnerDashboard(false);
                  setShowCheckout(false);
                  setShowCart(false);
                }}
              >
                View My Dashboard
              </button>

              <button
                className="confirmation-secondary-button"
                onClick={() => {
                  setPlacedOrder(null);
                  setPaymentResult(null);
                  goToHome();
                }}
              >
                Continue Shopping
              </button>
            </div>
          </div>
        </main>
      ) : showCheckout ? (
        <main className="checkout-page">
          <h1>Checkout</h1>
          <p>Review your order and choose your delivery option.</p>

          <div className="checkout-options">
            <h2>Choose Your Order Type</h2>
            <p>Select how you would like to receive your order.</p>

            <div className="payment-method-grid">
              <button
                type="button"
                className={`payment-method-card ${orderType === 'HOME_DELIVERY' ? 'selected' : ''}`}
                onClick={() => setOrderType('HOME_DELIVERY')}
              >
                <h3>Home Delivery</h3>
                <p>Get your food delivered to your address.</p>
                {orderType === 'HOME_DELIVERY' && <span className="payment-selected">Selected</span>}
              </button>

              <button
                type="button"
                className={`payment-method-card ${orderType === 'SELF_PICKUP' ? 'selected' : ''}`}
                onClick={() => setOrderType('SELF_PICKUP')}
              >
                <h3>Self Pickup</h3>
                <p>Collect your order directly from our kitchen.</p>
                {orderType === 'SELF_PICKUP' && <span className="payment-selected">Selected</span>}
              </button>
            </div>
          </div>

          <div className="checkout-options">
            <h2>Choose Payment Method</h2>

            <div className="payment-method-grid">
              <button
                type="button"
                className={`payment-method-card ${paymentMethod === 'ONLINE' ? 'selected' : ''}`}
                onClick={() => setPaymentMethod('ONLINE')}
              >
                <h3>Online Payment</h3>
                <p>Pay using UPI apps.</p>
                {paymentMethod === 'ONLINE' && <span className="payment-selected">Selected</span>}
              </button>

              <button
                type="button"
                className={`payment-method-card ${paymentMethod === 'COD' ? 'selected' : ''}`}
                onClick={() => setPaymentMethod('COD')}
              >
                <h3>{orderType === 'HOME_DELIVERY' ? 'Cash on Delivery' : 'Cash on Pickup'}</h3>
                <p>
                  {orderType === 'HOME_DELIVERY'
                    ? 'Pay when your order arrives.'
                    : 'Pay when you collect your order.'}
                </p>
                {paymentMethod === 'COD' && <span className="payment-selected">Selected</span>}
              </button>
            </div>

            {paymentMethod === 'ONLINE' && (
              <div className="upi-app-section">
                <h3>Choose Your UPI App</h3>

                <div className="upi-app-grid">
                  {[
                    { id: 'GOOGLE_PAY', name: 'Google Pay' },
                    { id: 'PHONEPE', name: 'PhonePe' },
                    { id: 'PAYTM', name: 'Paytm' }
                  ].map(app => (
                    <button
                      type="button"
                      key={app.id}
                      className={`upi-app-card ${selectedUpiApp === app.id ? 'selected' : ''}`}
                      onClick={() => setSelectedUpiApp(app.id)}
                    >
                      <strong>{app.name}</strong>
                      {selectedUpiApp === app.id && <small>Selected</small>}
                    </button>
                  ))}
                </div>
              </div>
            )}
          </div>

          {orderType === 'HOME_DELIVERY' && (
            <div className="checkout-address-section">
              <h2>Delivery Address</h2>

              {addressLoading && <p>Loading your saved addresses...</p>}
              {addressError && <p role="alert">{addressError}</p>}

              {!addressLoading && !addressError && addresses.length > 0 && (
                <div className="saved-address-list">
                  {addresses.map(address => (
                    <label
                      className={`saved-address-card ${selectedAddressId === String(address.addressId) ? 'selected' : ''}`}
                      key={address.addressId}
                    >
                      <input
                        type="radio"
                        name="deliveryAddress"
                        value={address.addressId}
                        checked={selectedAddressId === String(address.addressId)}
                        onChange={() => setSelectedAddressId(String(address.addressId))}
                      />
                      <div>
                        <strong>{address.addressLabel || 'Saved Address'}</strong>
                        <p>{address.recipientName} - {address.phone}</p>
                        <p>
                          {address.addressLine},{' '}
                          {address.landmark && `${address.landmark}, `}
                          {address.city}, {address.state} - {address.postalCode}
                        </p>
                      </div>
                    </label>
                  ))}
                </div>
              )}

              {!addressLoading && !addressError && addresses.length === 0 && (
                <p>You haven't saved any delivery addresses yet.</p>
              )}

              <button
                type="button"
                className="add-address-button"
                onClick={() => setShowAddressForm(true)}
              >
                Add New Address
              </button>

              {showAddressForm && (
                <form className="address-form" onSubmit={handleSaveAddress}>
                  <h3>Add New Address</h3>

                  <input
                    type="text"
                    placeholder="Address Label (Home, Work)"
                    value={newAddress.addressLabel}
                    onChange={event => setNewAddress({ ...newAddress, addressLabel: event.target.value })}
                  />

                  <input
                    type="text"
                    placeholder="Recipient Name"
                    required
                    value={newAddress.recipientName}
                    onChange={event => setNewAddress({ ...newAddress, recipientName: event.target.value })}
                  />

                  <input
                    type="tel"
                    placeholder="Phone Number"
                    required
                    value={newAddress.phone}
                    onChange={event => setNewAddress({ ...newAddress, phone: event.target.value })}
                  />

                  <textarea
                    placeholder="House No., Street, Area"
                    required
                    value={newAddress.addressLine}
                    onChange={event => setNewAddress({ ...newAddress, addressLine: event.target.value })}
                  />

                  <input
                    type="text"
                    placeholder="Landmark (Optional)"
                    value={newAddress.landmark}
                    onChange={event => setNewAddress({ ...newAddress, landmark: event.target.value })}
                  />

                  <input
                    type="text"
                    placeholder="City"
                    required
                    value={newAddress.city}
                    onChange={event => setNewAddress({ ...newAddress, city: event.target.value })}
                  />

                  <input
                    type="text"
                    placeholder="State"
                    required
                    value={newAddress.state}
                    onChange={event => setNewAddress({ ...newAddress, state: event.target.value })}
                  />

                  <input
                    type="text"
                    placeholder="Postal Code"
                    required
                    value={newAddress.postalCode}
                    onChange={event => setNewAddress({ ...newAddress, postalCode: event.target.value })}
                  />

                  <label className="default-address-option">
                    <input
                      type="checkbox"
                      checked={newAddress.isDefault}
                      onChange={event => setNewAddress({ ...newAddress, isDefault: event.target.checked })}
                    />
                    Set as default address
                  </label>

                  <div className="address-form-actions">
                    <button type="submit">Save Address</button>
                    <button type="button" onClick={() => setShowAddressForm(false)}>
                      Cancel
                    </button>
                  </div>
                </form>
              )}

              <div className="checkout-slot-section">
                <h2>Choose Delivery Slot</h2>

                {slotLoading && <p>Loading delivery slots...</p>}
                {slotError && <p role="alert">{slotError}</p>}

                {!slotLoading && !slotError && deliverySlots.length === 0 && (
                  <p>No delivery slots are currently available.</p>
                )}

                {!slotLoading && deliverySlots.map(slot => (
                  <label
                    className={`delivery-slot-card ${selectedSlotId === String(slot.id) ? 'selected' : ''}`}
                    key={slot.id}
                  >
                    <input
                      type="radio"
                      name="deliverySlot"
                      value={slot.id}
                      checked={selectedSlotId === String(slot.id)}
                      onChange={() => setSelectedSlotId(String(slot.id))}
                    />
                    <div>
                      <strong>{slot.slotName}</strong>
                      <p>{slot.startTime} – {slot.endTime}</p>
                      <small>{slot.maxOrders - slot.bookedOrders} spots remaining</small>
                    </div>
                  </label>
                ))}
              </div>
            </div>
          )}

          <div className="checkout-order-summary">
            <h2>Review Before Placing Order</h2>

            <p>
              <strong>Receiving Method:</strong>{' '}
              {orderType === 'HOME_DELIVERY' ? 'Home Delivery' : 'Self Pickup'}
            </p>

            {orderType === 'HOME_DELIVERY' && (
              <>
                <p>
                  <strong>Delivery Address:</strong>{' '}
                  {(() => {
                    const address = addresses.find(
                      item => String(item.addressId) === String(selectedAddressId)
                    );
                    return address ? `${address.addressLine}, ${address.city}` : 'Please select an address';
                  })()}
                </p>

                <p>
                  <strong>Delivery Slot:</strong>{' '}
                  {deliverySlots.find(slot => String(slot.id) === String(selectedSlotId))?.slotName || 'Please select a slot'}
                </p>
              </>
            )}

            {orderType === 'SELF_PICKUP' && (
              <p>
                <strong>Pickup Location:</strong> HomeBite Kitchen, NGO Colony, Ongole
              </p>
            )}

            <p>
              <strong>Payment Method:</strong>{' '}
              {paymentMethod === 'COD'
                ? orderType === 'HOME_DELIVERY' ? 'Cash on Delivery' : 'Cash on Pickup'
                : `Online Payment - ${selectedUpiApp.replaceAll('_', ' ')}`}
            </p>

            <p><strong>Items:</strong> {cartCount}</p>
            <p><strong>Item Subtotal:</strong> ₹{cartTotal.toFixed(2)}</p>
          </div>

          <div className="checkout-actions">
            <button
              type="button"
              onClick={() => {
                setShowCheckout(false);
                setShowCart(true);
              }}
            >
              Back to Cart
            </button>

            <button className="checkout-button" onClick={handlePlaceOrder}>
              Place Order
            </button>
          </div>
        </main>
      ) : showCart ? (
        <main className="cart-page">
          <div className="cart-heading">
            <span className="eyebrow">YOUR FOOD SELECTION</span>
            <h1>My Shopping Cart</h1>
            <p>Review your delicious choices before ordering.</p>
          </div>

          {cartError && <p className="cart-error" role="alert">{cartError}</p>}

          {cartItems.length === 0 ? (
            <div className="empty-cart">
              <h2>Your cart is empty!</h2>
              <p>Add some delicious homemade food to get started.</p>
              <button className="primary-button" onClick={goToHome}>Explore Menu</button>
            </div>
          ) : (
            <div className="cart-layout">
              <div className="cart-items">
                {cartItems.map(item => (
                  <div className="cart-item" key={item.dishId}>
                    <div className="cart-item-details">
                      <h3>{item.dishName}</h3>
                      <p>₹{item.price.toFixed(2)} per item</p>

                      <div className="quantity-controls">
                        <button onClick={() => decreaseQuantity(item.dishId)} aria-label="Decrease quantity">−</button>
                        <span>{item.quantity}</span>
                        <button onClick={() => increaseQuantity(item.dishId)} aria-label="Increase quantity">+</button>
                      </div>
                    </div>

                    <div className="cart-item-right">
                      <strong>₹{(item.price * item.quantity).toFixed(2)}</strong>
                      <button className="remove-button" onClick={() => removeItem(item.dishId)}>Remove</button>
                    </div>
                  </div>
                ))}
              </div>

              <aside className="cart-summary">
                <h2>Order Summary</h2>
                <div><span>Items ({cartCount})</span><strong>₹{cartTotal.toFixed(2)}</strong></div>
                <div><span>Delivery Fee</span><strong>Calculated at checkout</strong></div>
                <hr />
                <div className="cart-grand-total"><span>Subtotal</span><strong>₹{cartTotal.toFixed(2)}</strong></div>

                <button
                  className="checkout-button"
                  onClick={() => {
                    if (!currentUser) {
                      setShowLogin(true);
                      setShowCart(false);
                    } else {
                      setShowCheckout(true);
                      setShowCart(false);
                    }
                  }}
                >
                  Proceed to Checkout
                </button>

                <button className="continue-shopping" onClick={goToHome}>
                  Continue Shopping
                </button>
              </aside>
            </div>
          )}
        </main>
      ) : selectedDish ? (
        <main className="dish-details-page">
          <button
            type="button"
            className="back-to-menu-button"
            onClick={() => setSelectedDish(null)}
          >
            Back to Menu
          </button>

          <div className="dish-details-card">
            <div className="dish-details-image">
              {selectedDish.imageUrl ? (
                <img src={selectedDish.imageUrl} alt={selectedDish.dishName} />
              ) : (
                <span className="no-image-text">Food photograph unavailable</span>
              )}
            </div>

            <div className="dish-details-info">
              <span className="eyebrow">FROM OUR HOME KITCHEN</span>
              <h1>{selectedDish.dishName}</h1>
              <p>{selectedDish.description || 'Freshly prepared with care.'}</p>
              <h2>₹{Number(selectedDish.price).toFixed(2)}</h2>

              <p>
                <strong>Food Type:</strong>{' '}
                {selectedDish.foodType === 'NON_VEG' ? 'Non-Vegetarian' : selectedDish.foodType === 'VEG' ? 'Vegetarian' : 'Egg'}
              </p>

              <p><strong>Preparation Time:</strong> {selectedDish.preparationTime} minutes</p>
              <p><strong>Preparation:</strong> {selectedDish.preparationType ? selectedDish.preparationType.replaceAll('_', ' ') : 'Made to Order'}</p>

              <button
                type="button"
                className="checkout-button"
                onClick={() => {
                  handleAddToCart(selectedDish);
                  setSelectedDish(null);
                }}
              >
                Add to Cart
              </button>
            </div>
          </div>
        </main>
      ) : (
        <main>
          <section className="hero" id="home">
            <div className="hero-content">
              <span className="eyebrow">Made with love, served with care</span>

              <h1>
                Homemade food,<br />
                made <span>with love.</span>
              </h1>

              <p>
                Enjoy fresh, delicious home-cooked meals prepared with care.
                Your favourite homemade food is just a few clicks away.
              </p>

              <a className="primary-button" href="#dishes">
                Explore Our Menu
              </a>

              <div className="hero-note">
                <span>Freshly prepared</span>
                <span>Homemade goodness</span>
              </div>
            </div>

            <div className="hero-visual">
              <div className="food-circle">
                <img
                  src="https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=1000&auto=format&fit=crop&q=85"
                  alt="Fresh Indian homemade food"
                  onError={event => {
                    event.currentTarget.style.display = 'none';
                  }}
                />
              </div>

              <div className="floating-card">
                <div>
                  <strong>Homemade goodness</strong>
                  <small>Freshly prepared every day</small>
                </div>
              </div>
            </div>
          </section>

          <section className="categories section" id="categories">
            <div className="section-heading">
              <div>
                <span className="eyebrow">WHAT ARE YOU CRAVING?</span>
                <h2>Explore Categories</h2>
              </div>
              <p>Something delicious for every craving.</p>
            </div>

            {loadingCategories && <p>Loading categories...</p>}
            {categoryError && <p>Unable to load categories: {categoryError}</p>}

            {!loadingCategories && !categoryError && categories.length === 0 && (
              <p>No active categories available.</p>
            )}

            {!loadingCategories && !categoryError && categories.length > 0 && (
              <div className="category-grid">
                <button
                  className={`category-card ${selectedCategory === null ? 'active' : ''}`}
                  onClick={() => setSelectedCategory(null)}
                >
                  <strong>All</strong>
                </button>

                {categories.map(category => (
                  <button
                    className={`category-card ${selectedCategory === category.categoryId ? 'active' : ''}`}
                    key={category.categoryId}
                    onClick={() => setSelectedCategory(category.categoryId)}
                  >
                    <span className="category-image">
                      {category.imageUrl ? (
                        <img src={category.imageUrl} alt={category.categoryName} />
                      ) : (
                        <span className="no-image-text">Photo unavailable</span>
                      )}
                    </span>
                    <strong>{category.categoryName}</strong>
                  </button>
                ))}
              </div>
            )}
          </section>

          <section className="dishes section" id="dishes">
            <div className="section-heading">
              <div>
                <span className="eyebrow">FROM OUR HOME KITCHEN</span>
                <h2>Today's Specials</h2>
              </div>
              <span className="view-all">Fresh from our kitchen</span>
            </div>

            <div className="dish-search-container">
              <input
                type="search"
                className="dish-search-input"
                placeholder="Search for your favourite dishes..."
                value={searchTerm}
                onChange={event => setSearchTerm(event.target.value)}
                aria-label="Search dishes by name"
              />

              {(searchTerm || selectedCategory !== null) && (
                <button
                  type="button"
                  className="clear-search-button"
                  onClick={() => {
                    setSearchTerm('');
                    setSelectedCategory(null);
                  }}
                >
                  Clear Filters
                </button>
              )}
            </div>

            {!loadingDishes && !dishError && (
              <p className="dish-count">
                Showing {filteredDishes.length} {filteredDishes.length === 1 ? 'dish' : 'dishes'}
              </p>
            )}

            {loadingDishes && <p>Loading dishes...</p>}
            {dishError && <p>Unable to load dishes: {dishError}</p>}
            {!loadingDishes && !dishError && dishes.length === 0 && <p>No available dishes right now.</p>}

            {!loadingDishes && !dishError && dishes.length > 0 && (
              filteredDishes.length > 0 ? (
                <div className="dish-grid">
                  {filteredDishes.map(dish => (
                    <article className="dish-card" key={dish.dishId}>
                      <div className="dish-image">
                        <span className={`dish-tag ${dish.foodType === 'VEG' ? 'veg-tag' : dish.foodType === 'NON_VEG' ? 'non-veg-tag' : 'egg-tag'}`}>
                          <span className="food-type-dot"></span>
                          {dish.foodType === 'VEG' ? 'VEG' : dish.foodType === 'NON_VEG' ? 'NON-VEG' : 'EGG'}
                        </span>

                        {dish.imageUrl ? (
                          <img src={dish.imageUrl} alt={dish.dishName} className="dish-photo" />
                        ) : (
                          <span className="no-image-text">Food photograph unavailable</span>
                        )}
                      </div>

                      <div className="dish-info">
                        <h3>{dish.dishName}</h3>
                        <p>{dish.description}</p>

                        <button
                          type="button"
                          className="view-details-button"
                          onClick={() => setSelectedDish(dish)}
                        >
                          View Details
                        </button>

                        <div className="dish-bottom">
                          <strong>₹{Number(dish.price).toFixed(2)}</strong>
                          <button onClick={() => handleAddToCart(dish)} aria-label={`Add ${dish.dishName} to cart`}>
                            Add to Cart
                          </button>
                        </div>

                        <small className="preparation-time">
                          {dish.preparationTime} minutes
                        </small>
                      </div>
                    </article>
                  ))}
                </div>
              ) : (
                <div className="empty-menu-message">
                  <h3>No dishes found</h3>
                  <p>Try another search or select a different category.</p>
                  <button
                    type="button"
                    className="primary-button"
                    onClick={() => {
                      setSearchTerm('');
                      setSelectedCategory(null);
                    }}
                  >
                    View All Dishes
                  </button>
                </div>
              )
            )}
          </section>

          <section className="about-banner" id="about">
            <div>
              <span className="eyebrow">A LITTLE TASTE OF HOME</span>
              <h2>Good food brings people together.</h2>
              <p>
                Prepared in our home kitchen, with the care and warmth
                of homemade cooking.
              </p>
            </div>
          </section>
        </main>
      )}

      {showDashboard &&
        !showAdminDashboard &&
        !showDeliveryPartnerDashboard && (
          <footer className="footer">
            <a className="brand" href="#home" onClick={goToHome}>
              <span>
                Home<span className="brand-highlight">Bite</span>
              </span>
            </a>

            <p>Homemade happiness, delivered to your doorstep.</p>
            <small>© 2026 HomeBite. All rights reserved.</small>
          </footer>
        )}
    </div>
  );
}

export default App;
