import { useState } from 'react';
import { useDispatch, useSelector } from 'react-redux';
import { useNavigate } from 'react-router-dom';
import type { RootState, AppDispatch } from '../store/store';
import { placeOrder } from '../store/orderSlice';
import { clearCart } from '../store/cartSlice';

function Checkout() {
    const dispatch = useDispatch<AppDispatch>();
    const navigate = useNavigate();
    const { user } = useSelector((state: RootState) => state.auth);
    const { cart } = useSelector((state: RootState) => state.cart);

    const [address, setAddress] = useState('');
    const [instructions, setInstructions] = useState('');
    const [processing, setProcessing] = useState(false);

    if (!cart || cart.items.length === 0) {
        navigate('/cart');
        return null;
    }

    const handleCheckout = async (e: React.FormEvent) => {
        e.preventDefault();
        if (!user || !address) return;

        setProcessing(true);
        try {
            const orderData = {
                deliveryAddress: address,
                specialInstructions: instructions
            };

            await dispatch(placeOrder({ userId: user.id, data: orderData })).unwrap();
            await dispatch(clearCart(user.id)).unwrap();

            alert('Order placed successfully!');
            navigate('/');
        } catch (error) {
            console.error('Failed to place order:', error);
            alert('Failed to place order. Please try again.');
        } finally {
            setProcessing(false);
        }
    };

    return (
        <div className="checkout-page container mt-4">
            <h1 className="mb-4">Checkout</h1>
            <div className="row">
                <div className="col-md-7">
                    <div className="card glass p-4 mb-4">
                        <form onSubmit={handleCheckout}>
                            <div className="mb-3">
                                <label className="form-label">Delivery Address</label>
                                <textarea
                                    className="input input-full"
                                    rows={3}
                                    placeholder="Enter your full delivery address"
                                    value={address}
                                    onChange={(e) => setAddress(e.target.value)}
                                    required
                                ></textarea>
                            </div>
                            <div className="mb-3">
                                <label className="form-label">Special Instructions (Optional)</label>
                                <input
                                    type="text"
                                    className="input input-full"
                                    placeholder="e.g. Ring the bell twice"
                                    value={instructions}
                                    onChange={(e) => setInstructions(e.target.value)}
                                />
                            </div>
                            <button
                                type="submit"
                                className="btn btn-primary btn-full"
                                disabled={processing}
                            >
                                {processing ? 'Processing...' : `Pay & Place Order ($${cart.totalAmount.toFixed(2)})`}
                            </button>
                        </form>
                    </div>
                </div>

                <div className="col-md-5">
                    <div className="card glass p-4">
                        <h3>Order Summary</h3>
                        <div className="mt-3">
                            {cart.items.map((item, index) => (
                                <div key={index} className="d-flex justify-content-between mb-2">
                                    <span>{item.quantity} x {item.menuItemName}</span>
                                    <span>${item.subtotal.toFixed(2)}</span>
                                </div>
                            ))}
                            <hr />
                            <div className="d-flex justify-content-between">
                                <strong>Total</strong>
                                <strong className="text-primary">${cart.totalAmount.toFixed(2)}</strong>
                            </div>
                        </div>
                    </div>
                </div>
            </div>
        </div>
    );
}

export default Checkout;
