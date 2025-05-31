import React, { createContext, useContext, useMemo, useState, useEffect } from "react";

const CartContext = createContext(null);

export const CartProvider = ({ children }) => {
    const [items, setItems] = useState([]);
    const [restaurant, setRestaurant] = useState(null);
    const [isLoading, setIsLoading] = useState(true);

    const initializeCart = async () => {
        const token = localStorage.getItem('token');
        if (!token) {
            setIsLoading(false);
            return;
        }

        try {
            const response = await fetch("http://localhost:8080/api/cart", {
                headers: { 
                    'Authorization': `Bearer ${token}` 
                }
            });



            const data = await response.json();

            if (response.ok && data.items && data.items.length > 0) {
                setItems(data.items.map(item => ({
                    ...item,
                    price: parseFloat(item.price),
                    item_id: item.item_id || item.id
                })));
                setRestaurant({ 
                    id: data.restaurant_id, 
                    name: data.restaurant_name 
                });
            } else {
                setItems([]);
                setRestaurant(null);
            }
        } catch (error) {
            console.error("Error initializing cart:", error);
        } finally {
            setIsLoading(false);
        }
    };
    
    useEffect(() => {
        initializeCart();
    }, []);

    const getUserLocation = () => {
        return new Promise((resolve, reject) => {
            if (!navigator.geolocation) {
                reject(new Error("Geolocation is not supported by this browser."));
            } else {
                navigator.geolocation.getCurrentPosition(
                    (position) => resolve({ lat: position.coords.latitude, lng: position.coords.longitude }),
                    (error) => reject(error)
                );
            }
        });
    };

    const addItem = async (product, qty = 1) => {
        const token = localStorage.getItem('token');
        if (!token) {
             alert("Please log in to add items.");
             return { success: false, message: "Not logged in" };
        }

        let location = null;
        try {
            location = await getUserLocation();
        } catch (error) {
            console.warn("Could not get location:", error);
            alert("Please allow location access to add items to your cart, so we can verify delivery distance.");
            return { success: false, message: "Location access denied" };
        }

        try {
            const response = await fetch("http://localhost:8080/api/cart/add", {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ 
                    item_id: product.item_id, 
                    quantity: qty,
                    latitude: location.lat,
                    longitude: location.lng
                }),
            });

            const data = await response.json();

            if (response.ok) {
                await initializeCart(); 
                return { success: true };
            } else {
                alert(`Error adding item: ${data.msg}`);
                return { success: false, message: data.msg };
            }
        } catch (error) {
            console.error("Network error adding item:", error);
            return { success: false, message: "Network error" };
        }
    };
    
    const updateQuantity = async (itemId, newQuantity) => {
        const token = localStorage.getItem('token');
        if (!token) {
            alert("Please log in to modify the cart.");
            return;
        }

        if (newQuantity <= 0) {
            removeItem(itemId);
            return;
        }

        try {
            const response = await fetch("http://localhost:8080/api/cart/update", {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ item_id: itemId, quantity: newQuantity }),
            });

            if (response.ok) {
                setItems(prev => prev.map(i => 
                    (i.item_id === itemId ? { ...i, quantity: newQuantity } : i)
                ));
            } else {
                const errorData = await response.json();
                alert(`Error updating quantity: ${errorData.msg}`);
            }
        } catch (error) {
            console.error("Network error updating quantity:", error);
        }
    };
    
    const removeItem = async (itemId) => {
        const token = localStorage.getItem('token');
        if (!token) return;

        try {
            const response = await fetch(`http://localhost:8080/api/cart/item/${itemId}`, {
                method: 'DELETE',
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });

            if (response.ok) {
                setItems(prev => {
                    const updatedItems = prev.filter(i => i.item_id !== itemId);
                    
                    if (updatedItems.length === 0) {
                        setRestaurant(null); 
                    }
                    return updatedItems;
                });
            } else {
                const errorData = await response.json();
                alert(`Error removing item: ${errorData.msg}`);
            }
        } catch (error) {
            console.error("Network error removing item:", error);
        }
    };

    const total = useMemo(
        () => items.reduce((sum, i) => sum + i.price * i.quantity, 0),
        [items]
    );
    
    const clearCart = async () => {
        const token = localStorage.getItem('token');
        if (!token) return;

        try {
            const response = await fetch("http://localhost:8080/api/cart/clear", {
                method: 'DELETE',
                headers: {
                    'Authorization': `Bearer ${token}`
                }
            });

            if (response.ok) {
                setItems([]);
                setRestaurant(null);
                alert("Cart successfully cleared.");
            } else {
                const errorData = await response.json();
            }
        } catch (error) {
            console.error("Network error clearing cart:", error);
        }
    };
    
    const value = {
        cartItems: items,
        cartRestaurant: restaurant,
        addItem,
        updateQuantity,
        removeItem,
        clearCart,
        total,
        isLoading
    };

    return <CartContext.Provider value={value}>{children}</CartContext.Provider>;
};

export const useCart = () => useContext(CartContext);