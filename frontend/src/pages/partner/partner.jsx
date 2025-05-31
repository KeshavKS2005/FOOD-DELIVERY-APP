import React from "react";
import './Partner.css'; 
import depicts from "../../assets/depict.png";
import { useNavigate } from "react-router-dom";
function Partner() {
    const navigate  = useNavigate();
    return (
        <div className="partner-landing">
            <div className="hero-section">
                <span className="welcome-badge">Welcome to SRK</span>
                
                <h1 className="main-title">
                    Partner with SRK and grow your Business today
                </h1>
                
                <p className="description">
                    Join thousands of top restaurants who trust SRK to deliver food, 
                    increase their revenue, and manage their orders seamlessly.
                </p>
                
                <div className="action-buttons">
                    <button className="btn-part-register" onClick={() => {
                        
                        navigate('/partner/register');
                    }}>Register your Restaurant</button>
                    <button className="btn-part-login" onClick={() =>{
                        navigate('/partner/login');
                    }}>Login</button>
                </div>
            </div>
            <img className="depicts-img" src={depicts}/>
        </div>
    );
}

export default Partner;