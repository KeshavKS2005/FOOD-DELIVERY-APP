import React, { useState, useEffect } from "react";
import "./KitchenOrder.css";
import { useNavigate } from "react-router-dom";

function KitchenOrder() {
    const navigate = useNavigate();
    const [orders, setOrders] = useState([]);
    const [loading, setLoading] = useState(true);

    const transformOrders = (rows) => {
        const grouped = {};

        rows.forEach(row => {
            const id = row.order_id;

            if (!grouped[id]) {
                grouped[id] = {
                    id,
                    deliveryAddress: row.delivery_address || "N/A",
                    customerPincode: row.customer_pincode || "N/A",
                    time: new Date(row.order_date).toLocaleTimeString(),

                    dbStatus: row.order_status,
                    status:
                        row.order_status === "Pending" ||
                        row.order_status === "Awaiting Acceptance" ||
                        row.order_status === "Confirmed"
                            ? "New"
                            : row.order_status,

                    items: []
                };
            }

            grouped[id].items.push({
                name: row.item_name,
                qty: row.quantity
            });
        });

        return Object.values(grouped);
    };

    const fetchOrders = async () => {
        const token = localStorage.getItem("token");
        if (!token) return navigate("/partner/login");

        try {
            const res = await fetch("http://localhost:8080/api/partner/kitchen-orders", {
                headers: { Authorization: `Bearer ${token}` }
            });

            const data = await res.json();
            if (res.ok) {
                setOrders(transformOrders(data));
            }

        } catch (err) {
            console.error("Fetch error:", err);
        }

        setLoading(false);
    };

    useEffect(() => {
        fetchOrders();
        const interval = setInterval(fetchOrders, 5000);
        return () => clearInterval(interval);
    }, []);

    const getNextDbStatus = (currentUIStatus) => {
        switch (currentUIStatus) {
            case "New":
                return "Preparing";
            case "Preparing":
                return "Ready";
            case "Ready":
                return "Ready";
            default:
                return "Pending";
        }
    };

    const updateStatus = async (orderId, currentUIStatus, isReject = false) => {
        const token = localStorage.getItem("token");

        const newStatusUI = isReject ? "Rejected" : getNextDbStatus(currentUIStatus);
        const newStatusDB = isReject ? "Rejected" : getNextDbStatus(currentUIStatus);

        setOrders(prev =>
            prev
                .map(o =>
                    o.id === orderId
                        ? { ...o, status: newStatusUI, dbStatus: newStatusDB }
                        : o
                )
                .filter(o => !(o.id === orderId && (newStatusDB === "Rejected" || newStatusDB === "Assigned")))
        );

        try {
            await fetch("http://localhost:8080/api/partner/update-order-status", {
                method: "PUT",
                headers: {
                    "Content-Type": "application/json",
                    Authorization: `Bearer ${token}`
                },
                body: JSON.stringify({
                    orderId,
                    status: newStatusDB
                })
            });

            fetchOrders();

        } catch (err) {
            console.error("Update status error:", err);
        }
    };

    const renderActions = (order) => {
        if (order.status === "New") {
            return (
                <>
                    <button
                        className="btn-reject"
                        onClick={() => updateStatus(order.id, order.status, true)}
                    >
                        Reject
                    </button>

                    <button
                        className="btn-accept"
                        onClick={() => updateStatus(order.id, "New")}
                    >
                        Accept & Cook
                    </button>
                </>
            );
        }

        if (order.status === "Preparing") {
            return (
                <button
                    className="btn-ready"
                    onClick={() => updateStatus(order.id, "Preparing")}
                >
                    Mark Ready
                </button>
            );
        }

        if (order.status === "Ready") {
            return (
                <div className="ready-info">
                    Waiting for rider assignment...
                </div>
            );
        }

        return null;
    };

    const renderCard = (order) => (
        <div className="order-card" key={order.id}>
            <div className="card-header">
                <span className="order-id">Order #{order.id}</span>
                <span className="order-time">{order.time}</span>
            </div>

            <div className="order-address-details">
                <p><strong>Deliver To:</strong> {order.deliveryAddress}</p>
                <p><strong>Pincode:</strong> {order.customerPincode}</p>
            </div>

            <div className="order-items">
                {order.items.map((item, idx) => (
                    <div className="item-row" key={idx}>
                        <span className="item-qty">{item.qty} ×</span>
                        <span className="item-name">{item.name}</span>
                    </div>
                ))}
            </div>

            <div className="card-actions">
                {renderActions(order)}
            </div>
        </div>
    );

    if (loading) {
        return <div className="order-page-loading">Loading Kitchen Orders...</div>;
    }

    return (
        <div className="order-page">
            <div className="order-column new-col">
                <div className="col-header header-new">
                    <h3>🔴 New Orders ({orders.filter(o => o.status === "New").length})</h3>
                </div>
                <div className="col-body">
                    {orders.filter(o => o.status === "New").map(renderCard)}
                </div>
            </div>

            <div className="order-column prep-col">
                <div className="col-header header-prep">
                    <h3>🟡 Preparing ({orders.filter(o => o.status === "Preparing").length})</h3>
                </div>
                <div className="col-body">
                    {orders.filter(o => o.status === "Preparing").map(renderCard)}
                </div>
            </div>

            <div className="order-column ready-col">
                <div className="col-header header-ready">
                    <h3>🟢 Ready ({orders.filter(o => o.status === "Ready").length})</h3>
                </div>
                <div className="col-body">
                    {orders.filter(o => o.status === "Ready").map(renderCard)}
                </div>
            </div>
        </div>
    );
}

export default KitchenOrder;