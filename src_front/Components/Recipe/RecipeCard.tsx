import { useState } from "react";
import React from "react";

function RecipeCard({ recipe }: { recipe: any }) {
 const [expanded, setExpanded] = useState(false);
 const [showRecipe, setShowRecipe] = useState(false);

 return (
   <div style={styles.recipeCard}>
     <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center" }}>
       <strong style={{ fontSize: "1rem", color: "#1a2e1a" }}>{recipe.name}</strong>
       <span style={styles.prepBadge}>
          <i className="bi bi-clock"></i>
          {  recipe.prepTime} min</span>
     </div>
     <p style={{ ...styles.muted, marginTop: 6 }}>{recipe.description}</p>
     <div style={{ fontSize: 13, marginTop: 8 }}>
     <i className="bi bi-people" ></i>  Serves: <strong>{recipe.servings}</strong>
     </div>

     <button style={styles.btnToggle} onClick={() => setExpanded(!expanded)}>
      {expanded ? (
        <><i className="bi bi-chevron-up"></i> Hide Details</>
      ) : (
        <><i className="bi bi-chevron-down"></i> Show Details</>
      )}
    </button>

     {expanded && (
       <div style={styles.details}>
         <div><strong>
         <i className="bi bi-basket"></i> Ingredients: </strong> {recipe.ingredients}</div>
         <div style={{ marginTop: 6 }}><strong>
         <i className="bi bi-heart-pulse"></i> Nutrition:</strong> {recipe.nutritionInfo}</div>

         <button
            style={{ ...styles.btnToggle, marginTop: 10, backgroundColor: "#c8e6c9", color: "#1a2e1a" }}
            onClick={() => setShowRecipe(!showRecipe)}
          >
            {showRecipe ? (
              <><i className="bi bi-chevron-up"></i> Hide Recipe</>
            ) : (
              <><i className="bi bi-chevron-down"></i> Show Recipe</>
            )}
          </button>

         {showRecipe && (
           <div style={{ marginTop: 8, padding: 10, backgroundColor: "#f0f7f0", borderRadius: 8 }}>
             <strong><i className="bi bi-list-ol"></i> Recipe Steps:</strong>
             {recipe.recipeSteps
               ? recipe.recipeSteps.split(". ").map((step: string, index: number) =>
                   step.trim() ? (
                     <p key={index} style={{ margin: "4px 0" }}>
                       {step.trim()}{step.trim().endsWith(".") ? "" : "."}
                     </p>
                   ) : null
                 )
               : <p>Recipe steps not available yet.</p>
             }
           </div>
         )}
       </div>
     )}
   </div>
 );
}

const styles: { [key: string]: React.CSSProperties } = {
 recipeCard: { background: "white", borderRadius: 12, padding: "16px 18px",
               border: "1px solid #ede9df", boxShadow: "0 2px 8px rgba(0,0,0,0.06)" },
 prepBadge:  { background: "#e8f5e9", color: "#2e7d32", padding: "3px 10px",
               borderRadius: 20, fontSize: "0.75rem", fontWeight: 600 },
 btnToggle:  { width: "100%", marginTop: 10, padding: "6px", background: "#f1f8e9",
               border: "1px solid #c8e6c9", borderRadius: 6, cursor: "pointer",
               color: "#2e7d32", fontWeight: 600, fontSize: "0.85rem" },
 details:    { marginTop: 10, padding: 10, background: "#f9fbe7",
               borderRadius: 8, fontSize: "0.85rem", lineHeight: 1.8 },
 muted:      { color: "#7a9c5a", fontSize: "0.85rem", margin: "4px 0" },
};

export default RecipeCard;