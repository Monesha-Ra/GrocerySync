import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import { RecipeAPI } from "../../api/recipeApi";
import RecipeCard from "../../Components/Recipe/RecipeCard";

interface Recipe {
   id: number;
   name: string;
   description: string;
   ingredients: string;
   nutritionInfo: string;
   prepTime: number;
   servings: number;
   recipeSteps : string;
}

interface PantryItem {
   id: number;
   productId: number;
   productName: string;
   category: string;
   quantity: number;
   unit: string;
}

export default function RecipePage() {
   const [recipes, setRecipes] = useState<Recipe[]>([]);
   const [pantry, setPantry] = useState<PantryItem[]>([]);
   const [searchIngredient, setSearchIngredient] = useState("");
   const [loading, setLoading] = useState(false);
   const [pantryLoading, setPantryLoading] = useState(false);
   const [error, setError] = useState("");
   const [activeTab, setActiveTab] = useState<"search" | "pantry" | "pantryRecipes">("pantry");
   const [addProductId, setAddProductId] = useState("");
   const [addQuantity, setAddQuantity] = useState("");
   const [allProducts, setAllProducts] = useState<{id: number, name: string} []>([]);
   const [addMode, setAddMode] = useState<"product" | "custom">("product");
   const [customItemName, setCustomItemName] = useState("");
   const [addUnit, setAddUnit] = useState("kg");
   const navigate = useNavigate();

   useEffect(() => {
       fetchPantry();
       fetchAllProducts();
   }, []);

   const fetchPantry = async () => {
       setPantryLoading(true);
       const res = await RecipeAPI.getPantry();
       if (res.success) setPantry(res.data);
       setPantryLoading(false);
   };

   const searchRecipes = async () => {
       if (!searchIngredient.trim()) return;
       setLoading(true);
       setError("");
       const res = await RecipeAPI.searchByIngredient(searchIngredient);
       if (res.success) {
           setRecipes(res.data);
       } else {
           setError(res.error || "No recipes found");
           setRecipes([]);
       }
       setLoading(false);
   };

   const fetchPantryRecipes = async () => {
       setLoading(true);
       setError("");
       const res = await RecipeAPI.getRecipesByPantry();
       if (res.success) {
           setRecipes(res.data);
       } else {
           setError(res.error || "No recipes found for pantry items");
           setRecipes([]);
       }
       setLoading(false);
   };

   const addToPantry = async () => {
    if (addMode === "product") {
        if (!addProductId || !addQuantity) return;
        const res = await RecipeAPI.addToPantry(Number(addProductId), Number(addQuantity), addUnit);
        if (res.success) {
            setAddProductId("");
            setAddQuantity("");
            fetchPantry();
        }
    } else {
        if (!customItemName || !addQuantity) return;
        const res = await RecipeAPI.addCustomToPantry(customItemName, Number(addQuantity), addUnit);
        if (res.success) {
            setCustomItemName("");
            setAddQuantity("");
            fetchPantry();
        }
    }
};

    const fetchAllProducts = async () => {
        const res = await RecipeAPI.getAllProducts();
        if(res.success) 
            {
                setAllProducts(res.data.filter((p:any) => p.category !== "Electronics"));
            };
    };

   const removeFromPantry = async (id: number) => {
       const res = await RecipeAPI.removeFromPantry(id);
       if (res.success) fetchPantry();
   };

   return (
       <>
           <div style={styles.page}>
               <h2 style={styles.pageTitle}><i className="bi bi-egg-fried"></i> Recipes & Pantry</h2>
               <p style={styles.pageSub}>Find recipes based on your ingredients and manage your pantry</p>

               {/* Tabs */}
               <div style={styles.tabs}>
                   <button style={{ ...styles.tab, ...(activeTab === "pantry" ? styles.activeTab : {}) }}
                       onClick={() => setActiveTab("pantry")}>
                       <i className="bi bi-basket"></i> My Pantry
                   </button>
                   <button style={{ ...styles.tab, ...(activeTab === "search" ? styles.activeTab : {}) }}
                       onClick={() => setActiveTab("search")}>
                       <i className="bi bi-search"></i>  Search Recipes
                   </button>
                   <button style={{ ...styles.tab, ...(activeTab === "pantryRecipes" ? styles.activeTab : {}) }}
                       onClick={() => { setActiveTab("pantryRecipes"); fetchPantryRecipes(); }}>
                       <i className="bi bi-leaf"></i> Recipes from Pantry
                   </button>
               </div>

               {/* Search Tab */}
               {activeTab === "search" && (
                   <div>
                       <div style={styles.searchBar}>
                           <input
                               style={styles.input}
                               placeholder="Enter ingredient (e.g. Tomato)"
                               value={searchIngredient}
                               onChange={(e) => setSearchIngredient(e.target.value)}
                               onKeyDown={(e) => e.key === "Enter" && searchRecipes()}
                           />
                           <button style={styles.btnPrimary} onClick={searchRecipes}>
                               Search
                           </button>
                       </div>
                       {error && <div style={styles.errorBox}>{error}</div>}
                       {loading ? <p style={styles.muted}>Loading recipes...</p> : (
                           <div style={styles.grid}>
                               {recipes.map(r => <RecipeCard key={r.id} recipe={r} />)}
                           </div>
                       )}
                   </div>
               )}

               {/* Pantry Tab */}
               {activeTab === "pantry" && (
                   <div>
                       {/* Add to Pantry */}
                       <div style={styles.addBox}>
                        <h3 style={styles.sectionTitle}>Add Item to Pantry</h3>                     

                        {/* Toggle */}
                        <div style={{ display: "flex", gap: 8, marginBottom: 16 }}>
                            <button
                                style={{ ...styles.toggleBtn, 
                                    ...(addMode === "product" ? styles.toggleActive : {}) }}
                                onClick={() => setAddMode("product")}>
                                From Products
                            </button>
                            <button
                                style={{ ...styles.toggleBtn,
                                    ...(addMode === "custom" ? styles.toggleActive : {}) }}
                                onClick={() => setAddMode("custom")}>
                                Custom Item
                            </button>
                        </div>
                        {/* Input based on mode */}
                        <div style={{ display: "flex", gap: 12, flexWrap: "wrap" }}>
                            {addMode === "product" ? (
                                <select style={styles.input} value={addProductId}
                                    onChange={(e) => setAddProductId(e.target.value)}>
                                    <option value="">Select Product</option>
                                    {allProducts.map(p => (
                                        <option key={p.id} value={p.id}>{p.name}</option>
                                    ))}
                                </select>
                            ) : (
                                <input style={styles.input}
                                    placeholder="e.g. Salt, Sugar, Pepper"
                                    value={customItemName}
                                    onChange={(e) => setCustomItemName(e.target.value)} />
                            )}
                            <input style={styles.input} placeholder="Quantity"
                                value={addQuantity} type="number"
                                onChange={(e) => setAddQuantity(e.target.value)} />
                            <select style={styles.input} value={addUnit}
                                onChange={(e) => setAddUnit(e.target.value)}>
                                <option value="kg">kg</option>
                                <option value="g">g</option>
                                <option value="L">L</option>
                                <option value="ml">ml</option>
                                <option value="pcs">pcs</option>
                            </select>
                            <button style={styles.btnPrimary} onClick={addToPantry}>
                                + Add
                            </button>
                        </div>
                    </div>

                       {/* Pantry List */}
                       <h3 style={styles.sectionTitle}>My Pantry Items</h3>
                       {pantryLoading ? <p style={styles.muted}>Loading pantry...</p> : (
                           pantry.length === 0 ? (
                               <p style={styles.muted}>Your pantry is empty. Add some items!</p>
                           ) : (
                               <div style={styles.grid}>
                                   {pantry.map(item => (
                                       <div key={item.id} style={styles.pantryCard}>
                                           <div style={{ display: "flex", justifyContent: "space-between" }}>
                                               <strong>{item.productName}</strong>
                                               <button style={styles.btnRemove}
                                                   onClick={() => removeFromPantry(item.id)}>
                                                   ✕
                                               </button>
                                           </div>
                                           <p style={styles.muted}>{item.category}</p>
                                           <div style={{ fontSize: 13 }}>
                                               Qty: <strong>{item.quantity} {item.unit}</strong>
                                           </div>
                                       </div>
                                   ))}
                               </div>
                           )
                       )}
                   </div>
               )}

               {/* Pantry Recipes Tab */}
               {activeTab === "pantryRecipes" && (
                   <div>
                       {error && <div style={styles.errorBox}>{error}</div>}
                       {loading ? <p style={styles.muted}>Finding recipes...</p> : (
                           recipes.length === 0 ? (
                               <p style={styles.muted}>No recipes found. Add items to your pantry first!</p>
                           ) : (
                               <div style={styles.grid}>
                                   {recipes.map(r => <RecipeCard key={r.id} recipe={r} />)}
                               </div>
                           )
                       )}
                   </div>
               )}
           </div>
       </>
   );
}

const styles: { [key: string]: React.CSSProperties } = {
   nav:          { background: "#1a2e1a", padding: "14px 32px", display: "flex",
                   alignItems: "center", justifyContent: "space-between" },
   logo:         { fontFamily: "'Fraunces', serif", fontSize: "1.4rem", color: "#d4e8a0" },
   breadcrumb:   { fontSize: "0.8rem", color: "#7a9c5a" },
   page:         { maxWidth: 1000, margin: "0 auto", padding: "40px 20px" },
   pageTitle:    { fontFamily: "'Fraunces', serif", fontSize: "1.8rem", color: "#1a2e1a", marginBottom: 6 },
   pageSub:      { color: "#7a7a6a", marginBottom: 28, fontSize: "0.9rem" },
   tabs:         { display: "flex", gap: 8, marginBottom: 24, flexWrap: "wrap" },
   tab:          { padding: "10px 20px", borderRadius: 8, border: "1px solid #c8e6c9",
                   background: "#fff", cursor: "pointer", fontWeight: 600, fontSize: "0.9rem" },
   activeTab:    { background: "#2e7d32", color: "#fff", border: "1px solid #2e7d32" },
   searchBar:    { display: "flex", gap: 12, marginBottom: 20, flexWrap: "wrap" },
   input:        { padding: "10px 14px", borderRadius: 8, border: "1px solid #c8e6c9",
                   fontSize: "0.9rem", minWidth: 200 },
   btnPrimary:   { padding: "10px 24px", background: "#2e7d32", color: "#fff",
                   border: "none", borderRadius: 8, cursor: "pointer", fontWeight: 600 },
   btnRemove:    { background: "#ffebee", color: "#c62828", border: "none",
                   borderRadius: 6, padding: "2px 8px", cursor: "pointer", fontWeight: 700 },
   btnToggle:    { width: "100%", marginTop: 10, padding: "6px", background: "#f1f8e9",
                   border: "1px solid #c8e6c9", borderRadius: 6, cursor: "pointer",
                   color: "#2e7d32", fontWeight: 600, fontSize: "0.85rem" },
   errorBox:     { background: "#ffebee", color: "#c62828", padding: 12,
                   borderRadius: 6, marginBottom: 16 },
   grid:         { display: "grid", gridTemplateColumns: "repeat(auto-fill, minmax(280px, 1fr))", gap: 16 },
   recipeCard:   { background: "white", borderRadius: 12, padding: "16px 18px",
                   border: "1px solid #ede9df", boxShadow: "0 2px 8px rgba(0,0,0,0.06)" },
   pantryCard:   { background: "#f9fbe7", borderRadius: 12, padding: "14px 18px",
                   border: "1px solid #c8e6c9" },
   addBox:       { background: "#f1f8e9", padding: 20, borderRadius: 10,
                   marginBottom: 24, border: "1px solid #c8e6c9" },
   sectionTitle: { fontFamily: "'Fraunces', serif", color: "#1a2e1a",
                   fontSize: "1.1rem", marginBottom: 12 },
   prepBadge:    { background: "#e8f5e9", color: "#2e7d32", padding: "3px 10px",
                   borderRadius: 20, fontSize: "0.75rem", fontWeight: 600 },
   details:      { marginTop: 10, padding: 10, background: "#f9fbe7",
                   borderRadius: 8, fontSize: "0.85rem", lineHeight: 1.8 },
   muted:        { color: "#7a9c5a", fontSize: "0.85rem", margin: "4px 0" },
   toggleBtn:    { padding: "8px 20px", borderRadius: 8, border: "1px solid #c8e6c9", 
        background: "#fff", cursor: "pointer", fontWeight: 600, fontSize: "0.85rem" },
   toggleActive: { background: "#2e7d32", color: "#fff",
        border: "1px solid #2e7d32" },
};