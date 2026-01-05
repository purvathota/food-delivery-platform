import { useEffect } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { Link, useNavigate } from 'react-router-dom';
import type { RootState, AppDispatch } from '../store/store';
import { fetchCart, clearCart } from '../store/cartSlice';
import './Auth.css'; // Reusing some base styles

function Cart() {
    const dispatch = useDispatch<AppDispatch>();
    const navigate = useNavigate();
    const { user } = useSelector((state: RootState) => state.auth);
    const { cart, loading } = useSelector((state: RootState) => state.cart);

    useEffect(() => {
        if (user) {
            dispatch(fetchCart(user.id));
        }
    }, [user, dispatch]);

    const handleClearCart = () => {
        if (user) {
            dispatch(clearCart(user.id));
        }
    };

    if (loading) return <div className="container mt-4">Loading cart...</div>;

    if (!cart || cart.items.length === 0) {
        return (
            <div className="container mt-4 text-center">
                <h2>Your cart is empty</h2>
                <Link to="/restaurants" className="btn btn-primary mt-2">Go to Restaurants</Link>
            </div>
        );
    }

    return (
        <div className="cart-page fade-in container mt-4">
            <h1 className="mb-4">Your Shopping Cart</h1>
            <div className="card glass p-4">
                <div className="cart-items">
                    {cart.items.map((item, index) => (
                        <div key={index} className="cart-item d-flex justify-content-between align-items-center mb-3 pb-3 border-bottom">
                            <div>
                                <h4 className="mb-1">{item.menuItemName}</h4>
                                <p className="text-secondary mb-0">Qty: {item.quantity} x ${item.price.toFixed(2)}</p>
                            </div>
                            <div className="text-right">
                                <strong>${item.subtotal.toFixed(2)}</strong>
                            </div>
                        </div>
                    ))}
                </div>

                <div className="cart-summary mt-4">
                    <div className="d-flex justify-content-between align-items-center mb-3">
                        <h3>Total Amount</h3>
                        <h2 className="text-primary">${cart.totalAmount.toFixed(2)}</h2>
                    </div>

                    <div className="cart-actions d-flex gap-2">
                        <button onClick={handleClearCart} className="btn btn-secondary">Clear Cart</button>
                        <button onClick={() => navigate('/checkout')} className="btn btn-primary">Proceed to Checkout</button>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default Cart;
