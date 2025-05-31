import React, { useEffect, useState } from "react";
import { useNavigate } from 'react-router-dom';
import './dashboard.css';

function PartnerDashboard() {
    const navigate = useNavigate();

    const [loading, setLoading] = useState(true);
    const [stats, setStats] = useState({
        name: "...",
        orders: 0,
        revenue: 0,
        isAcceptingOrders: false
    });
    const handleToggleStatus = async () =>{
        const token = localStorage.getItem('token');
        const res= await fetch('http://localhost:8080/api/partner/toggle-status',{
            method:"PATCH",
            headers: {Authorization:`Bearer ${token}`}
        });
        const data = await res.json();
        if(res.ok){
            setStats(prev => ({...prev,isAcceptingOrders: data.isAcceptingOrders}));
        }else{
            alert("Failed to update status")
        }
    };
    useEffect(() => {
        const fetchDashboardData = async () => {
            const token = localStorage.getItem('token');
            if (!token) {
                navigate('/partner/login');
                return;
            }

            try {
                const response = await fetch('http://localhost:8080/api/partner/dashboard-data', {
                    method: 'GET',
                    headers: {
                        'Content-Type': 'application/json',
                        'Authorization': `Bearer ${token}`
                    }
                });

                const data = await response.json();
                console.log("DASHBOARD DATA:", data);

                if (response.ok) {
                    setStats({
                        name: data.restaurant_name,
                        orders: data.today_stats.orders,
                        revenue: data.today_stats.revenue,
                        isAcceptingOrders: data.isAcceptingOrders
                    });
                } else {
                    alert(data.msg || "Failed to fetch dashboard data");
                }

            } catch (err) {
                console.error("Dashboard fetch error:", err);
            } 
            finally {
                setLoading(false);
            }
        };

        fetchDashboardData();
    }, []);

    if (loading) return <div className="loading-screen">Loading Dashboard...</div>;

    return (
        <div className="dashboard-content">
            <div className="welcome-card">
                <div className="welcome-text">
                    <h3>Welcome, {stats.name}</h3>
                    <p>{new Date().toDateString()}</p>
                </div>

                <div className={`status-pill ${stats.isAcceptingOrders ? 'active' : 'inactive'}`}>
                    <span className="dot"></span>
                    {stats.isAcceptingOrders ? "Accepting Orders" : "Closed"}
                    <button className="toggle-btn" onClick={handleToggleStatus}>{stats.isAcceptingOrders ? 'PauseOrders':'ResumeOrders'}</button>
                </div>
            </div>

            <div className="stats-row">
                <div className="stat-card">
                    <p>Total Orders</p>
                    <h1>{stats.orders}</h1>
                </div>

                <div className="stat-card">
                    <p>Total Revenue</p>
                    <h1>₹ {stats.revenue}</h1>
                </div>
            </div>

            <button className="kitchen-btn" onClick={() =>{
                navigate('/partner/orders');
            }}>Go to Kitchen View</button>
        </div>
    );
}

export default PartnerDashboard;
