import { useEffect, useState } from 'react';
import { useParams } from 'react-router-dom';
import { useDispatch, useSelector } from 'react-redux';
import type { RootState, AppDispatch } from '../store/store';
import { restaurantAPI, aiAPI } from '../services/api';
import { addToCart } from '../store/cartSlice';
import './RestaurantDetail.css';

function RestaurantDetail() {
    const { id } = useParams<{ id: string }>();
    const dispatch = useDispatch<AppDispatch>();
    const { user, isAuthenticated } = useSelector((state: RootState) => state.auth);
    const [restaurant, setRestaurant] = useState<any>(null);
    const [menuItems, setMenuItems] = useState<any[]>([]);
    const [eta, setEta] = useState<number | null>(null);
    const [loading, setLoading] = useState(true);

    useEffect(() => {
        if (id) {
            loadRestaurantDetails();
        }
    }, [id]);

    const loadRestaurantDetails = async () => {
        setLoading(true);
        try {
            const [restaurantRes, menuRes] = await Promise.all([
                restaurantAPI.getById(Number(id)),
                restaurantAPI.getMenu(Number(id))
            ]);

            setRestaurant(restaurantRes.data);
            setMenuItems(menuRes.data);

            // Get ETA if user is logged in (using mock coordinates)
            if (user) {
                try {
                    const etaRes = await aiAPI.getEta(
                        restaurantRes.data.latitude || 37.7749,
                        restaurantRes.data.longitude || -122.4194,
                        37.7849, // Mock user coordinates
                        -122.4094
                    );
                    setEta(etaRes.data);
                } catch (err) {
                    console.log('Could not fetch ETA');
                }
            }
        } catch (error) {
            console.error('Error loading restaurant details:', error);
        } finally {
            setLoading(false);
        }
    };

    const handleAddToCart = (item: any) => {
        if (!isAuthenticated) {
            alert('Please login to add items to cart');
            return;
        }

        const cartItem = {
            menuItemId: item.id,
            menuItemName: item.name,
            quantity: 1,
            price: item.price,
            subtotal: item.price
        };

        dispatch(addToCart({ userId: user!.id, item: cartItem }));
    };

    if (loading) {
        return (
            <div className="loading-container">
                <div className="spinner"></div>
            </div>
        );
    }

    if (!restaurant) {
        return <div className="container">Restaurant not found</div>;
    }

    return (
        <div className="restaurant-detail fade-in">
            <div className="restaurant-hero">
                <img src={restaurant.imageUrl || `https://images.unsplash.com/photo-1517248135467-4c7edcad34c4?w=1200&h=400&fit=crop`} alt={restaurant.name} />
                <div className="restaurant-hero-overlay">
                    <div className="container">
                        <h1>{restaurant.name}</h1>
                        <p className="restaurant-description">{restaurant.description || 'Delicious food delivered fast'}</p>
                        <div className="restaurant-stats">
                            <span className="stat">⭐ {restaurant.rating || 'New'}</span>
                            <span className="stat">📍 {restaurant.cuisine}</span>
                            {eta && <span className="stat ai-eta">🧠 {eta} min ETA</span>}
                        </div>
                    </div>
                </div>
            </div>

            <div className="container">
                <div className="menu-section">
                    <div className="section-header">
                        <h2 className="section-title">Menu</h2>
                    </div>

                    {menuItems.length > 0 ? (
                        <div className="menu-grid">
                            {menuItems.map((item) => (
                                <div key={item.id} className="menu-item card hover-lift">
                                    <div className="menu-item-header">
                                        <div>
                                            <h3>{item.name}</h3>
                                            <p className="menu-item-description">{item.description}</p>
                                        </div>
                                        <div className="menu-item-price">${item.price?.toFixed(2)}</div>
                                    </div>

                                    <div className="menu-item-meta">
                                        {item.vegetarian && <span className="badge badge-success">🌱 Vegetarian</span>}
                                        {item.vegan && <span className="badge badge-success">🌿 Vegan</span>}
                                        {item.glutenFree && <span className="badge badge-primary">🌾 Gluten-Free</span>}
                                        {!item.available && <span className="badge badge-warning">Out of Stock</span>}
                                    </div>

                                    <button
                                        className="btn btn-primary btn-full mt-2"
                                        disabled={!item.available}
                                        onClick={() => handleAddToCart(item)}
                                    >
                                        {item.available ? 'Add to Cart' : 'Unavailable'}
                                    </button>
                                </div>
                            ))}
                        </div>
                    ) : (
                        <p className="empty-state">No menu items available</p>
                    )}
                </div>
            </div>
        </div>
    );
}

export default RestaurantDetail;
