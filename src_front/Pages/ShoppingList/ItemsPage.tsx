import { useState, useEffect } from "react";
import { useNavigate, useLocation } from "react-router-dom";
import { GroceryList }from "../../types/ShoppingListTypes"
import { CartItem } from "../../types/ShoppingListTypes"
// interface Props {
//   list: GroceryList;
//   initialItems: CartItem[];
//   // onAddItem : (item:CartItem) => void;
//   onBack: () => void;
//   onGoHome: () => void;
//   onProceed: (items: CartItem[]) => void;
// }

export default function ItemsPage() {
  const navigate = useNavigate();
  const {state} = useLocation();
  const list: GroceryList = state?.list;
  const [items, setItems] = useState<CartItem[]>(() => {
    const saved: CartItem[] = list?.id
      ? JSON.parse(localStorage.getItem(`items_${list.id}`) || "[]")
      : [];
    const current: CartItem[] = saved.length ? saved : (state?.currentItems || []);
    const selected = state?.selectedItem;
    if(!selected) return current;
    const existing = current.find((i: CartItem) => i.id === selected.id);
    if(existing) {
      return current.map((i: CartItem) => i.id === selected.id ? {...i, qty: i.qty+1} : i);
    } else {
      return [...current, {...selected, qty: 1, unit:"pc"}];
    }
  });

  useEffect(() => {
    if(list?.id) {
      localStorage.setItem(`items_${list.id}`, JSON.stringify(items));
    }
  }, [items]);

  const changeQty = (id: number, delta: number) =>
    setItems(prev =>
      prev.map(i => i.id === id ? { ...i, qty: Math.max(1, i.qty + delta) } : i)
    );

  const removeItem = (id: number) =>
    setItems(prev => prev.filter(i => i.id !== id));
  const totalUnits = items.reduce((s:number, i:CartItem) => s + i.qty, 0);

  return (
    <>
      {/* Navigation */}
      <nav style={styles.nav}>
        <div style={styles.logo}>🌿 FreshBasket</div>
        <div style={styles.breadcrumb}>
          <span style={{ cursor: "pointer", opacity: 0.7 }} onClick={() => navigate("/lists", {
            state: {updatedList:{...list, count:items.length}, currentItems: items}
          })}>Lists</span>
          <span>{list.name}</span>
        </div>
      </nav>

      <div style={styles.page}>
        {/* Header */}
        <div style={styles.header}>
          <div>
            <h2 style={styles.title}>{list.emoji} {list.name}</h2>
            <p style={styles.subtitle}>Update quantities or remove items. To add new items, go back to the home page.</p>
          </div>
          <button style={styles.btnHome} onClick={()=> navigate("/", {
            state:{list, currentItems:items}
          })}>
            🏠 Add More Items
          </button>
        </div>
        {/* Item cards */}
        {items.length === 0 ? (
          <div style={styles.emptyState}>
            <span style={{ fontSize: "3rem", display: "block", marginBottom: 12 }}>🛒</span>
            <p>Your list is empty. Go to the home page to add items!</p>
            <button style={{ ...styles.btnHome, marginTop: 16 }} onClick={()=> navigate("/", {
            state:{list, currentItems:items}
          })}>
              🏠 Go to Home
            </button>
          </div>
        ) : (
          <div style={styles.itemsList}>
            {items.map((item: CartItem )=> (
              <div key={item.id} style={styles.itemCard}>
                <span style={{ fontSize: "2rem", flexShrink: 0 }}>{item.emoji}</span>
                <div style={{ flex: 1 }}>
                  <div style={styles.itemName}>{item.name}</div>
                  <div style={styles.itemCat}>{item.category}</div>
                </div>

                {/* Quantity controls */}
                <div style={styles.qtyControls}>
                  <button style={styles.qtyBtn} onClick={() => changeQty(item.id, -1)}>-</button>
                  <span style={styles.qtyVal}>{item.qty} {item.unit}</span>
                  <button style={styles.qtyBtn} onClick={() => changeQty(item.id, +1)}>+</button>
                </div>

                {/* Remove */}
                <button style={styles.btnRemove} onClick={() => removeItem(item.id)}>✕</button>
              </div>
            ))}
          </div>
        )}
      </div>

      {/* Sticky footer */}
      {items.length > 0 && (
        <div style={styles.footer}>
          <div style={styles.footerSummary}>
            <strong>{items.length}</strong> item type{items.length !== 1 ? "s" : ""} ·{" "}
            <strong>{totalUnits}</strong> total unit{totalUnits !== 1 ? "s" : ""}
          </div>
        </div>
      )}
    </>
  );

}

const styles: { [key: string]: React.CSSProperties } = {
  nav:         { background: "#1a2e1a", padding: "14px 32px", display: "flex", alignItems: "center", justifyContent: "space-between" },
  logo:        { fontFamily: "'Fraunces', serif", fontSize: "1.4rem", color: "#d4e8a0" },
  breadcrumb:  { fontSize: "0.8rem", color: "#7a9c5a" },
  page:        { maxWidth: 860, margin: "0 auto", padding: "40px 20px 120px" },
  header:      { display: "flex", justifyContent: "space-between", alignItems: "flex-start", marginBottom: 28, flexWrap: "wrap", gap: 12 },
  title:       { fontFamily: "'Fraunces', serif", fontSize: "2rem", color: "#1a2e1a" },
  subtitle:    { color: "#7a7a6a", fontSize: "0.9rem", marginTop: 4 },
  btnHome: {
    background: "white", border: "2px solid #4CAF50", color: "#4CAF50",
    padding: "9px 18px", borderRadius: 10, fontWeight: 600,
    fontSize: "0.9rem", cursor: "pointer",
  },
  emptyState:  { textAlign: "center", padding: "60px 20px", color: "#aaa" },
  itemsList:   { display: "flex", flexDirection: "column", gap: 12, marginBottom: 32 },
  itemCard: {
    background: "white", borderRadius: 14, padding: "16px 20px",
    display: "flex", alignItems: "center", gap: 14,
    boxShadow: "0 2px 8px rgba(0,0,0,0.05)", border: "1px solid #ede9df",
  },

  itemName:    { fontWeight: 600, color: "#1a2e1a", fontSize: "0.95rem", marginBottom: 2 },
  itemCat:     { fontSize: "0.78rem", color: "#9a9a8a" },
  qtyControls: { display: "flex", alignItems: "center", gap: 10, background: "#f5f2eb", padding: "5px 10px", borderRadius: 30 },
  qtyBtn:      { width: 26, height: 26, borderRadius: "50%", border: "none", background: "white", fontWeight: 700, cursor: "pointer", fontSize: "1rem" },
  qtyVal:      { minWidth: 42, textAlign: "center", fontWeight: 600, fontSize: "0.9rem", color: "#1a2e1a" },
  btnRemove:   { background: "none", border: "none", color: "#ccc", fontSize: "1.1rem", cursor: "pointer" },
  
  footer: {
    position: "fixed", bottom: 0, left: 0, right: 0,
    background: "white", borderTop: "1px solid #ede9df",
    padding: "16px 20px", display: "flex", alignItems: "center",
    justifyContent: "space-between", boxShadow: "0 -4px 20px rgba(0,0,0,0.06)",
  },
  footerSummary: { fontSize: "0.9rem", color: "#7a7a6a" },
  btnProceed: {
    background: "linear-gradient(135deg, #4CAF50, #2e7d32)",
    color: "white", border: "none", padding: "13px 30px",
    borderRadius: 12, fontWeight: 700, fontSize: "1rem",
    cursor: "pointer", boxShadow: "0 4px 16px rgba(76,175,80,0.35)",
  },
};