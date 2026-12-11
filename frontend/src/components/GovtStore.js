import React, { useEffect, useState } from 'react';
import api from '../services/api';

const CATEGORIES = [
  { value: '', label: 'All' }, { value: 'FERTILIZER', label: 'Fertilizers' },
  { value: 'PESTICIDE', label: 'Pesticides' }, { value: 'SEED', label: 'Seeds' },
  { value: 'NUTRIENT', label: 'Nutrients' }, { value: 'EQUIPMENT', label: 'Equipment' },
];

export default function GovtStore({ farmerId }) {
  const [products, setProducts] = useState([]);
  const [category, setCategory] = useState('');
  const [loading, setLoading] = useState(true);
  const [quantities, setQuantities] = useState({});
  const [orderStatus, setOrderStatus] = useState({});
  const [address, setAddress] = useState('');

  const loadProducts = (cat) => {
    setLoading(true);
    api.get('/store/products', { params: cat ? { category: cat } : {} })
      .then((res) => setProducts(res.data.data))
      .finally(() => setLoading(false));
  };

  useEffect(() => { loadProducts(category); }, [category]);

  const setQty = (productId, value) => setQuantities((q) => ({ ...q, [productId]: value }));

  const placeOrder = async (product) => {
    const quantity = quantities[product.product_id];
    if (!quantity || Number(quantity) <= 0) {
      setOrderStatus((s) => ({ ...s, [product.product_id]: { error: 'Enter a valid quantity' } }));
      return;
    }
    setOrderStatus((s) => ({ ...s, [product.product_id]: { loading: true } }));
    try {
      const { data } = await api.post('/store/order', {
        farmerId, productId: product.product_id, quantity, deliveryAddress: address || undefined
      });
      setOrderStatus((s) => ({ ...s, [product.product_id]: { success: true, totalAmount: data.data.totalAmount } }));
    } catch (err) {
      setOrderStatus((s) => ({ ...s, [product.product_id]: { error: err.response?.data?.message || 'Order failed' } }));
    }
  };

  return (
    <div className="card">
      <h3>🛒 Government Store — Buy Pesticides, Fertilizers &amp; Seeds</h3>
      <div className="form-group">
        <label>Delivery Address (optional, applies to all orders)</label>
        <input value={address} onChange={(e) => setAddress(e.target.value)} placeholder="Village, District, Pincode" />
      </div>

      <div style={{ display: 'flex', gap: 6, flexWrap: 'wrap', marginBottom: 14 }}>
        {CATEGORIES.map((c) => (
          <button key={c.value} type="button"
            className={category === c.value ? 'btn-primary' : 'btn-secondary'}
            style={{ width: 'auto', padding: '6px 12px', fontSize: '0.8rem' }}
            onClick={() => setCategory(c.value)}>
            {c.label}
          </button>
        ))}
      </div>

      {loading ? <p>Loading products...</p> : products.length === 0 ? <p>No products in this category.</p> : (
        <div style={{ display: 'flex', flexDirection: 'column', gap: 12 }}>
          {products.map((p) => {
            const status = orderStatus[p.product_id] || {};
            return (
              <div key={p.product_id} style={{ background: '#f4f7f2', borderRadius: 10, padding: 12 }}>
                <strong>{p.product_name}</strong>
                <span className="badge badge-success" style={{ marginLeft: 8 }}>{p.category}</span>
                {(p.subsidized === 1 || p.subsidized === true) && (
                  <span className="badge badge-warning" style={{ marginLeft: 6 }}>{p.subsidy_percent}% subsidy</span>
                )}
                <p style={{ margin: '4px 0', fontSize: '0.85rem', color: '#555' }}>{p.description}</p>
                <p style={{ margin: 0, fontSize: '0.85rem' }}>
                  ₹{p.price_per_unit} / {p.unit} &nbsp;•&nbsp; Stock: {p.stock_qty} {p.unit}
                </p>
                <div style={{ display: 'flex', gap: 8, marginTop: 10, alignItems: 'center' }}>
                  <input type="number" min="1" placeholder={`Qty (${p.unit})`}
                    style={{ width: 110, padding: '8px 10px', borderRadius: 8, border: '1px solid #ccc' }}
                    value={quantities[p.product_id] || ''} onChange={(e) => setQty(p.product_id, e.target.value)} />
                  <button type="button" className="btn-primary" style={{ width: 'auto', padding: '8px 16px' }}
                    disabled={status.loading} onClick={() => placeOrder(p)}>
                    {status.loading ? 'Placing...' : 'Buy Now'}
                  </button>
                </div>
                {status.error && <p style={{ color: 'crimson', fontSize: '0.85rem', marginTop: 6 }}>{status.error}</p>}
                {status.success && (
                  <p className="badge badge-success" style={{ display: 'block', marginTop: 6 }}>
                    ✅ Order placed — Total ₹{status.totalAmount}
                  </p>
                )}
              </div>
            );
          })}
        </div>
      )}
    </div>
  );
}
