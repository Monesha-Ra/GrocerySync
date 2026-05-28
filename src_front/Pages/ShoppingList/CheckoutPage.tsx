import { useState } from "react";
import {GroceryList} from "../../types/ShoppingListTypes"
import {CartItem} from "../../types/ShoppingListTypes"
 
interface Props {
  list: GroceryList;
  items: CartItem[];
  onBackToList: () => void;
  onBackToLists: () => void;
}
 
export default function CheckoutPage({ list, items, onBackToList, onBackToLists }: Props) {
  const [confirmed, setConfirmed] = useState(false);
  const totalUnits = items.reduce((s, i) => s + i.qty, 0);
 
  if (confirmed) {
    return (
      <>
        <nav style={styles.nav}>
          <div style={styles.logo}>🌿 FreshBasket</div>
        </nav>
        <div style={styles.page}>
          <div style={styles.successBanner}>
            <span style={{ fontSize: "3rem", display: "block", marginBottom: 12 }}>🎉</span>
            <h3 style={styles.successTitle}>Order Confirmed!</h3>
            <p style={{ color: "#4CAF50", fontSize: "0.9rem" }}>
              Your {list.name} order has been placed successfully.
            </p>
            <button style={{ ...styles.btnBack, marginTop: 16 }} onClick={onBackToLists}>
              Back to Lists
            </button>
          </div>
        </div>
      </>
    );
  }
 
  return (
    <>
      <nav style={styles.nav}>
        <div style={styles.logo}>🌿 FreshBasket</div>
        <div style={styles.breadcrumb}>
          <span style={{ cursor: "pointer", opacity: 0.7 }} onClick={onBackToLists}>Lists</span>
          {" › "}
          <span style={{ cursor: "pointer", opacity: 0.7 }} onClick={onBackToList}>{list.name}</span>
          {" › "}
          <span>Checkout</span>
        </div>
      </nav>
 
      <div style={styles.page}>
        <h2 style={styles.pageTitle}>Review Your Order</h2>
        <p style={styles.pageSub}>
          From list: <strong>{list.emoji} {list.name}</strong>
        </p>
 
        {/* Item rows */}
        <div style={styles.checkoutList}>
          {items.map(item => (
            <div key={item.id} style={styles.checkoutRow}>
              <span style={{ fontSize: "1.6rem" }}>{item.emoji}</span>
              <div style={{ flex: 1 }}>
                <div style={styles.rowName}>{item.name}</div>
                <div style={styles.rowCat}>{item.category}</div>
              </div>
              <span style={{ fontWeight: 600, color: "#1a2e1a" }}>
                {item.qty} {item.unit}
              </span>
            </div>
          ))}
        </div>
 
        <hr style={styles.divider} />
 
        <p style={styles.summary}>
          Total:{" "}
          <strong style={{ color: "#1a2e1a" }}>{totalUnits} units</strong> across{" "}
          <strong style={{ color: "#1a2e1a" }}>{items.length} items</strong>
        </p>
 
        <div style={styles.actions}>
          <button style={styles.btnBack} onClick={onBackToList}>← Edit List</button>
          <button style={styles.btnConfirm} onClick={() => setConfirmed(true)}>
            ✓ Confirm Order
          </button>
        </div>
      </div>
    </>
  );
}
 
const styles: { [key: string]: React.CSSProperties } = {
  nav:          { background: "#1a2e1a", padding: "14px 32px", display: "flex", alignItems: "center", justifyContent: "space-between" },
  logo:         { fontFamily: "'Fraunces', serif", fontSize: "1.4rem", color: "#d4e8a0" },
  breadcrumb:   { fontSize: "0.8rem", color: "#7a9c5a" },
  page:         { maxWidth: 600, margin: "0 auto", padding: "40px 20px" },
  pageTitle:    { fontFamily: "'Fraunces', serif", fontSize: "1.8rem", color: "#1a2e1a", marginBottom: 6 },
  pageSub:      { color: "#7a7a6a", marginBottom: 28, fontSize: "0.9rem" },
  checkoutList: { display: "flex", flexDirection: "column", gap: 10, marginBottom: 24 },
  checkoutRow:  {
    background: "white", borderRadius: 12, padding: "14px 18px",
    display: "flex", alignItems: "center", gap: 12, border: "1px solid #ede9df",
  },
  rowName:      { fontWeight: 600, color: "#1a2e1a", fontSize: "0.92rem" },
  rowCat:       { fontSize: "0.8rem", color: "#9a9a8a" },
  divider:      { border: "none", borderTop: "1px solid #ede9df", margin: "16px 0" },
  summary:      { color: "#7a7a6a", fontSize: "0.9rem", marginBottom: 20 },
  actions:      { display: "flex", gap: 12, flexWrap: "wrap" },
  btnBack: {
    padding: "12px 24px", border: "2px solid #e0e0d0", background: "white",
    borderRadius: 10, fontWeight: 600, fontSize: "0.9rem", cursor: "pointer", color: "#555",
  },
  btnConfirm: {
    flex: 1, padding: "12px 24px",
    background: "linear-gradient(135deg, #4CAF50, #2e7d32)",
    color: "white", border: "none", borderRadius: 10,
    fontWeight: 700, fontSize: "1rem", cursor: "pointer",
    boxShadow: "0 4px 16px rgba(76,175,80,0.3)",
  },
  successBanner: {
    background: "#e8f5e9", border: "1px solid #a5d6a7",
    borderRadius: 14, padding: 32, textAlign: "center",
  },
  successTitle: {
    fontFamily: "'Fraunces', serif", fontSize: "1.4rem",
    color: "#2e7d32", marginBottom: 6,
  },
};
 
