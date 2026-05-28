import { ChangeEvent, FC, useEffect, useState } from "react";
import { useNavigate } from "react-router-dom";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";
import { PurchaseListAPI } from "../../api/purchaseListApi";

type Props = {};

export default function PurchaseListPage() {
 const [purchaseLists, setPurchaseLists] = useState<any[]>([]);
 const [isLoading, setIsLoading] = useState<boolean>(true);
 const [error, setError] = useState<string | null>(null);
 const [viewMode, setViewMode] = useState<"list" | "grid">("list");
 const navigate = useNavigate();

 const formatMoney = (val: number) => `₹${val.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;

 const fetchPurchaseLists = async () => {
   try {
     setIsLoading(true);
     setError(null);
     const res = await PurchaseListAPI.getUserPurchaseHistory();
     if (res.success) {
       setPurchaseLists(res.data.purchaseLists || []);
     } else {
       setError(res.error || "Failed to load purchase history.");
     }
   } catch (err) {
     console.error(err);
     setError("An unexpected error occurred while loading your history.");
   } finally {
     setIsLoading(false);
   }
 };

 useEffect(() => {
   fetchPurchaseLists();
 }, []);

 if (isLoading) {
   return (
     <div style={{ ...S.page, display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", minHeight: "70vh" }}>
       <GlobalStyle />
       <p style={{ color: "#64748b", fontFamily: "inherit", fontSize: "14px", fontWeight: 500 }}>Loading history...</p>
     </div>
   );
 }

 return (
   <>
     <GlobalStyle />
     <style>{`
       .list-page { padding: 40px 24px; min-height: 100vh; background-color: #ffffff; font-family: 'Inter', sans-serif; }
       .list-container { max-width: 1200px; margin: 0 auto; }
       .page-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 40px; flex-wrap: wrap; gap: 20px; }
       .page-title { font-size: 2.2rem; font-weight: 900; color: #0f172a; margin: 0 0 4px 0; letter-spacing: -0.5px; }
       .page-subtitle { font-size: 1rem; color: #64748b; margin: 0; }
       .view-toggle-row-wrapper { display: flex; background: #f1f5f9; padding: 3px; border-radius: 8px; gap: 4px; border: 1px solid #e2e8f0; height: fit-content; }
       .view-layout-toggle-btn { background: transparent; border: none; padding: 6px 12px; border-radius: 6px; color: #64748b; cursor: pointer; display: flex; align-items: center; transition: all 0.2s ease; }
       .view-layout-toggle-btn.active { background: #ffffff; color: #2e7d32; box-shadow: 0 1px 3px rgba(0,0,0,0.08); }
       .purchase-row-strip-wrapper { display: flex; flex-direction: column; gap: 14px; width: 100%; }
       .purchase-list-row-entry { background: #ffffff; border: 1px solid #e2e8f0; border-radius: 12px; padding: 20px 24px; display: flex; align-items: center; justify-content: space-between; flex-wrap: wrap; gap: 16px; border-left: 5px solid #cbd5e1; transition: all 0.2s ease; cursor: pointer; }
       .purchase-list-row-entry:hover { transform: translateX(4px); border-left-color: #2e7d32; box-shadow: 0 4px 12px rgba(0,0,0,0.03); }
       .card-row-meta-strip { display: flex; align-items: center; gap: 32px; }
       .card-row-actions { display: flex; align-items: center; gap: 20px; }
       .lists-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(320px, 1fr)); gap: 25px; }
       .list-card { background: #ffffff; border-radius: 18px; padding: 24px; box-shadow: 0 8px 20px rgba(0, 0, 0, 0.05); transition: all 0.3s ease; border-top: 5px solid #cbd5e1; cursor: pointer; }
       .list-card:hover { transform: translateY(-8px); border-top-color: #2e7d32; box-shadow: 0 12px 28px rgba(46, 125, 50, 0.15); }
       .card-header-block { display: flex; justify-content: space-between; align-items: center; margin-bottom: 18px; }
       .card-title { color: #1b5e20; font-size: 1.5rem; margin: 0; font-weight: 700; }
       .card-count { background-color: #e8f5e9; color: #2e7d32; padding: 6px 14px; border-radius: 20px; font-size: 0.9rem; font-weight: bold; margin: 0; display: inline-block; }
       .permission-tag { padding: 6px 14px; border-radius: 20px; font-size: 0.9rem; font-weight: bold; white-space: nowrap; display: inline-block; }
       .permission-tag.edit { background-color: #e8f5e9; color: #2e7d32; }
       .btn-primary { background: linear-gradient(135deg, #43a047, #2e7d32); color: white; border: none; padding: 12px 24px; border-radius: 10px; fontSize: 1rem; font-weight: 600; cursor: pointer; transition: 0.3s ease; display: inline-flex; align-items: center; justify-content: center; }
       .btn-primary:hover { background: linear-gradient(135deg, #388e3c, #1b5e20); }
       .empty-state { text-align: center; margin-top: 100px; }
       .empty-state p { color: #777; font-size: 1.1rem; }
     `}</style>

     <div className="list-page">
       <div className="list-container">
         
         <div className="page-header">
           <div className="header-left">
             <h1 className="page-title" style={{ color: "#2e7d32" }}>Purchase History</h1>
             <p className="page-subtitle">Manage your shopping efficiently</p>
           </div>
           <div className="header-right">
             {purchaseLists.length > 0 && (
               <div className="view-toggle-row-wrapper">
                 <button onClick={() => setViewMode("list")} className={`view-layout-toggle-btn ${viewMode === "list" ? "active" : ""}`}>
                   <i className="bi bi-list-ul" style={{ fontSize: "15px" }}></i>
                 </button>
                 <button onClick={() => setViewMode("grid")} className={`view-layout-toggle-btn ${viewMode === "grid" ? "active" : ""}`}>
                   <i className="bi bi-grid-3x3-gap-fill" style={{ fontSize: "14px" }}></i>
                 </button>
               </div>
             )}
           </div>
         </div>

         {error && (
           <div style={{ padding: "14px 20px", background: "#fee2e2", border: "1px solid #fca5a5", borderRadius: "8px", color: "#991b1b", fontSize: "14px", fontWeight: 600, marginBottom: "24px" }}>
             <i className="bi bi-exclamation-circle-fill me-2"></i>{error}
           </div>
         )}

         {purchaseLists.length === 0 ? (
           <div className="empty-state">
             <p>No purchases found.</p>
           </div>
         ) : viewMode === "list" ? (

           <div className="purchase-row-strip-wrapper">
             {purchaseLists.map((pl) => (
               <div key={pl.id} className="purchase-list-row-entry" onClick={() => navigate(`/purchaselists/${pl.id}`)}>
                 <div className="card-row-meta-strip">
                   <div>
                     <h3 className="card-title" style={{ fontSize: "1.2rem", margin: "0 0 4px 0" }}>Order #{pl.id}</h3>
                     <p style={{ margin: 0, fontSize: "0.9rem", color: "#666" }}>
                       {new Date(pl.createdAt).toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" })}
                     </p>
                   </div>
                   <div style={{ display: "flex", gap: "20px", borderLeft: "1px solid #e2e8f0", paddingLeft: "24px", alignItems: "center" }}>
                     <span className="item-count">
                       {pl.purchaseListItems?.length || 0} {pl.purchaseListItems?.length === 1 ? "item" : "items"}
                     </span>
                     <span className="permission-tag edit">
                       Completed
                     </span>
                   </div>
                 </div>

                 <div className="card-row-actions">
                   <span style={{ fontSize: "1.3rem", fontWeight: 700, color: "#2e7d32" }}>{formatMoney(pl.totalAmount || 0)}</span>
                   <button className="btn-primary" style={{ padding: "8px 18px", fontSize: "0.9rem" }}>
                     Details
                   </button>
                 </div>
               </div>
             ))}
           </div>
         ) : (

           <div className="purchase-grid">
             {purchaseLists.map((pl) => (
               <div key={pl.id} className="list-card" onClick={() => navigate(`/purchaselists/${pl.id}`)}>
                 <div>
                   <div className="card-header-block">
                     <h2 className="card-title">Order #{pl.id}</h2>
                     <span className="item-count">
                       {pl.purchaseListItems?.length || 0} {pl.purchaseListItems?.length === 1 ? "item" : "items"}
                     </span>
                   </div>
                   <p style={{ margin: "10px 0", color: "#555", fontSize: "1rem" }}>
                     Date: {new Date(pl.createdAt).toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" })}
                   </p>
                 </div>

                 <div style={{ marginTop: "20px", paddingTop: "12px", borderTop: "1px dashed #e2e8f0", display: "flex", justifyContent: "space-between", alignItems: "center" }}>
                   <span style={{ fontSize: "1.4rem", fontWeight: 700, color: "#2e7d32" }}>{formatMoney(pl.totalAmount || 0)}</span>
                   <button className="btn-primary" style={{ padding: "8px 16px", fontSize: "0.9rem" }}>
                     Details
                   </button>
                 </div>
               </div>
             ))}
           </div>
         )}

       </div>
     </div>
   </>
 );
}