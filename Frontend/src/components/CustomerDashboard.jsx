
import { useState } from 'react';
import {
  getCustomerOrders,
  getOrderItems,
  cancelOrder,
  getOrderTracking
} from '../services/api';
import './CustomerDashboard.css';

function CustomerDashboard({ user, onLogout, onBrowseMenu, onOpenProfile }) {
  const [showOrders, setShowOrders] = useState(false);
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const [errorMessage, setErrorMessage] = useState('');

  const [selectedOrder, setSelectedOrder] = useState(null);
  const [orderItems, setOrderItems] = useState([]);
  const [itemsLoading, setItemsLoading] = useState(false);

  const [trackingRecords, setTrackingRecords] = useState([]);
  const [trackingLoading, setTrackingLoading] = useState(false);
  const [trackingError, setTrackingError] = useState('');
  const [trackingOrder, setTrackingOrder] = useState(null);

  const [activeOrderView, setActiveOrderView] = useState(null);

  async function handleMyOrders() {
    setShowOrders(true);
    setActiveOrderView(null);
    setLoading(true);
    setErrorMessage('');

    try {
      if (!user?.id) {
        throw new Error('Customer ID is missing. Please log in again.');
      }
      const data = await getCustomerOrders(user.id);
      setOrders(data);
    } catch (error) {
      setErrorMessage(error.message || 'Unable to load your orders.');
    } finally {
      setLoading(false);
    }
  }

  async function handleViewDetails(order) {
    setSelectedOrder(order);
    setOrderItems([]);
    setActiveOrderView('details');
    setItemsLoading(true);
    setErrorMessage('');

    try {
      const data = await getOrderItems(order.id);
      setOrderItems(data);
    } catch (error) {
      setErrorMessage(error.message || 'Unable to load order details.');
    } finally {
      setItemsLoading(false);
    }
  }

  async function handleCancelOrder(order) {
    const confirmed = window.confirm(
      `Are you sure you want to cancel order ${order.orderNumber}?`
    );
    if (!confirmed) return;

    setErrorMessage('');

    try {
      const updatedOrder = await cancelOrder(order.id, user.id);
      setOrders(currentOrders =>
        currentOrders.map(existingOrder =>
          existingOrder.id === updatedOrder.id ? updatedOrder : existingOrder
        )
      );

      if (selectedOrder?.id === updatedOrder.id) {
        setSelectedOrder(updatedOrder);
      }
      alert('Order cancelled successfully!');
    } catch (error) {
      setErrorMessage(error.message || 'Unable to cancel order.');
    }
  }

  async function handleViewTracking(order) {
    setTrackingOrder(order);
    setTrackingRecords([]);
    setTrackingError('');
    setTrackingLoading(true);
    setActiveOrderView('tracking');

    try {
      const data = await getOrderTracking(order.id);
      setTrackingRecords(data);
    } catch (error) {
      setTrackingError(error.message || 'Unable to load delivery tracking.');
    } finally {
      setTrackingLoading(false);
    }
  }

  function handleBackToOrders() {
    setActiveOrderView(null);
    setSelectedOrder(null);
    setOrderItems([]);
    setTrackingOrder(null);
    setTrackingRecords([]);
    setTrackingError('');
    setErrorMessage('');
  }

  function formatDate(date) {
    if (!date) return 'Date unavailable';
    return new Date(date).toLocaleString('en-IN', {
      dateStyle: 'medium',
      timeStyle: 'short'
    });
  }

  return (
    <div className="customer-dashboard">
      <header className="dashboard-header">
        <div className="dashboard-brand">
          <div className="brand-mark">H</div>
          <div>
            <h1>HomeBite</h1>
            <p>Homemade happiness, delivered.</p>
          </div>
        </div>

        <button onClick={onLogout} className="dashboard-logout">
          <span>↪</span> Logout
        </button>
      </header>

      <main className="dashboard-content">
        {!showOrders ? (
          <>
            <section className="dashboard-welcome">
              <div className="welcome-copy">
                <span className="welcome-tag">FRESH FROM OUR KITCHEN</span>
                <h2>
                  Welcome, {user?.name || 'HomeBite Customer'}!
                </h2>
                <p>
                  Good food brings people together. Discover delicious
                  homemade meals prepared with care.
                </p>
                <button
                  type="button"
                  className="welcome-menu-button"
                  onClick={onBrowseMenu}
                >
                  Explore Our Menu <span>→</span>
                </button>
              </div>

              <div className="welcome-image">
                <img
                  src="https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=1000&auto=format&fit=crop&q=85"
                  alt="Freshly prepared delicious food"
                />
                <div className="image-caption">
                  <span>Made fresh, served with love</span>
                </div>
              </div>
            </section>

            <section className="dashboard-section-heading">
              <div>
                <span className="section-eyebrow">YOUR HOME BITE EXPERIENCE</span>
                <h2>What would you like to do?</h2>
                <p>Everything you need, just a click away.</p>
              </div>
            </section>

            <section className="dashboard-cards">
              <button
                type="button"
                className="dashboard-card dashboard-card-button menu-card"
                onClick={onBrowseMenu}
              >
                <div className="dashboard-card-image">
                  <img
                    src="https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQeZww1lMEfYNwDf9-UFmrJbWRLF9GcijiGYe31iHNwsg&s=10"
                    alt="Browse Menu"
                  />
                  <span className="card-image-label">Fresh & Delicious</span>
                </div>
                <div className="dashboard-card-body">
                  <div className="card-heading-row">
                    <h3>Browse Menu</h3>
                    <span className="card-arrow">→</span>
                  </div>
                  <p>Explore our homemade dishes and discover your next favourite meal.</p>
                </div>
              </button>

              <button
                type="button"
                className="dashboard-card dashboard-card-button"
                onClick={handleMyOrders}
              >
                <div className="dashboard-icon orders-icon">
                  <span>▤</span>
                </div>
                <div className="dashboard-card-body">
                  <div className="card-heading-row">
                    <h3>My Orders</h3>
                    <span className="card-arrow">→</span>
                  </div>
                  <p>Check your previous orders, view details and track deliveries.</p>
                </div>
              </button>

              <button
                type="button"
                className="dashboard-card dashboard-card-button"
                onClick={onOpenProfile}
              >
                <div className="dashboard-icon profile-icon">
                  <span>♙</span>
                </div>
                <div className="dashboard-card-body">
                  <div className="card-heading-row">
                    <h3>My Profile</h3>
                    <span className="card-arrow">→</span>
                  </div>
                  <p>Manage your personal information and account details.</p>
                </div>
              </button>
            </section>

            <section className="dashboard-bottom-note">
              <span>♥</span>
              <p>Thank you for supporting homemade food and local kitchens.</p>
            </section>
          </>
        ) : (
          <section className="my-orders-section">
            {activeOrderView === null && (
              <>
                <button type="button" className="back-button" onClick={() => setShowOrders(false)}>
                  ← Back to Dashboard
                </button>

                <h2>My Orders</h2>

                {loading && <p>Loading your orders...</p>}
                {errorMessage && <p role="alert">{errorMessage}</p>}

                {!loading && !errorMessage && orders.length === 0 && (
                  <p>You haven't placed any orders yet.</p>
                )}

                {!loading && !errorMessage && orders.length > 0 && (
                  <div className="my-orders-list">
                    {orders.map(order => (
                      <article className="my-order-card" key={order.id}>
                        <h3>Order #{order.orderNumber}</h3>
                        <p><strong>Status:</strong> {order.status}</p>
                        <p><strong>Order Type:</strong> {order.orderType}</p>
                        <p>
                          <strong>Total Amount:</strong> ₹
                          {Number(order.totalAmount || 0).toFixed(2)}
                        </p>
                        <p><strong>Ordered On:</strong> {formatDate(order.createdAt)}</p>

                        {order.preferredSlot && (
                          <p><strong>Preferred Slot:</strong> {order.preferredSlot}</p>
                        )}

                        <button type="button" className="view-order-button" onClick={() => handleViewDetails(order)}>
                          View Details →
                        </button>

                        {(order.status === 'PENDING' || order.status === 'ACCEPTED') && (
                          <button type="button" className="cancel-order-button" onClick={() => handleCancelOrder(order)}>
                            Cancel Order
                          </button>
                        )}

                        {order.orderType === 'HOME_DELIVERY' && (
                          <button type="button" className="track-order-button" onClick={() => handleViewTracking(order)}>
                            Track Order →
                          </button>
                        )}
                      </article>
                    ))}
                  </div>
                )}
              </>
            )}

            {activeOrderView === 'details' && selectedOrder && (
              <div className="order-details-section">
                <button type="button" onClick={handleBackToOrders}>← Back to My Orders</button>
                <h2>Order Details</h2>
                <h3>Order #{selectedOrder.orderNumber}</h3>
                <p><strong>Status:</strong> {selectedOrder.status}</p>
                <p><strong>Order Type:</strong> {selectedOrder.orderType}</p>
                <h3>Ordered Items</h3>

                {itemsLoading ? (
                  <p>Loading order items...</p>
                ) : errorMessage ? (
                  <p role="alert">{errorMessage}</p>
                ) : orderItems.length === 0 ? (
                  <p>No order items found.</p>
                ) : (
                  orderItems.map(item => (
                    <div key={item.id}>
                      <p><strong>{item.dishName}</strong></p>
                      <p>Quantity: {item.quantity}</p>
                      <p>Unit Price: ₹{Number(item.unitPrice || 0).toFixed(2)}</p>
                      <p>Item Total: ₹{Number(item.itemTotal || 0).toFixed(2)}</p>
                      {item.customizationDetails && (
                        <p>Customization: {item.customizationDetails}</p>
                      )}
                    </div>
                  ))
                )}

                <p><strong>Order Total:</strong> ₹{Number(selectedOrder.totalAmount || 0).toFixed(2)}</p>
              </div>
            )}

            {activeOrderView === 'tracking' && trackingOrder && (
              <div className="order-tracking-section">
                <button type="button" onClick={handleBackToOrders}>← Back to My Orders</button>
                <h2>Track Your Order</h2>
                <h3>Order #{trackingOrder.orderNumber}</h3>
                <p><strong>Order Status:</strong> {trackingOrder.status}</p>

                {trackingLoading && <p>Loading tracking details...</p>}
                {trackingError && <p role="alert">{trackingError}</p>}

                {!trackingLoading && !trackingError && trackingRecords.length === 0 && (
                  <p>No delivery tracking updates available yet.</p>
                )}

                {!trackingLoading && !trackingError && trackingRecords.length > 0 && (
                  <div className="tracking-timeline">
                    {[...trackingRecords]
                      .sort((a, b) => new Date(a.recordedAt) - new Date(b.recordedAt))
                      .map(record => (
                        <div className="tracking-item" key={record.id}>
                          <h4>{record.deliveryStatus.replaceAll('_', ' ')}</h4>
                          <p>{formatDate(record.recordedAt)}</p>
                          <small>Location: {record.latitude}, {record.longitude}</small>
                        </div>
                      ))}
                  </div>
                )}
              </div>
            )}
          </section>
        )}
      </main>
    </div>
  );
}

export default CustomerDashboard;
