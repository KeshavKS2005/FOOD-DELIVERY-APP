import React, { useState, useEffect, useCallback } from "react";
import "./MenuManager.css";
import { useNavigate } from "react-router-dom";
import defaultFoodImage from "../../assets/default-food.jpg";


const ItemFeatureForm = ({ itemId, features, setFeatures }) => {
   
    const token = localStorage.getItem('token'); 
    const [loading, setLoading] = useState(false); 

    const fetchExistingFeatures = useCallback(async () => {
        if (!itemId || !token) {
             setFeatures({ 
                spiciness: 1, sweetness: 0.0, acidity: 0.0, savoriness: 0.0, main_protein: '', cooking_method: ''
            });
            setLoading(false);
            return;
        }

        setLoading(true);

        try {
            const response = await fetch(`http://localhost:8080/api/partner/item/features/${itemId}`, {
                headers: { 'Authorization': `Bearer ${token}` },
            });
            
            const data = await response.json();

            if (response.ok) {
                
                setFeatures({ 
                    spiciness: parseInt(data.spiciness) || 1,
                    sweetness: parseFloat(data.sweetness) || 0.0,
                    acidity: parseFloat(data.acidity) || 0.0,
                    savoriness: parseFloat(data.savoriness) || 0.0,
                    main_protein: data.main_protein || '',
                    cooking_method: data.cooking_method || ''
                });
            } else {
                
                 setFeatures({ 
                    spiciness: 1, sweetness: 0.0, acidity: 0.0, savoriness: 0.0, main_protein: '', cooking_method: ''
                });
            }

        } catch (err) {
            console.error("Failed to fetch existing features:", err);
        } finally {
            setLoading(false);
        }
    }, [itemId, token, setFeatures]);


    useEffect(() => {
       
        fetchExistingFeatures();
    }, [itemId, fetchExistingFeatures]);

    const handleChange = (e) => {
        const { name, value } = e.target;
      
        const finalValue = ['spiciness', 'sweetness', 'acidity', 'savoriness'].includes(name) ? parseFloat(value) : value;
        setFeatures(prev => ({ ...prev, [name]: finalValue }));
    };

    

    return (
        <div className="item-feature-section embedded">
            <h3>Taste Profile</h3>
            
            <div className="feature-form-content"> 
                
                <div className="form-group">
                    <label htmlFor="spiciness">Spiciness Level (1-5)</label>
                    <input 
                        type="number" 
                        name="spiciness" 
                        min="1" 
                        max="5" 
                        value={features.spiciness} 
                        onChange={handleChange} 
                        required
                    />
                </div>

                <div className="quantitative-features">
                    <div className="form-group">
                        <label htmlFor="sweetness">Sweetness Score</label>
                        <input type="number" name="sweetness" step="0.1" min="0" max="10" value={features.sweetness} onChange={handleChange} />
                    </div>
                    <div className="form-group">
                        <label htmlFor="acidity">Acidity/Tanginess Score</label>
                        <input type="number" name="acidity" step="0.1" min="0" max="10" value={features.acidity} onChange={handleChange} />
                    </div>
                    <div className="form-group">
                        <label htmlFor="savoriness">Savoriness (Umami/Salt)</label>
                        <input type="number" name="savoriness" step="0.1" min="0" max="10" value={features.savoriness} onChange={handleChange} />
                    </div>
                </div>

                <div className="form-group">
                    <label htmlFor="main_protein">Main Protein/Base</label>
                    <select name="main_protein" value={features.main_protein} onChange={handleChange}>
                        <option value="">Select Base</option>
                        <option value="Chicken">Chicken</option>
                        <option value="Paneer">Paneer</option>
                        <option value="Vegetable">Vegetable</option>
                        <option value="Tofu">Tofu</option>
                        <option value="None">None (Dessert/Beverage)</option>
                    </select>
                </div>

                <div className="form-group">
                    <label htmlFor="cooking_method">Cooking Method</label>
                    <input type="text" name="cooking_method" value={features.cooking_method} onChange={handleChange} placeholder="e.g., Grilled, Fried, Curry" />
                </div>
            </div>
        </div>
    );
};



function MenuManager() {
    const [items, setItems] = useState([]);
    const [isModalOpen, setIsModalOpen] = useState(false);
    const [editingItem, setEditingItem] = useState(null);
    const [imageFile, setImageFile] = useState(null);

    const [formData, setFormData] = useState({
        item_name: "",
        price: "",
        description: "",
        category: "Starters"
    });

    const [featureData, setFeatureData] = useState({
        spiciness: 1, 
        sweetness: 0.0,
        acidity: 0.0,
        savoriness: 0.0,
        main_protein: '',
        cooking_method: ''
    });

    const navigate = useNavigate();

    const fetchItems = async () => {
        const token = localStorage.getItem("token");
        if (!token) return navigate("/partner/login");

        try {
            const response = await fetch("http://localhost:8080/api/partner/menu", {
                
                headers: { Authorization: `Bearer ${token}` } 
            });

            const data = await response.json();
            if (response.ok) setItems(data); 
        } catch (err) {
             console.error("Error fetching menu items:", err);
        }
    };

    useEffect(() => {
        fetchItems();
    }, []);

    const resetModalState = () => {
        setEditingItem(null);
        setFormData({
            item_name: "", price: "", description: "", category: "Starters"
        });
        setFeatureData({ 
            spiciness: 1, sweetness: 0.0, acidity: 0.0, savoriness: 0.0, main_protein: '', cooking_method: ''
        });
        setImageFile(null);
    };

    const openAddModal = () => {
        resetModalState();
        setIsModalOpen(true);
    };

    const openEditModal = (item) => {
        setFeatureData({ 
            spiciness: 1, sweetness: 0.0, acidity: 0.0, savoriness: 0.0, main_protein: '', cooking_method: ''
        });

        setEditingItem(item);
        setFormData({
            item_name: item.name,
            price: item.price,
            description: item.description,
            category: item.category
        });
        
        setImageFile(null);
        setIsModalOpen(true);
    };

    const handleDelete = async (id) => {
        if (!window.confirm("Delete this item?")) return;

        const token = localStorage.getItem("token");

        try {
            const res = await fetch(`http://localhost:8080/api/partner/menu/${id}`, {
                method: "DELETE",
                headers: { Authorization: `Bearer ${token}` }
            });

            if (res.ok) setItems(items.filter(i => i.id !== id));
        } catch (err) {
             console.error("Delete error:", err);
        }
    };

    const handleToggle = async (id) => {
        const token = localStorage.getItem("token");

        setItems(prev =>
            prev.map(i => (i.id === id ? { ...i, inStock: !i.inStock } : i))
        );

        try {
            await fetch(`http://localhost:8080/api/partner/menu/${id}/toggle`, {
                method: "PATCH",
                headers: { Authorization: `Bearer ${token}` }
            });
        } catch (err) {
             console.error("Toggle error:", err);
        }
    };

    const handleFormSubmit = async (e) => {
        e.preventDefault();
        const token = localStorage.getItem("token");

        const form = new FormData();
        form.append("name", formData.item_name);
        form.append("price", formData.price);
        form.append("description", formData.description);
        form.append("category", formData.category);

        if (imageFile) form.append("image", imageFile);

        let createdOrUpdatedItem = null;

        try {
            let res;
            const itemIdToUse = editingItem ? editingItem.id : null;
            
            if (editingItem) {
                res = await fetch(`http://localhost:8080/api/partner/menu/${itemIdToUse}`, {
                    method: "PUT",
                    headers: { Authorization: `Bearer ${token}` },
                    body: form
                });
            } else {
                res = await fetch("http://localhost:8080/api/partner/menu", {
                    method: "POST",
                    headers: { Authorization: `Bearer ${token}` },
                    body: form
                });
            }

            createdOrUpdatedItem = await res.json();
            
            if (!res.ok) {
                throw new Error(createdOrUpdatedItem.msg || "Failed to save base item.");
            }
            
            if (editingItem) {
                setItems(items.map(i => (i.id === itemIdToUse ? createdOrUpdatedItem : i)));
            } else {
                setItems([...items, createdOrUpdatedItem]);
            }
            
            const finalItemId = createdOrUpdatedItem.id;
            
            const featurePayload = {
                item_id: finalItemId,
                ...featureData,
                spiciness: parseInt(featureData.spiciness),
                sweetness: parseFloat(featureData.sweetness),
                acidity: parseFloat(featureData.acidity),
                savoriness: parseFloat(featureData.savoriness),
            };

            const featureRes = await fetch("http://localhost:8080/api/partner/item/features", {
                method: 'PUT',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}` 
                },
                body: JSON.stringify(featurePayload),
            });
            
            if (!featureRes.ok) {
                const errorData = await featureRes.json();
                alert(`Warning: Item saved, but failed to save taste features: ${errorData.msg}`);
            } else {
                alert(`Success! Item and features saved.`);
            }


            setIsModalOpen(false);
            resetModalState(); 

        } catch (err) {
            alert(`Error during submission: ${err.message}`);
        }
    };

    return (
        <div className="menu-container">
            <div className="menu-header-bar">
                <h2>Menu Management</h2>
                <button className="btn-add-new" onClick={openAddModal}>
                    + Add New Item
                </button>
            </div>

            <div className="menu-grid">
                {items.map(item => (
                    <div className="menu-card" key={item.id}>
                        <div className="card-top">
                            <img src={item.image || defaultFoodImage} className="card-img" alt="" onError={(e) => { e.target.onerror = null; e.target.src = defaultFoodImage; }} />
                            <span className={`status-dot ${item.inStock ? "green" : "red"}`}></span>
                        </div>

                        <div className="card-content">
                            <h3 className="item-title">{item.name}</h3>
                            <span className="item-price">₹{item.price}</span>
                            <p className="item-desc">{item.description}</p>
                            <span className="category-tag">{item.category}</span>
                        </div>

                        <div className="card-footer">
                            <button
                                className={`btn-toggle ${item.inStock ? "active" : "inactive"}`}
                                onClick={() => handleToggle(item.id)}
                            >
                                {item.inStock ? "In Stock" : "Unavailable"}
                            </button>

                            <div className="action-icons">
                                <button className="btn-text edit" onClick={() => openEditModal(item)}>
                                    Edit
                                </button>
                                <button className="btn-text delete" onClick={() => handleDelete(item.id)}>
                                    Delete
                                </button>
                            </div>
                        </div>
                    </div>
                ))}
            </div>

            {isModalOpen && (
                <div className="modal-overlay">
                    <div className="modal-content">
                        <h3>{editingItem ? "Edit Item" : "Add New Item"}</h3>

                        <form onSubmit={handleFormSubmit}>
                            <input
                                type="text"
                                required
                                placeholder="Dish Name"
                                value={formData.item_name}
                                onChange={e => setFormData({ ...formData, item_name: e.target.value })}
                            />

                            <div className="row">
                                <input
                                    type="number"
                                    required
                                    placeholder="Price (₹)"
                                    value={formData.price}
                                    onChange={e => setFormData({ ...formData, price: e.target.value })}
                                />

                                <select
                                    value={formData.category}
                                    onChange={e => setFormData({ ...formData, category: e.target.value })}
                                >
                                    <option>Starters</option>
                                    <option>Main Course</option>
                                    <option>Breads</option>
                                    <option>Desserts</option>
                                </select>
                            </div>

                            <input
                                type="file"
                                accept="image/*"
                                onChange={(e) => setImageFile(e.target.files[0])}
                            />

                            <textarea
                                rows="3"
                                placeholder="Description"
                                value={formData.description}
                                onChange={e => setFormData({ ...formData, description: e.target.value })}
                            ></textarea>
                            
                            <ItemFeatureForm 
                                itemId={editingItem ? editingItem.id : null}
                                features={featureData}
                                setFeatures={setFeatureData}
                            />


                            <div className="modal-actions">
                                <button type="button" className="btn-cancel" onClick={() => setIsModalOpen(false)}>
                                    Cancel
                                </button>
                                <button type="submit" className="btn-save">Save Item</button>
                            </div>
                        </form>
                    </div>
                </div>
            )}
        </div>
    );
}

export default MenuManager;