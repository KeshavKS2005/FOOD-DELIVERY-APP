import React, { useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import emptyOrdersImg from "../../assets/empty-orders.png";
import "./DeliveryDashboard.css";

function DeliveryDashboard() {
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(true);
  const navigate = useNavigate();

  const fetchOrders = async () => {
    const token = localStorage.getItem("deliveryToken");
    if (!token) {
      navigate("/delivery/login");
      return;
    }
    try {
      const res = await fetch("http://localhost:8080/delivery/orders/active", {
        headers: { Authorization: `Bearer ${token}` }
      });
      const data = await res.json();
      if (res.ok) {
        setOrders(data);
      } else {
        console.error(data);
      }
    } catch (err) {
      console.error("Fetch delivery orders error:", err);
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchOrders();
    const interval = setInterval(fetchOrders, 5000);
    return () => clearInterval(interval);
  }, [navigate]);

  const updateStatus = async (orderId, status) => {
    const token = localStorage.getItem("deliveryToken");
    try {
      const res = await fetch(
        `http://localhost:8080/delivery/orders/${orderId}/status`,
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
            Authorization: `Bearer ${token}`
          },
          body: JSON.stringify({ status })
        }
      );
      const data = await res.json();
      if (res.ok) {
        fetchOrders(); // Refresh orders after successful update
      } else {
        alert(data.msg || "Failed to update status");
      }
    } catch (err) {
      console.error("Update delivery status error:", err);
    }
  };

  const rejectOrder = async (orderId) => {
    const token = localStorage.getItem("deliveryToken");
    try {
      const res = await fetch(
        `http://localhost:8080/delivery/orders/${orderId}/reject`,
        {
          method: "POST",
          headers: {
            Authorization: `Bearer ${token}`
          }
        }
      );
      if (res.ok) {
        fetchOrders();
      } else {
        const data = await res.json();
        alert(data.msg || "Failed to reject order");
      }
    } catch (err) {
      console.error("Reject order error:", err);
    }
  };

  const logout = () => {
    localStorage.removeItem("deliveryToken");
    navigate("/delivery");
  };

  return (
    <div className="delivery-dashboard-wrapper">
      <header className="dashboard-header">
        <div className="header-content">
          <h1>Partner Dashboard</h1>
          <button onClick={logout} className="btn-modern btn-logout">Logout</button>
        </div>
      </header>

      <main className="dashboard-main">
        {loading ? (
          <div className="delivery-loading">
            <div className="spinner"></div>
            <p>Loading active deliveries...</p>
          </div>
        ) : orders.length === 0 ? (
          <div className="delivery-empty">
            <img src={emptyOrdersImg} alt="No deliveries" className="empty-img" />
            <h3>No active deliveries assigned yet.</h3>
            <p>Hang tight! Orders will appear here as soon as they are assigned to you.</p>
            <button className="btn-modern btn-refresh" onClick={fetchOrders}>Refresh Orders</button>
          </div>
        ) : (
          <div className="orders-grid">
            {orders.map((o) => (
              <div className="order-card" key={o.order_id}>
                <div className="card-header">
                  <span className="order-id">#{o.order_id}</span>
                  <span className={`status-badge status-${o.order_status.toLowerCase()}`}>
                    {o.order_status}
                  </span>
                </div>
                
                <div className="card-body">
                  <div className="info-row">
                    <span className="info-label">Store</span>
                    <div className="info-text">
                      <small>Pickup</small>
                      <strong>{o.restaurant_name}</strong>
                      <span className="address">{o.restaurant_address}</span>
                    </div>
                  </div>
                  
                  <div className="divider"></div>
                  
                  <div className="info-row">
                    <span className="info-label">Address</span>
                    <div className="info-text">
                      <small>Dropoff</small>
                      <strong>{o.customer_name} <a href={`tel:${o.customer_phone}`} style={{color: '#2563eb', textDecoration: 'none', marginLeft: '5px'}}>Phone: {o.customer_phone}</a></strong>
                      <span className="address">{o.delivery_address}</span>
                    </div>
                  </div>

                  <div className="divider"></div>
                  
                  <div className="info-row">
                    <span className="info-label">Items</span>
                    <div className="info-text items-list">
                      <small>Order Items</small>
                      <ul style={{ margin: "5px 0 0 0", paddingLeft: "15px", color: "#334155", fontSize: "0.9rem" }}>
                          {o.items && o.items.map((item, idx) => (
                              <li key={idx}>
                                  <strong>{item.quantity}x</strong> {item.item_name}
                              </li>
                          ))}
                      </ul>
                    </div>
                  </div>
                  
                  <div className="divider"></div>
                  
                  <div className="info-row amount-row">
                    <span className="info-label">Amount</span>
                     <div className="info-text">
                        <small>Amount to Collect</small>
                        <strong className="amount">₹{o.amount}</strong>
                     </div>
                  </div>
                </div>

                <div className="card-actions">
                  {o.order_status === "Assigned" && (
                    <>
                      <button className="btn-action btn-reject-order" onClick={() => rejectOrder(o.order_id)}>
                        Reject
                      </button>
                      <button className="btn-action btn-accept" onClick={() => updateStatus(o.order_id, "Accepted")}>
                        Accept Order
                      </button>
                    </>
                  )}
                  {o.order_status === "Accepted" && (
                    <button className="btn-action btn-pickup" onClick={() => updateStatus(o.order_id, "PickedUp")}>
                      Mark Picked Up
                    </button>
                  )}
                  {o.order_status === "PickedUp" && (
                    <button className="btn-action btn-deliver" onClick={() => updateStatus(o.order_id, "Delivered")}>
                      Complete Delivery
                    </button>
                  )}
                </div>
              </div>
            ))}
          </div>
        )}
      </main>
    </div>
  );
}

export default DeliveryDashboard;
