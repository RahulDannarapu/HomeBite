
import { useEffect, useState } from 'react';
import './AdminDashboard.css';

import {
  getCategories,
  addCategory,
  updateCategory,
  deleteCategory,
  getDishes,
  addDish,
  updateDish,
  deleteDish,
  getAllOrders,
  getOrderItems,
  updateOrderStatus,
  getAllUsers,
  getAllDeliveryAssignments,
  createDeliveryAssignment,
  registerDeliveryPartner
} from '../services/api';

function AdminDashboard({ onLogout }) {
  const [activeSection, setActiveSection] = useState('overview');

  // CATEGORY STATES
  const [categories, setCategories] = useState([]);
  const [categoryLoading, setCategoryLoading] = useState(true);
  const [categoryFormOpen, setCategoryFormOpen] = useState(false);
  const [editingCategoryId, setEditingCategoryId] = useState(null);

  const [categoryForm, setCategoryForm] = useState({
    categoryName: '',
    description: '',
    imageUrl: '',
    isActive: true
  });

  // DISH STATES
  const [dishes, setDishes] = useState([]);
  const [dishLoading, setDishLoading] = useState(true);
  const [dishFormOpen, setDishFormOpen] = useState(false);
  const [editingDishId, setEditingDishId] = useState(null);

  const [dishForm, setDishForm] = useState({
    categoryId: '',
    dishName: '',
    description: '',
    price: '',
    imageUrl: '',
    foodType: 'VEG',
    preparationType: 'MADE_TO_ORDER',
    availableQuantity: '',
    preparationTime: 30,
    isAvailable: true
  });

  // ORDER STATES
  const [orders, setOrders] = useState([]);
  const [orderLoading, setOrderLoading] = useState(false);
  const [selectedOrder, setSelectedOrder] = useState(null);
  const [orderItems, setOrderItems] = useState([]);
  const [orderItemsLoading, setOrderItemsLoading] = useState(false);

  // DAILY REPORT DATE
  const [reportDate, setReportDate] = useState(() => {
    const today = new Date();
    const year = today.getFullYear();
    const month = String(today.getMonth() + 1).padStart(2, '0');
    const day = String(today.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  });

  // DELIVERY PARTNER STATES
  const [deliveryPartners, setDeliveryPartners] = useState([]);
  const [partnerAssignments, setPartnerAssignments] = useState([]);
  const [partnerLoading, setPartnerLoading] = useState(false);
  const [assigningOrder, setAssigningOrder] = useState(null);
  const [selectedPartnerId, setSelectedPartnerId] = useState('');

  // DELIVERY PARTNER REGISTRATION
  const [partnerForm, setPartnerForm] = useState({
    name: '',
    email: '',
    phone: '',
    password: ''
  });

  const [partnerFormOpen, setPartnerFormOpen] = useState(false);

  // COMMON STATES
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const [actionLoading, setActionLoading] = useState(false);

  // LOAD CATEGORIES
  async function loadCategories() {
    try {
      setCategoryLoading(true);
      const data = await getCategories();
      setCategories(data);
    } catch (err) {
      setError(err.message || 'Unable to load categories.');
    } finally {
      setCategoryLoading(false);
    }
  }

  // LOAD DISHES
  async function loadDishes() {
    try {
      setDishLoading(true);
      const data = await getDishes();
      setDishes(data);
    } catch (err) {
      setError(err.message || 'Unable to load dishes.');
    } finally {
      setDishLoading(false);
    }
  }

  // LOAD ORDERS WITH ITEM IMAGES
  async function loadOrders() {
    try {
      setOrderLoading(true);
      setError('');

      const [ordersData, dishesData] = await Promise.all([
        getAllOrders(),
        getDishes()
      ]);

      const ordersWithItems = await Promise.all(
        ordersData.map(async (order) => {
          try {
            const items = await getOrderItems(order.id);

            const previewItems = (Array.isArray(items) ? items : []).map(
              (item) => {
                const dish = dishesData.find(
                  (d) => Number(d.dishId) === Number(item.dishId)
                );

                return {
                  ...item,
                  imageUrl: dish?.imageUrl || '',
                  dishName:
                    item.dishName || dish?.dishName || 'Unknown Dish'
                };
              }
            );

            return {
              ...order,
              previewItems
            };
          } catch (err) {
            console.error(
              `Unable to load items for order ${order.id}:`,
              err
            );

            return {
              ...order,
              previewItems: []
            };
          }
        })
      );

      const sortedOrders = [...ordersWithItems].sort(
        (a, b) =>
          new Date(b.createdAt || 0) - new Date(a.createdAt || 0)
      );

      setOrders(sortedOrders);
    } catch (err) {
      setError(err.message || 'Unable to load orders.');
    } finally {
      setOrderLoading(false);
    }
  }

  // LOAD DELIVERY PARTNERS AND THEIR ASSIGNMENTS
  async function loadDeliveryPartners() {
    try {
      setPartnerLoading(true);
      setError('');

      const [users, assignments] = await Promise.all([
        getAllUsers(),
        getAllDeliveryAssignments()
      ]);

      setDeliveryPartners(
        users.filter(
          (user) => user.role === 'DELIVERY_PARTNER'
        )
      );

      setPartnerAssignments(
        Array.isArray(assignments) ? assignments : []
      );
    } catch (err) {
      console.error('Error loading delivery partners:', err);
      setError(err.message || 'Unable to load delivery partners.');
    } finally {
      setPartnerLoading(false);
    }
  }

  // INITIAL DATA LOADING
  useEffect(() => {
    loadCategories();
    loadDishes();
    loadOrders();
  }, []);

  // NAVIGATION
  function changeSection(section) {
    setActiveSection(section);
    setError('');
    setSuccess('');

    if (section === 'orders') {
      loadOrders();
    }

    if (section === 'delivery-partners') {
      loadDeliveryPartners();
    }
  }

  // CATEGORY FORM HANDLERS
  function handleCategoryChange(event) {
    const { name, value, type, checked } = event.target;

    setCategoryForm((previous) => ({
      ...previous,
      [name]: type === 'checkbox' ? checked : value
    }));
  }

  function openAddCategory() {
    setEditingCategoryId(null);

    setCategoryForm({
      categoryName: '',
      description: '',
      imageUrl: '',
      isActive: true
    });

    setError('');
    setSuccess('');
    setCategoryFormOpen(true);
  }

  function openEditCategory(category) {
    setEditingCategoryId(category.categoryId);

    setCategoryForm({
      categoryName: category.categoryName || '',
      description: category.description || '',
      imageUrl: category.imageUrl || '',
      isActive: category.isActive ?? true
    });

    setError('');
    setSuccess('');
    setCategoryFormOpen(true);
  }

  async function handleCategorySubmit(event) {
    event.preventDefault();

    try {
      setError('');
      setSuccess('');

      if (editingCategoryId !== null) {
        await updateCategory(editingCategoryId, categoryForm);
        setSuccess('Category updated successfully.');
      } else {
        await addCategory(categoryForm);
        setSuccess('Category added successfully.');
      }

      setCategoryFormOpen(false);
      setEditingCategoryId(null);

      await loadCategories();
      await loadDishes();
    } catch (err) {
      setError(err.message || 'Unable to save category.');
    }
  }

  async function handleDeleteCategory(categoryId) {
    if (!window.confirm('Are you sure you want to delete this category?')) {
      return;
    }

    try {
      setError('');
      setSuccess('');

      await deleteCategory(categoryId);

      setSuccess('Category deleted successfully.');

      await loadCategories();
      await loadDishes();
    } catch (err) {
      setError(err.message || 'Unable to delete category.');
    }
  }

  // DISH FORM HANDLERS
  function handleDishChange(event) {
    const { name, value, type, checked } = event.target;

    setDishForm((previous) => ({
      ...previous,
      [name]: type === 'checkbox' ? checked : value
    }));
  }

  function openAddDish() {
    setEditingDishId(null);

    setDishForm({
      categoryId: '',
      dishName: '',
      description: '',
      price: '',
      imageUrl: '',
      foodType: 'VEG',
      preparationType: 'MADE_TO_ORDER',
      availableQuantity: '',
      preparationTime: 30,
      isAvailable: true
    });

    setError('');
    setSuccess('');
    setDishFormOpen(true);
  }

  function openEditDish(dish) {
    setEditingDishId(dish.dishId);

    setDishForm({
      categoryId: String(dish.categoryId),
      dishName: dish.dishName || '',
      description: dish.description || '',
      price: String(dish.price ?? ''),
      imageUrl: dish.imageUrl || '',
      foodType: dish.foodType || 'VEG',
      preparationType: dish.preparationType || 'MADE_TO_ORDER',
      availableQuantity: dish.availableQuantity ?? '',
      preparationTime: dish.preparationTime ?? 30,
      isAvailable: dish.isAvailable ?? true
    });

    setError('');
    setSuccess('');
    setDishFormOpen(true);
  }

  async function handleDishSubmit(event) {
    event.preventDefault();

    const dishData = {
      ...dishForm,
      categoryId: Number(dishForm.categoryId),
      price: Number(dishForm.price),
      availableQuantity:
        dishForm.availableQuantity === ''
          ? null
          : Number(dishForm.availableQuantity),
      preparationTime: Number(dishForm.preparationTime)
    };

    try {
      setError('');
      setSuccess('');

      if (editingDishId !== null) {
        await updateDish(editingDishId, dishData);
        setSuccess('Dish updated successfully.');
      } else {
        await addDish(dishData);
        setSuccess('Dish added successfully.');
      }

      setDishFormOpen(false);
      setEditingDishId(null);

      await loadDishes();
    } catch (err) {
      setError(err.message || 'Unable to save dish.');
    }
  }

  async function handleDeleteDish(dishId) {
    if (!window.confirm('Are you sure you want to delete this dish?')) {
      return;
    }

    try {
      setError('');
      setSuccess('');

      await deleteDish(dishId);

      setSuccess('Dish deleted successfully.');

      await loadDishes();
    } catch (err) {
      setError(err.message || 'Unable to delete dish.');
    }
  }

  function getCategoryName(categoryId) {
    const category = categories.find(
      (item) => item.categoryId === categoryId
    );

    return category ? category.categoryName : 'Unknown Category';
  }

  // VIEW ORDER DETAILS
  async function handleViewOrder(order) {
    setSelectedOrder(order);
    setOrderItems([]);
    setOrderItemsLoading(true);
    setError('');
    setSuccess('');

    try {
      const data = await getOrderItems(order.id);
      setOrderItems(data);
    } catch (err) {
      setError(err.message || 'Unable to load order items.');
    } finally {
      setOrderItemsLoading(false);
    }
  }

  // CLOSE ORDER DETAILS
  function closeOrderDetails() {
    setSelectedOrder(null);
    setOrderItems([]);
  }

  // UPDATE ORDER STATUS
  async function handleOrderStatusChange(orderId, status) {
    const confirmation = window.confirm(
      `Are you sure you want to change this order status to ${status.replaceAll('_', ' ')}?`
    );

    if (!confirmation) {
      return;
    }

    try {
      setActionLoading(true);
      setError('');
      setSuccess('');

      await updateOrderStatus(orderId, status);

      setSuccess(
        `Order status updated to ${status.replaceAll('_', ' ')}.`
      );

      await loadOrders();

      if (selectedOrder?.id === orderId) {
        const updatedOrders = await getAllOrders();

        const refreshedOrder = updatedOrders.find(
          (order) => order.id === orderId
        );

        if (refreshedOrder) {
          setSelectedOrder(refreshedOrder);
        }
      }
    } catch (err) {
      setError(err.message || 'Unable to update order status.');
    } finally {
      setActionLoading(false);
    }
  }

  // REGISTER DELIVERY PARTNER
  function handlePartnerFormChange(event) {
    const { name, value } = event.target;

    setPartnerForm((previous) => ({
      ...previous,
      [name]: value
    }));
  }

  async function handleRegisterPartner(event) {
    event.preventDefault();

    try {
      setError('');
      setSuccess('');
      setActionLoading(true);

      await registerDeliveryPartner(partnerForm);

      setSuccess('Delivery partner registered successfully.');

      setPartnerForm({
        name: '',
        email: '',
        phone: '',
        password: ''
      });

      setPartnerFormOpen(false);

      await loadDeliveryPartners();
    } catch (err) {
      setError(err.message || 'Unable to register delivery partner.');
    } finally {
      setActionLoading(false);
    }
  }

  // LOAD ACTIVE DELIVERY PARTNERS FOR ASSIGNMENT
  async function openAssignment(order) {
    try {
      setAssigningOrder(order);
      setSelectedPartnerId('');
      setPartnerLoading(true);
      setError('');
      setSuccess('');

      const users = await getAllUsers();

      const activePartners = users.filter(
        (user) =>
          user.role === 'DELIVERY_PARTNER' &&
          user.status === 'ACTIVE'
      );

      setDeliveryPartners(activePartners);
    } catch (err) {
      setError(err.message || 'Unable to load delivery partners.');
      setAssigningOrder(null);
    } finally {
      setPartnerLoading(false);
    }
  }

  // ASSIGN DELIVERY PARTNER
  async function handleAssignPartner(event) {
    event.preventDefault();

    if (!assigningOrder || !selectedPartnerId) {
      setError('Please select a delivery partner.');
      return;
    }

    try {
      setActionLoading(true);
      setError('');
      setSuccess('');

      await createDeliveryAssignment({
        orderId: assigningOrder.id,
        deliveryPartnerId: Number(selectedPartnerId),
        rejectionReason: null
      });

      setSuccess(
        `Delivery partner assigned to order ${assigningOrder.orderNumber}.`
      );

      setAssigningOrder(null);
      setSelectedPartnerId('');

      await loadOrders();

      if (activeSection === 'delivery-partners') {
        await loadDeliveryPartners();
      }
    } catch (err) {
      setError(err.message || 'Unable to assign delivery partner.');
    } finally {
      setActionLoading(false);
    }
  }

  // NEXT VALID ORDER STATUS
  function getNextOrderStatus(order) {
    if (order.status === 'ACCEPTED') {
      return 'PREPARING';
    }

    if (order.status === 'PREPARING') {
      return order.orderType === 'SELF_PICKUP'
        ? 'READY_FOR_PICKUP'
        : 'OUT_FOR_DELIVERY';
    }

    if (
      order.status === 'READY_FOR_PICKUP' ||
      order.status === 'OUT_FOR_DELIVERY'
    ) {
      return 'DELIVERED';
    }

    return null;
  }

  // COMMON FORMATTERS
  function formatDate(dateValue) {
    if (!dateValue) return 'Not available';

    return new Date(dateValue).toLocaleString('en-IN');
  }

  function formatAmount(amount) {
    return Number(amount || 0).toFixed(2);
  }

  // DELIVERY PARTNER MONITORING HELPERS
  function getPartnerAssignments(partnerId) {
    return partnerAssignments.filter(
      (assignment) =>
        Number(assignment.deliveryPartnerId) === Number(partnerId)
    );
  }

  function getActiveAssignments(partnerId) {
    const activeStatuses = ['ASSIGNED', 'ACCEPTED', 'PICKED_UP'];

    return getPartnerAssignments(partnerId).filter(
      (assignment) =>
        activeStatuses.includes(assignment.assignmentStatus)
    );
  }

  function getPartnerConnectionStatus(partner) {
    if (!partner.lastSeenAt) {
      return 'OFFLINE';
    }

    const lastSeenTime = new Date(partner.lastSeenAt).getTime();

    if (Number.isNaN(lastSeenTime)) {
      return 'OFFLINE';
    }

    const secondsSinceLogin =
      (Date.now() - lastSeenTime) / 1000;

    return secondsSinceLogin <= 90 ? 'ONLINE' : 'OFFLINE';
  }

  // DAILY SALES AND ORDER REPORT
  function getLocalDateKey(dateValue) {
    if (!dateValue) return '';

    const date = new Date(dateValue);

    if (Number.isNaN(date.getTime())) return '';

    const year = date.getFullYear();
    const month = String(date.getMonth() + 1).padStart(2, '0');
    const day = String(date.getDate()).padStart(2, '0');

    return `${year}-${month}-${day}`;
  }

  const reportOrders = orders.filter(
    (order) => getLocalDateKey(order.createdAt) === reportDate
  );

  const reportOrderAmount = reportOrders
    .filter(
      (order) => !['CANCELLED', 'REJECTED'].includes(order.status)
    )
    .reduce(
      (total, order) => total + Number(order.totalAmount || 0),
      0
    );

  const reportDeliveredOrders = reportOrders.filter(
    (order) => order.status === 'DELIVERED'
  );

  const reportDeliveredAmount = reportDeliveredOrders.reduce(
    (total, order) => total + Number(order.totalAmount || 0),
    0
  );

  // COMPONENT UI
  return (
    <div className="admin-dashboard">

      {/* SIDEBAR */}
      <aside className="admin-sidebar">
        <div className="admin-brand">
          <div className="admin-brand-icon">H</div>
          <div>
            <h2>HomeBite</h2>
            <span>Kitchen Admin</span>
          </div>
        </div>

        <p className="sidebar-label">MAIN MENU</p>

        <nav className="admin-sidebar-nav">
          <button
            type="button"
            className={activeSection === 'overview' ? 'active' : ''}
            onClick={() => changeSection('overview')}
          >
            <span>▦</span> Dashboard
          </button>

          <button
            type="button"
            className={activeSection === 'orders' ? 'active' : ''}
            onClick={() => changeSection('orders')}
          >
            <span>▤</span> Orders
            <small>
              {orders.filter((order) => order.status === 'PENDING').length}
            </small>
          </button>

          <button
            type="button"
            className={activeSection === 'categories' ? 'active' : ''}
            onClick={() => changeSection('categories')}
          >
            <span>▧</span> Categories
          </button>

          <button
            type="button"
            className={activeSection === 'dishes' ? 'active' : ''}
            onClick={() => changeSection('dishes')}
          >
            <span>♨</span> Menu / Dishes
          </button>

          <button
            type="button"
            className={activeSection === 'delivery-partners' ? 'active' : ''}
            onClick={() => changeSection('delivery-partners')}
          >
            <span>🚴</span> Delivery Partners
          </button>
        </nav>

        <div className="sidebar-bottom">
          <p>HOME KITCHEN MANAGEMENT</p>
          <span>HomeBite Admin Panel</span>
        </div>
      </aside>

      {/* MAIN CONTENT */}
      <main className="admin-main">

        {/* TOP BAR */}
        <header className="admin-topbar">
          <div>
            <span className="topbar-label">HOME / ADMIN</span>
            <h2>
              {activeSection === 'overview' && 'Dashboard'}
              {activeSection === 'orders' && 'Orders'}
              {activeSection === 'categories' && 'Categories'}
              {activeSection === 'dishes' && 'Menu Management'}
              {activeSection === 'delivery-partners' && 'Delivery Partners'}
            </h2>
          </div>

          <div className="admin-topbar-actions">
            <div className="admin-profile">
              <div className="admin-profile-avatar">A</div>
              <div>
                <strong>Administrator</strong>
                <span>HomeBite Kitchen</span>
              </div>
            </div>

            <button
              type="button"
              className="admin-logout-button"
              onClick={onLogout}
            >
              Logout
            </button>
          </div>
        </header>

        <div className="admin-content">
          {success && <p className="admin-success">{success}</p>}
          {error && <p className="admin-error">{error}</p>}

          {/* DELIVERY PARTNERS */}
          {activeSection === 'delivery-partners' && (
            <section className="admin-section">

              {/* REGISTRATION FORM */}
              <h2>Register Delivery Partner</h2>
              <p>Create a separate login account for a delivery partner.</p>

              <form onSubmit={handleRegisterPartner}>
                <div className="form-group">
                  <label>Full Name</label>
                  <input
                    type="text"
                    name="name"
                    value={partnerForm.name}
                    onChange={handlePartnerFormChange}
                    placeholder="Enter full name"
                    required
                  />
                </div>

                <div className="form-group">
                  <label>Email</label>
                  <input
                    type="email"
                    name="email"
                    value={partnerForm.email}
                    onChange={handlePartnerFormChange}
                    placeholder="Enter email"
                    required
                  />
                </div>

                <div className="form-group">
                  <label>Phone Number</label>
                  <input
                    type="tel"
                    name="phone"
                    value={partnerForm.phone}
                    onChange={handlePartnerFormChange}
                    placeholder="Enter phone number"
                    required
                  />
                </div>

                <div className="form-group">
                  <label>Password</label>
                  <input
                    type="password"
                    name="password"
                    value={partnerForm.password}
                    onChange={handlePartnerFormChange}
                    placeholder="Create login password"
                    minLength={8}
                    required
                  />
                </div>

                <button type="submit" disabled={actionLoading}>
                  {actionLoading
                    ? 'Registering...'
                    : 'Register Delivery Partner'}
                </button>
              </form>

              {/* REGISTERED DELIVERY PARTNERS */}
              <div className="registered-partners-section">
                <div className="admin-section-heading">
                  <div>
                    <h2>Registered Delivery Partners</h2>
                    <p>Monitor partner accounts and delivery assignments.</p>
                  </div>

                  <button
                    type="button"
                    onClick={loadDeliveryPartners}
                    disabled={partnerLoading}
                  >
                    {partnerLoading ? 'Refreshing...' : 'Refresh'}
                  </button>
                </div>

                {partnerLoading ? (
                  <p>Loading delivery partners...</p>
                ) : deliveryPartners.length === 0 ? (
                  <p>No registered delivery partners found.</p>
                ) : (
                  <div className="delivery-partner-list">
                    {deliveryPartners.map((partner) => {
                      const activeAssignments =
                        getActiveAssignments(partner.id);

                      const connectionStatus =
                        getPartnerConnectionStatus(partner);

                      const workloadStatus =
                        activeAssignments.length > 0
                          ? 'BUSY'
                          : 'AVAILABLE';

                      return (
                        <div
                          className="delivery-partner-card"
                          key={partner.id}
                        >
                          <div className="delivery-partner-card-header">
                            <div>
                              <h3>{partner.name}</h3>
                              <p>Partner ID: {partner.id}</p>
                            </div>

                            <span
                              className={`partner-account-status ${
                                String(partner.status || '').toLowerCase()
                              }`}
                            >
                              {partner.status || 'UNKNOWN'}
                            </span>
                          </div>

                          <div className="delivery-partner-details">
                            <p>
                              <strong>Email:</strong>{' '}
                              {partner.email || 'Not available'}
                            </p>

                            <p>
                              <strong>Phone:</strong>{' '}
                              {partner.phone || 'Not available'}
                            </p>

                            <p>
                              <strong>Last Login:</strong>{' '}
                              {formatDate(partner.lastSeenAt)}
                            </p>
                          </div>

                          <div className="partner-monitoring-status">
                            <div>
                              <strong>Connection</strong>
                              <span
                                className={`partner-connection-status ${
                                  connectionStatus.toLowerCase()
                                }`}
                              >
                                {connectionStatus}
                              </span>
                            </div>

                            <div>
                              <strong>Workload</strong>
                              <span
                                className={`partner-workload-status ${
                                  workloadStatus.toLowerCase()
                                }`}
                              >
                                {workloadStatus}
                              </span>
                            </div>

                            <div>
                              <strong>Active Deliveries</strong>
                              <span>
                                {activeAssignments.length}
                              </span>
                            </div>
                          </div>

                          <div className="partner-active-deliveries">
                            <h4>Active Deliveries</h4>

                            {activeAssignments.length === 0 ? (
                              <p>No active deliveries assigned.</p>
                            ) : (
                              activeAssignments.map((assignment) => (
                                <div
                                  className="partner-assignment-item"
                                  key={assignment.id}
                                >
                                  <span>
                                    Order #{assignment.orderId}
                                  </span>

                                  <strong>
                                    {assignment.assignmentStatus?.replaceAll(
                                      '_',
                                      ' '
                                    )}
                                  </strong>
                                </div>
                              ))
                            )}
                          </div>
                        </div>
                      );
                    })}
                  </div>
                )}
              </div>
            </section>
          )}

          {/* ADMIN OVERVIEW */}
          {activeSection === 'overview' && (
            <section className="admin-overview">
              <h2>Dashboard Overview</h2>
              <p>Here's a quick summary of your kitchen.</p>

              {/* DAILY SALES REPORT */}
              <div className="daily-report">
                <div className="daily-report-header">
                  <div>
                    <h3>Daily Sales Report</h3>
                    <p>
                      Select a date to view order and sales calculations.
                    </p>
                  </div>

                  <div className="report-date-selector">
                    <label htmlFor="reportDate">Select Date</label>
                    <input
                      id="reportDate"
                      type="date"
                      value={reportDate}
                      onChange={(event) =>
                        setReportDate(event.target.value)
                      }
                    />
                  </div>
                </div>

                <div className="daily-report-cards">
                  <div className="daily-report-card">
                    <span>Total Orders</span>
                    <h2>{reportOrders.length}</h2>
                    <small>Orders placed on selected date</small>
                  </div>

                  <div className="daily-report-card">
                    <span>Order Amount</span>
                    <h2>₹{formatAmount(reportOrderAmount)}</h2>
                    <small>
                      Excluding cancelled and rejected orders
                    </small>
                  </div>

                  <div className="daily-report-card">
                    <span>Delivered Orders</span>
                    <h2>{reportDeliveredOrders.length}</h2>
                    <small>Successfully delivered</small>
                  </div>

                  <div className="daily-report-card">
                    <span>Delivered Amount</span>
                    <h2>₹{formatAmount(reportDeliveredAmount)}</h2>
                    <small>Value of delivered orders</small>
                  </div>
                </div>

                <div className="daily-report-table">
                  <h4>Orders on Selected Date</h4>

                  {reportOrders.length === 0 ? (
                    <p>No orders found for this date.</p>
                  ) : (
                    <div className="report-table-scroll">
                      <table>
                        <thead>
                          <tr>
                            <th>Order Number</th>
                            <th>Time</th>
                            <th>Order Type</th>
                            <th>Status</th>
                            <th>Amount</th>
                          </tr>
                        </thead>

                        <tbody>
                          {reportOrders.map((order) => (
                            <tr key={order.id}>
                              <td>
                                {order.orderNumber || `#${order.id}`}
                              </td>
                              <td>
                                {order.createdAt
                                  ? new Date(
                                      order.createdAt
                                    ).toLocaleTimeString('en-IN')
                                  : 'Not available'}
                              </td>
                              <td>
                                {order.orderType?.replaceAll('_', ' ')}
                              </td>
                              <td>
                                {order.status?.replaceAll('_', ' ')}
                              </td>
                              <td>
                                ₹{formatAmount(order.totalAmount)}
                              </td>
                            </tr>
                          ))}
                        </tbody>
                      </table>
                    </div>
                  )}
                </div>
              </div>

              {/* OVERVIEW CARDS */}
              <div className="overview-cards">
                <div className="overview-card">
                  <h3>Total Categories</h3>
                  <p>{categories.length}</p>
                </div>

                <div className="overview-card">
                  <h3>Total Dishes</h3>
                  <p>{dishes.length}</p>
                </div>

                <div className="overview-card">
                  <h3>Available Dishes</h3>
                  <p>
                    {dishes.filter((dish) => dish.isAvailable).length}
                  </p>
                </div>

                <div className="overview-card">
                  <h3>Unavailable Dishes</h3>
                  <p>
                    {dishes.filter((dish) => !dish.isAvailable).length}
                  </p>
                </div>

                <div className="overview-card">
                  <h3>Total Orders</h3>
                  <p>{orders.length}</p>
                </div>

                <div className="overview-card">
                  <h3>Pending Orders</h3>
                  <p>
                    {orders.filter(
                      (order) => order.status === 'PENDING'
                    ).length}
                  </p>
                </div>
              </div>

              {/* QUICK ACTIONS */}
              <div className="overview-actions">
                <button
                  type="button"
                  onClick={() => changeSection('categories')}
                >
                  Manage Categories
                </button>

                <button
                  type="button"
                  onClick={() => changeSection('dishes')}
                >
                  Manage Dishes
                </button>

                <button
                  type="button"
                  onClick={() => changeSection('orders')}
                >
                  Manage Orders
                </button>
              </div>
            </section>
          )}

          {/* CATEGORY MANAGEMENT */}
          {activeSection === 'categories' && (
            <section className="category-management">
              <h2>Category Management</h2>

              <button type="button" onClick={openAddCategory}>
                + Add Category
              </button>

              {categoryFormOpen && (
                <form onSubmit={handleCategorySubmit}>
                  <h3>
                    {editingCategoryId !== null
                      ? 'Edit Category'
                      : 'Add New Category'}
                  </h3>

                  <label htmlFor="categoryName">Category Name *</label>
                  <input
                    id="categoryName"
                    name="categoryName"
                    value={categoryForm.categoryName}
                    onChange={handleCategoryChange}
                    maxLength={100}
                    required
                  />

                  <label htmlFor="categoryDescription">
                    Description
                  </label>
                  <textarea
                    id="categoryDescription"
                    name="description"
                    value={categoryForm.description}
                    onChange={handleCategoryChange}
                    maxLength={255}
                  />

                  <label htmlFor="categoryImageUrl">Image URL</label>
                  <input
                    id="categoryImageUrl"
                    type="url"
                    name="imageUrl"
                    value={categoryForm.imageUrl}
                    onChange={handleCategoryChange}
                    maxLength={500}
                  />

                  <label>
                    <input
                      type="checkbox"
                      name="isActive"
                      checked={categoryForm.isActive}
                      onChange={handleCategoryChange}
                    />
                    Active
                  </label>

                  <button type="submit">
                    {editingCategoryId !== null
                      ? 'Update Category'
                      : 'Save Category'}
                  </button>

                  <button
                    type="button"
                    onClick={() => setCategoryFormOpen(false)}
                  >
                    Cancel
                  </button>
                </form>
              )}

              <h3>Existing Categories</h3>

              {categoryLoading ? (
                <p>Loading categories...</p>
              ) : categories.length === 0 ? (
                <p>No categories found.</p>
              ) : (
                categories.map((category) => (
                  <div
                    className="category-card"
                    key={category.categoryId}
                  >
                    <div className="category-card-image">
                      {category.imageUrl ? (
                        <img
                          src={category.imageUrl}
                          alt={category.categoryName}
                        />
                      ) : (
                        <span>🍽️</span>
                      )}
                    </div>

                    <div className="category-card-content">
                      <h4>{category.categoryName}</h4>

                      <p>
                        {category.description ||
                          'No description available'}
                      </p>

                      <span
                        className={`category-status ${
                          category.isActive ? 'active' : 'inactive'
                        }`}
                      >
                        {category.isActive ? 'Active' : 'Inactive'}
                      </span>

                      <div className="category-card-actions">
                        <button
                          type="button"
                          onClick={() => openEditCategory(category)}
                        >
                          Edit
                        </button>

                        <button
                          type="button"
                          onClick={() =>
                            handleDeleteCategory(category.categoryId)
                          }
                        >
                          Delete
                        </button>
                      </div>
                    </div>
                  </div>
                ))
              )}
            </section>
          )}

          {/* DISH MANAGEMENT */}
          {activeSection === 'dishes' && (
            <section className="dish-management">
              <h2>Dish Management</h2>

              <button type="button" onClick={openAddDish}>
                + Add Dish
              </button>

              {dishFormOpen && (
                <form onSubmit={handleDishSubmit}>
                  <h3>
                    {editingDishId !== null
                      ? 'Edit Dish'
                      : 'Add New Dish'}
                  </h3>

                  <label htmlFor="dishCategory">Category *</label>
                  <select
                    id="dishCategory"
                    name="categoryId"
                    value={dishForm.categoryId}
                    onChange={handleDishChange}
                    required
                  >
                    <option value="">Select Category</option>

                    {categories
                      .filter((category) => category.isActive)
                      .map((category) => (
                        <option
                          key={category.categoryId}
                          value={category.categoryId}
                        >
                          {category.categoryName}
                        </option>
                      ))}
                  </select>

                  <label htmlFor="dishName">Dish Name *</label>
                  <input
                    id="dishName"
                    name="dishName"
                    value={dishForm.dishName}
                    onChange={handleDishChange}
                    maxLength={150}
                    required
                  />

                  <label htmlFor="dishDescription">Description</label>
                  <textarea
                    id="dishDescription"
                    name="description"
                    value={dishForm.description}
                    onChange={handleDishChange}
                  />

                  <label htmlFor="dishPrice">Price (₹) *</label>
                  <input
                    id="dishPrice"
                    type="number"
                    name="price"
                    value={dishForm.price}
                    onChange={handleDishChange}
                    min="0.01"
                    step="0.01"
                    required
                  />

                  <label htmlFor="dishImageUrl">Image URL</label>
                  <input
                    id="dishImageUrl"
                    type="url"
                    name="imageUrl"
                    value={dishForm.imageUrl}
                    onChange={handleDishChange}
                    maxLength={500}
                  />

                  <label htmlFor="foodType">Food Type *</label>
                  <select
                    id="foodType"
                    name="foodType"
                    value={dishForm.foodType}
                    onChange={handleDishChange}
                    required
                  >
                    <option value="VEG">VEG</option>
                    <option value="NON_VEG">NON_VEG</option>
                  </select>

                  <label htmlFor="preparationType">
                    Preparation Type
                  </label>
                  <select
                    id="preparationType"
                    name="preparationType"
                    value={dishForm.preparationType}
                    onChange={handleDishChange}
                  >
                    <option value="MADE_TO_ORDER">
                      MADE_TO_ORDER
                    </option>
                    <option value="READY_TO_SERVE">
                      READY_TO_SERVE
                    </option>
                  </select>

                  <label htmlFor="availableQuantity">
                    Available Quantity
                  </label>
                  <input
                    id="availableQuantity"
                    type="number"
                    name="availableQuantity"
                    value={dishForm.availableQuantity}
                    onChange={handleDishChange}
                    min="0"
                  />

                  <label htmlFor="preparationTime">
                    Preparation Time (minutes)
                  </label>
                  <input
                    id="preparationTime"
                    type="number"
                    name="preparationTime"
                    value={dishForm.preparationTime}
                    onChange={handleDishChange}
                    min="1"
                    required
                  />

                  <label>
                    <input
                      type="checkbox"
                      name="isAvailable"
                      checked={dishForm.isAvailable}
                      onChange={handleDishChange}
                    />
                    Available
                  </label>

                  <button type="submit">
                    {editingDishId !== null
                      ? 'Update Dish'
                      : 'Save Dish'}
                  </button>

                  <button
                    type="button"
                    onClick={() => setDishFormOpen(false)}
                  >
                    Cancel
                  </button>
                </form>
              )}

              <h3>Existing Dishes</h3>

              {dishLoading ? (
                <p>Loading dishes...</p>
              ) : dishes.length === 0 ? (
                <p>No dishes found.</p>
              ) : (
                dishes.map((dish) => (
                  <div className="dish-card" key={dish.dishId}>
                    <div className="dish-card-image">
                      {dish.imageUrl ? (
                        <img
                          src={dish.imageUrl}
                          alt={dish.dishName}
                        />
                      ) : (
                        <span>🍽️</span>
                      )}
                    </div>

                    <div className="dish-card-content">
                      <div className="dish-card-heading">
                        <h4>{dish.dishName}</h4>

                        <span
                          className={`food-type ${
                            dish.foodType === 'VEG'
                              ? 'veg'
                              : 'non-veg'
                          }`}
                        >
                          {dish.foodType === 'VEG'
                            ? '🟢 VEG'
                            : '🔴 NON-VEG'}
                        </span>
                      </div>

                      <p className="dish-category">
                        {getCategoryName(dish.categoryId)}
                      </p>

                      <p className="dish-description">
                        {dish.description || 'No description available'}
                      </p>

                      <div className="dish-card-details">
                        <strong>₹{dish.price}</strong>
                        <span>{dish.preparationTime} min</span>
                        <span>
                          Qty: {dish.availableQuantity ?? 'Not specified'}
                        </span>
                      </div>

                      <span
                        className={`dish-status ${
                          dish.isAvailable ? 'available' : 'unavailable'
                        }`}
                      >
                        {dish.isAvailable ? 'Available' : 'Unavailable'}
                      </span>

                      <div className="dish-card-actions">
                        <button
                          type="button"
                          onClick={() => openEditDish(dish)}
                        >
                          Edit
                        </button>

                        <button
                          type="button"
                          onClick={() => handleDeleteDish(dish.dishId)}
                        >
                          Delete
                        </button>
                      </div>
                    </div>
                  </div>
                ))
              )}
            </section>
          )}

          {/* ORDERS MANAGEMENT */}
          {activeSection === 'orders' && (
            <section className="admin-orders">
              <div className="admin-section-heading">
                <div>
                  <h2>Orders Management</h2>
                  <p>View and manage customer orders.</p>
                </div>

                <button
                  type="button"
                  onClick={loadOrders}
                  disabled={orderLoading}
                >
                  {orderLoading ? 'Refreshing...' : 'Refresh Orders'}
                </button>
              </div>

              <div className="overview-cards">
                <div className="overview-card">
                  <h3>Total Orders</h3>
                  <p>{orders.length}</p>
                </div>

                <div className="overview-card">
                  <h3>Pending</h3>
                  <p>
                    {orders.filter(
                      (order) => order.status === 'PENDING'
                    ).length}
                  </p>
                </div>

                <div className="overview-card">
                  <h3>Preparing</h3>
                  <p>
                    {orders.filter(
                      (order) => order.status === 'PREPARING'
                    ).length}
                  </p>
                </div>

                <div className="overview-card">
                  <h3>Delivered</h3>
                  <p>
                    {orders.filter(
                      (order) => order.status === 'DELIVERED'
                    ).length}
                  </p>
                </div>
              </div>

              {orderLoading ? (
                <p>Loading orders...</p>
              ) : orders.length === 0 ? (
                <p>No orders found.</p>
              ) : (
                <div className="admin-order-list">
                  {orders.map((order) => {
                    const nextStatus = getNextOrderStatus(order);

                    return (
                      <div className="admin-order-card" key={order.id}>
                        <div className="admin-order-header">
                          <div>
                            <h3>
                              {order.orderNumber || `Order #${order.id}`}
                            </h3>
                            <p>{formatDate(order.createdAt)}</p>
                          </div>

                          <span
                            className={`order-status ${String(
                              order.status || ''
                            ).toLowerCase()}`}
                          >
                            {order.status?.replaceAll('_', ' ')}
                          </span>
                        </div>

                        <div className="admin-order-items-preview">
                          <h4>Ordered Items</h4>

                          {order.previewItems?.length > 0 ? (
                            order.previewItems.map((item) => (
                              <div
                                className="admin-order-item"
                                key={item.id}
                              >
                                {item.imageUrl ? (
                                  <img
                                    src={item.imageUrl}
                                    alt={item.dishName}
                                    className="admin-order-item-image"
                                  />
                                ) : (
                                  <div className="admin-order-item-placeholder">
                                    🍽️
                                  </div>
                                )}

                                <div className="admin-order-item-details">
                                  <h5>{item.dishName}</h5>
                                  <p>Quantity: {item.quantity}</p>
                                  <p>
                                    Unit Price: ₹
                                    {formatAmount(item.unitPrice)}
                                  </p>

                                  {item.customizationDetails && (
                                    <p>
                                      Customization:{' '}
                                      {item.customizationDetails}
                                    </p>
                                  )}
                                </div>

                                <strong className="admin-order-item-total">
                                  ₹{formatAmount(item.itemTotal)}
                                </strong>
                              </div>
                            ))
                          ) : (
                            <p>No item details available.</p>
                          )}
                        </div>

                        <div className="admin-order-actions">
                          <button
                            type="button"
                            onClick={() => handleViewOrder(order)}
                          >
                            View Details
                          </button>

                          {order.status === 'PENDING' && (
                            <>
                              <button
                                type="button"
                                disabled={actionLoading}
                                onClick={() =>
                                  handleOrderStatusChange(
                                    order.id,
                                    'ACCEPTED'
                                  )
                                }
                              >
                                Accept
                              </button>

                              <button
                                type="button"
                                disabled={actionLoading}
                                onClick={() =>
                                  handleOrderStatusChange(
                                    order.id,
                                    'REJECTED'
                                  )
                                }
                              >
                                Reject
                              </button>
                            </>
                          )}

                          {nextStatus && (
                            <button
                              type="button"
                              disabled={actionLoading}
                              onClick={() =>
                                handleOrderStatusChange(
                                  order.id,
                                  nextStatus
                                )
                              }
                            >
                              {nextStatus.replaceAll('_', ' ')}
                            </button>
                          )}

                          {order.orderType === 'HOME_DELIVERY' &&
                            !order.deliveryPartnerId &&
                            ![
                              'PENDING',
                              'REJECTED',
                              'CANCELLED',
                              'DELIVERED'
                            ].includes(order.status) && (
                              <button
                                type="button"
                                onClick={() => openAssignment(order)}
                              >
                                Assign Delivery Partner
                              </button>
                            )}
                        </div>
                      </div>
                    );
                  })}
                </div>
              )}
            </section>
          )}
        </div>
      </main>

      {/* ORDER DETAILS MODAL */}
      {selectedOrder && (
        <div className="admin-modal-overlay">
          <div className="admin-modal">
            <div className="admin-modal-header">
              <h2>
                Order Details -{' '}
                {selectedOrder.orderNumber || `#${selectedOrder.id}`}
              </h2>

              <button type="button" onClick={closeOrderDetails}>
                Close
              </button>
            </div>

            <div className="admin-order-details">
              <p>
                <strong>Order Status:</strong>{' '}
                {selectedOrder.status?.replaceAll('_', ' ')}
              </p>

              <p>
                <strong>Customer ID:</strong> {selectedOrder.customerId}
              </p>

              <p>
                <strong>Order Type:</strong>{' '}
                {selectedOrder.orderType?.replaceAll('_', ' ')}
              </p>

              <p>
                <strong>Item Total:</strong> ₹
                {formatAmount(selectedOrder.itemTotal)}
              </p>

              <p>
                <strong>Delivery Charge:</strong> ₹
                {formatAmount(selectedOrder.deliveryCharge)}
              </p>

              <p>
                <strong>Discount:</strong> ₹
                {formatAmount(selectedOrder.discountAmount)}
              </p>

              <p>
                <strong>Delivery Tip:</strong> ₹
                {formatAmount(selectedOrder.deliveryTip)}
              </p>

              <p>
                <strong>Total Amount:</strong> ₹
                {formatAmount(selectedOrder.totalAmount)}
              </p>

              <p>
                <strong>Created:</strong>{' '}
                {formatDate(selectedOrder.createdAt)}
              </p>

              {selectedOrder.deliveryPartnerId && (
                <p>
                  <strong>Delivery Partner ID:</strong>{' '}
                  {selectedOrder.deliveryPartnerId}
                </p>
              )}

              {selectedOrder.deliveryInstructions && (
                <p>
                  <strong>Delivery Instructions:</strong>{' '}
                  {selectedOrder.deliveryInstructions}
                </p>
              )}
            </div>

            <h3>Ordered Items</h3>

            {orderItemsLoading ? (
              <p>Loading order items...</p>
            ) : orderItems.length === 0 ? (
              <p>No order items found.</p>
            ) : (
              <div className="admin-order-items">
                {orderItems.map((item, index) => (
                  <div
                    className="admin-order-item"
                    key={item.id || item.orderItemId || index}
                  >
                    <h4>
                      {item.dishName ||
                        item.itemName ||
                        item.name ||
                        `Item ${index + 1}`}
                    </h4>

                    <p>Quantity: {item.quantity ?? 'N/A'}</p>

                    <p>
                      Unit Price: ₹
                      {formatAmount(item.unitPrice ?? item.price)}
                    </p>

                    <p>
                      Subtotal: ₹
                      {formatAmount(
                        item.subtotal ??
                          item.totalPrice ??
                          Number(item.unitPrice ?? item.price ?? 0) *
                            Number(item.quantity ?? 0)
                      )}
                    </p>

                    {item.specialInstructions && (
                      <p>
                        Instructions: {item.specialInstructions}
                      </p>
                    )}
                  </div>
                ))}
              </div>
            )}
          </div>
        </div>
      )}

      {/* DELIVERY PARTNER ASSIGNMENT MODAL */}
      {assigningOrder && (
        <div className="admin-modal-overlay">
          <div className="admin-modal">
            <div className="admin-modal-header">
              <h2>Assign Delivery Partner</h2>

              <button
                type="button"
                onClick={() => setAssigningOrder(null)}
              >
                Close
              </button>
            </div>

            <p>
              <strong>Order:</strong>{' '}
              {assigningOrder.orderNumber || `#${assigningOrder.id}`}
            </p>

            {partnerLoading ? (
              <p>Loading active delivery partners...</p>
            ) : deliveryPartners.length === 0 ? (
              <p>
                No active delivery partners found. Register a delivery
                partner and make sure their account status is ACTIVE.
              </p>
            ) : (
              <form onSubmit={handleAssignPartner}>
                <label htmlFor="deliveryPartner">
                  Select Delivery Partner *
                </label>

                <select
                  id="deliveryPartner"
                  value={selectedPartnerId}
                  onChange={(event) =>
                    setSelectedPartnerId(event.target.value)
                  }
                  required
                >
                  <option value="">Choose a delivery partner</option>

                  {deliveryPartners.map((partner) => (
                    <option key={partner.id} value={partner.id}>
                      {partner.name} - {partner.phone || partner.email}
                    </option>
                  ))}
                </select>

                <button
                  type="submit"
                  disabled={actionLoading || !selectedPartnerId}
                >
                  {actionLoading ? 'Assigning...' : 'Confirm Assignment'}
                </button>

                <button
                  type="button"
                  onClick={() => setAssigningOrder(null)}
                  disabled={actionLoading}
                >
                  Cancel
                </button>
              </form>
            )}
          </div>
        </div>
      )}
    </div>
  );
}

export default AdminDashboard;
