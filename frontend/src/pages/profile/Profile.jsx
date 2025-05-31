import React, { useState, useEffect } from 'react';
import { useNavigate } from 'react-router-dom';
import './profile.css';

function Profile() {
    const navigate = useNavigate();
    const [profile, setProfile] = useState({
        customer_name: '',
        email: '',
        phone: '',
        address: '',
        pincode: '',
        current_password: '',
        new_password: '',
    });
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState('');
    const [message, setMessage] = useState('');
    const [isUpdating, setIsUpdating] = useState(false);

    const token = localStorage.getItem('token');

    useEffect(() => {
        if (!token) {
            navigate('/login');
            return;
        }

        const fetchProfile = async () => {
            try {
                const response = await fetch('http://localhost:8080/profile', {
                    headers: { 
                        
                        'Authorization': `Bearer ${token}` 
                    },
                });

                if (!response.ok) {
                    throw new Error('Failed to fetch profile. Please log in again.');
                }

                const data = await response.json();
                setProfile(prev => ({ ...prev, ...data }));
            } catch (err) {
                setError(err.message);
            } finally {
                setLoading(false);
            }
        };

        fetchProfile();
    }, [navigate]); 

    const handleChange = (e) => {
        const { name, value } = e.target;
        setProfile(prev => ({ ...prev, [name]: value }));
    };

    const handleSubmit = async (e) => {
        e.preventDefault();
        setIsUpdating(true);
        setMessage('');
        setError('');

        const payload = {
            customer_name: profile.customer_name,
            phone: profile.phone,
            address: profile.address,
            pincode: profile.pincode,
            ...(profile.current_password && profile.new_password && { 
                current_password: profile.current_password, 
                new_password: profile.new_password 
            }),
        };

        try {
            const response = await fetch('http://localhost:8080/profile', {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`,
                },
                body: JSON.stringify(payload),
            });

            const data = await response.json();

            if (response.ok) {
                setMessage(data.msg);
                setProfile(prev => ({ ...prev, current_password: '', new_password: '' }));
            } else {
                throw new Error('Update failed.');
            }
        } catch (err) {
            setError(err.message);
        } finally {
            setIsUpdating(false);
        }
    };

    if (loading) return <div className="profile-loading">Loading Profile...</div>;
    if (error && !profile.email) return <div className="profile-error">{error}</div>;

    return (
        <div className="profile-container">
            <div className="profile-avatar-container">
                <div className="profile-avatar">
                    {profile.customer_name.charAt(0).toUpperCase()}
                </div>
            </div>
            <h2>User Profile</h2>
            <p className="subtitle">Manage your personal information and preferences</p>
            <form onSubmit={handleSubmit} className="profile-form">
                {error && <div className="alert-error">{error}</div>}
                {message && <div className="alert-success">{message}</div>}

                <div className="form-group">
                    <label>Email (Cannot be changed)</label>
                    <input type="email" value={profile.email} disabled />
                </div>
                
                <div className="form-group">
                    <label htmlFor="customer_name">Name</label>
                    <input 
                        type="text" 
                        name="customer_name" 
                        value={profile.customer_name} 
                        onChange={handleChange} 
                    />
                </div>

                <div className="form-group">
                    <label htmlFor="phone">Phone</label>
                    <input 
                        type="tel" 
                        name="phone" 
                        value={profile.phone} 
                        onChange={handleChange} 
                    />
                </div>

                <div className="form-group">
                    <label htmlFor="address">Address</label>
                    <textarea 
                        name="address" 
                        rows="3"
                        value={profile.address} 
                        onChange={handleChange} 
                    />
                </div>
                
                <div className="form-group">
                    <label htmlFor="pincode">Pincode</label>
                    <input 
                        type="text" 
                        name="pincode" 
                        value={profile.pincode} 
                        onChange={handleChange} 
                    />
                </div>

                <h4 className="password-header">Change Password (Optional)</h4>

                <div className="form-group">
                    <label htmlFor="current_password">Current Password</label>
                    <input 
                        type="password" 
                        name="current_password" 
                        value={profile.current_password} 
                        onChange={handleChange} 
                        placeholder="Enter current password to change"
                    />
                </div>
                
                <div className="form-group">
                    <label htmlFor="new_password">New Password</label>
                    <input 
                        type="password" 
                        name="new_password" 
                        value={profile.new_password} 
                        onChange={handleChange} 
                        placeholder="Enter new password"
                    />
                </div>

                <button type="submit" className="update-btn" disabled={isUpdating}>
                    {isUpdating ? 'Updating...' : 'Update Profile'}
                </button>
            </form>
        </div>
    );
}

export default Profile;