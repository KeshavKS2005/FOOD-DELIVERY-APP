import React from "react";
import { Link, useNavigate } from "react-router-dom"; 
import "./Navbar.css";
import logo from "../../assets/food.png";

function Navbar() {
    const token = localStorage.getItem("token");
    const navigate = useNavigate(); 

    const handleLogout = () => {
        localStorage.removeItem("token");
        
        navigate("/login");
         
    };

    return (
        <header className="navbar">
            <div className="navbar-left">
                <img src={logo} className="logo" alt="logo" />
                <h1 className="title">SRK</h1>
            </div>

            <nav className="navbar-right">
                <Link className="nav-link" to="/partner">Partner With Us</Link>
                <Link className="nav-link" to="/delivery">Deliver with us</Link>

                {token ? (
                    <>
                        <Link className="nav-link btn-login" to="/profile">Profile</Link>
                        <Link className="nav-link btn-login" to="/cart">Cart</Link>
                        <Link className="nav-link btn-login" to="/my-orders">Orders</Link>
                        <button className="nav-link btn-login" onClick={handleLogout}>Logout</button>
                    </>
                ) : (
                    <>
                        <Link className="nav-link" to="/login">Sign In</Link>
                        <Link className="nav-link btn-login" to="/register">Sign Up</Link>
                    </>
                )}
            </nav>
        </header>
    );
}

export default Navbar;