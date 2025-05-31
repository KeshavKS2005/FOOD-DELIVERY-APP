import React, { useEffect, useState } from "react";
import "./myOrders.css";

function MyOrders() {
    const [orders, setOrders] = useState([]);

    useEffect(() => {
        const fetchOrders = async () => {
            const token = localStorage.getItem("token");
            if (!token) return;

            try {
                const res = await fetch("http://localhost:8080/api/customer/orders/my", {
                    headers: { "Authorization": `Bearer ${token}` }
                });
                const data = await res.json();
                if (res.ok) setOrders(data);
                else console.error(data);
            } catch (err) {
                console.error("Fetch orders error:", err);
            }
        };
        fetchOrders();
    }, []);

    if (!orders.length) {
        return <div className="orders-empty">No orders yet.</div>;
    }

    return (
        <div className="orders-page">
            <h2>My Orders</h2>
            <div className="orders-container">
                {orders.map(o => (
                    <div className="order-card" key={o.order_id}>
                        <div className="order-header">
                            <div className="order-header-left">
                                <span className="restaurant-name">{o.restaurant_name}</span>
                                <span className="order-date">{new Date(o.order_date).toLocaleString()}</span>
                            </div>
                            <span className={`order-status status-${o.order_status.toLowerCase().replace(' ', '-')}`}>
                                {o.order_status}
                            </span>
                        </div>
                        
                        <div className="order-body">
                            <div className="order-items">
                                <strong>Items Ordered:</strong>
                                <ul>
                                    {o.items && o.items.map((item, idx) => (
                                        <li key={idx}>
                                            {item.quantity}x {item.item_name} <span className="item-price">(₹{item.price})</span>
                                        </li>
                                    ))}
                                </ul>
                            </div>

                            <div className="order-details-grid">
                                <div>
                                    <p className="detail-label">Order ID</p>
                                    <p className="detail-value">#{o.order_id}</p>
                                </div>
                                <div>
                                    <p className="detail-label">Total Amount</p>
                                    <p className="detail-value font-bold">₹{o.amount}</p>
                                </div>
                                <div>
                                    <p className="detail-label">Payment</p>
                                    <p className="detail-value">{o.payment_status}</p>
                                </div>
                                <div>
                                    <p className="detail-label">Delivery Address</p>
                                    <p className="detail-value truncate">{o.delivery_address}</p>
                                </div>
                            </div>
                        </div>

                        {o.partner_name && (
                            <div className="order-footer">
                                <div className="partner-info">
                                    <span className="partner-icon">🛵</span>
                                    <div>
                                        <p className="partner-title">Delivery Partner Assigned</p>
                                        <p className="partner-name">{o.partner_name} • {o.partner_phone}</p>
                                    </div>
                                </div>
                            </div>
                        )}
                    </div>
                ))}
            </div>
        </div>
    );
}

export default MyOrders;