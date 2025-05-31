import React from 'react';
import { Link } from 'react-router-dom';
import './PartnerNavbar.css';

const PartnerNavbar = () =>{
    return (
        <nav className="partner-nav">
       <div className="logo">SRK Partner</div>
       <ul>
         <li><Link to="/partner" className="switch-btn">Home</Link></li>
         <li><Link to="/partner/dashboard">Dashboard</Link></li>
         <li><Link to="/partner/orders">Orders</Link></li>
         <li><Link to="/partner/menu">Menu</Link></li>
       
         <li><Link to="/" className="switch-btn">Switch to Customer</Link></li>
       </ul>
    </nav>
    )
}
export default PartnerNavbar;