import React from 'react';
import { useNavigate, useLocation } from 'react-router-dom';

const sampleItems = [
  { id: 1, emoji: "🍞", name: "Bread" },
  { id: 2, emoji: "🥛", name: "Milk" },
  { id: 3, emoji: "🥚", name: "Eggs" },
  { id: 4, emoji: "🧀", name: "Cheese" },
  { id: 5, emoji: "🍎", name: "Apples" },
  { id: 6, emoji: "🍌", name: "Bananas" },
];

export default function HomePage() {
  
  const navigate = useNavigate();
  const { state }= useLocation();
  return (
    <div style={{ padding: "20px" }}>
      <h1>🌿 FreshBasket</h1>
      <p>Select items to add to your list</p>

      <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(100px, 1fr))", gap: "12px" }}>
        {sampleItems.map(item => (
          <div
            key={item.id}
            onClick={() => navigate('/lists', {state: {selectedItem: item, currentItems: state?.currentItems, list : state?.list}})}
            style={{
              background: "white",
              borderRadius: 12,
              padding: 16,
              textAlign: "center",
              cursor: "pointer",
              border: "1px solid #ede9df",
              boxShadow: "0 2px 6px rgba(0,0,0,0.05)"
            }}
          >
            <div style={{ fontSize: "2rem" }}>{item.emoji}</div>
            <div>{item.name}</div>
          </div>
        ))}
      </div>
    </div>
  );
}