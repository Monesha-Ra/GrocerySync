import { useEffect, useState } from "react";
import { useParams, useNavigate } from "react-router-dom";
import { PurchaseListAPI } from "../../api/purchaseListApi";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";

export default function PurchaseListItemPage() {
 const { id } = useParams<{ id: string }>();
 const navigate = useNavigate();
 const [order, setOrder] = useState<any>(null);
 const [isLoading, setIsLoading] = useState<boolean>(true);
 const [error, setError] = useState<string | null>(null);

 const formatMoney = (val: number) => `₹${val.toLocaleString("en-IN", { minimumFractionDigits: 2, maximumFractionDigits: 2 })}`;

 useEffect(() => {
   const fetchDetails = async () => {
     const numericId = parseInt(id || "", 10);
     if (isNaN(numericId)) {
       setError("Invalid Order Identifier Parameter.");
       setIsLoading(false);
       return;
     }
     setIsLoading(true);
     const res = await PurchaseListAPI.getPurchaseListById(numericId);
     if (res.success) setOrder(res.data);
     else setError(res.error || "Failed to locate transactional ledger.");
     setIsLoading(false);
   };
   fetchDetails();
 }, [id]);

 const calculateSavings = (item: any) => {
   const originalPrice = item.inventoryItem?.price || item.priceAtPurchase;
   const savings = (originalPrice - item.priceAtPurchase) * item.quantity;
   return savings > 0 ? savings : 0;
 };

 const totalSavings = order?.purchaseListItems?.reduce((acc: number, item: any) => acc + calculateSavings(item), 0) || 0;
 const grandTotalAmount = order?.totalAmount || 0;

 if (isLoading) {
   return (
     <div style={{ ...S.page, display: "flex", flexDirection: "column", alignItems: "center", justifyContent: "center", minHeight: "70vh", backgroundColor: "#f8fafc" }}>
       <GlobalStyle />
       <div className="spinner-border" role="status" style={{ width: "2.5rem", height: "2.5rem", color: "#065f46" }}></div>
       <p style={{ marginTop: 16, color: "#64748b", fontFamily: "var(--mono)", fontSize: "14px" }}>Generating secure e-receipt statement ledger...</p>
     </div>
   );
 }

 if (error || !order) {
   return (
     <div style={{ ...S.page, display: "flex", alignItems: "center", justifyContent: "center", minHeight: "70vh", backgroundColor: "#f8fafc" }}>
       <GlobalStyle />
       <div style={{ maxWidth: "440px", width: "100%", padding: "32px", background: "#ffffff", borderRadius: "16px", border: "1px solid #fee2e2", textAlign: "center", boxShadow: "0 4px 6px -1px rgba(0,0,0,0.05)" }}>
         <i className="bi bi-exclamation-octagon" style={{ fontSize: "3rem", color: "#ef4444" }}></i>
         <h3 style={{ fontSize: "18px", fontWeight: 800, color: "#1e293b", margin: "16px 0 8px 0" }}>Statement Fetch Failure</h3>
         <p style={{ color: "#64748b", fontSize: "14px", marginBottom: "24px", lineHeight: "1.5" }}>{error || "The system was unable to find an active invoice mapped to this reference code account."}</p>
         <button onClick={() => navigate(-1)} style={{ background: "#0f172a", border: "none", color: "#ffffff", padding: "12px 24px", borderRadius: "8px", fontWeight: 700, cursor: "pointer", fontSize: "14px", width: "100%", transition: "background 0.2s" }}>
           Return to Purchase Log
         </button>
       </div>
     </div>
   );
 }

 return (
   <>
     <GlobalStyle />
     <style>{`
       .gs-tooltip-wrapper:hover .gs-tooltip-box { visibility: visible !important; opacity: 1 !important; }
       .checkout-container-split { display: flex; gap: 28px; flex-wrap: wrap; }
       .checkout-items-column { flex: 1 1 65%; min-width: 320px; }
       .checkout-summary-column { flex: 0 1 30%; min-width: 340px; }
       .item-row-entry { display: flex; align-items: center; justify-content: space-between; padding: 20px 0; border-bottom: 1px solid #f1f5f9; gap: 16px; }
       .item-row-entry:last-of-type { border-bottom: none; }
       .thumbnail-box { width: 64px; height: 64px; background: #f1f5f9; border-radius: 10px; display: flex; alignItems: center; justifyContent: center; color: #94a3b8; border: 1px solid #e2e8f0; }
       @media (max-width: 768px) {
         .item-row-entry { flex-direction: column; align-items: flex-start; gap: 14px; }
         .checkout-summary-column { flex: 1 1 100%; }
         .price-block-md { width: 100%; display: flex; justify-content: space-between; align-items: center; border-top: 1px dashed #e2e8f0; padding-top: 12px; }
       }
     `}</style>

     <div style={{ ...S.page, maxWidth: "1240px", margin: "0 auto", padding: "24px 16px", minHeight: "100vh", backgroundColor: "#f8fafc" }}>
       
       {/* Navigation Breadcrumb Link */}
       <div style={{ marginBottom: "20px" }}>
         <button 
           onClick={() => navigate(-1)} 
           style={{ background: "none", border: "none", color: "#64748b", fontWeight: 600, cursor: "pointer", padding: 0, fontSize: "14px", display: "inline-flex", alignItems: "center", gap: "6px" }}
         >
           <i className="bi bi-arrow-left-short" style={{ fontSize: "18px" }}></i> Back to Purchase History
         </button>
       </div>

       {/* Master E-Commerce Split Container Panels Layer */}
       <div className="checkout-container-split">
         
         {/* LEFT INTERFACE COLUMN: ORDER META & LISTED ITEMS COMPILATION */}
         <div className="checkout-items-column" style={{ display: "flex", flexDirection: "column", gap: "24px" }}>
           
           {/* Invoice Meta Descriptor Banner */}
           <div style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: "14px", padding: "24px", boxShadow: "0 1px 3px rgba(0,0,0,0.02)" }}>
             <div style={{ display: "flex", flexWrap: "wrap", justifyContent: "space-between", alignItems: "flex-start", gap: "16px" }}>
               <div>
                 <span style={{ fontSize: "11px", fontWeight: 700, color: "#065f46", background: "#d1fae5", padding: "3px 8px", borderRadius: "4px", textTransform: "uppercase", letterSpacing: "0.5px" }}>Transaction Invoice</span>
                 <h1 style={{ fontSize: "24px", fontWeight: 800, margin: "8px 0 0 0", color: "#0f172a", letterSpacing: "-0.5px" }}>Order Reference #{order.id}</h1>
               </div>
               <div style={{ display: "flex", gap: "24px", flexWrap: "wrap" }}>
                 <div>
                   <span style={{ fontSize: "11px", fontWeight: 700, color: "#64748b", display: "block", textTransform: "uppercase", marginBottom: "4px" }}>Purchased On</span>
                   <span style={{ fontSize: "14px", fontWeight: 700, color: "#1e293b" }}>{new Date(order.createdAt).toLocaleDateString("en-IN", { day: "2-digit", month: "short", year: "numeric" })}</span>
                 </div>
                 <div>
                   <span style={{ fontSize: "11px", fontWeight: 700, color: "#64748b", display: "block", textTransform: "uppercase", marginBottom: "4px" }}>Timestamp</span>
                   <span style={{ fontSize: "14px", fontWeight: 700, color: "#1e293b" }}>{new Date(order.createdAt).toLocaleTimeString([], { hour: "2-digit", minute: "2-digit" })}</span>
                 </div>
               </div>
             </div>
           </div>

           {/* Core Purchased Items Statement Card Block */}
           <div style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: "14px", padding: "24px", boxShadow: "0 1px 3px rgba(0,0,0,0.02)" }}>
             <h3 style={{ fontSize: "16px", fontWeight: 800, color: "#0f172a", margin: "0 0 16px 0", paddingBottom: "12px", borderBottom: "1px solid #f1f5f9" }}>Items Summary</h3>
             
             <div style={{ display: "flex", flexDirection: "column" }}>
               {order.purchaseListItems?.map((item: any) => {
                 const itemSavings = calculateSavings(item);
                 const promo = item.appliedPromotion;

                 return (
                   <div key={item.id} className="item-row-entry">
                     
                     {/* Product Left Segment Details block */}
                     <div style={{ display: "flex", alignItems: "center", gap: "16px", flex: "1 1 50%" }}>
                       <div className="thumbnail-box">
                         <i className="bi bi-box-seam" style={{ fontSize: "20px" }}></i>
                       </div>
                       <div>
                         <p style={{ fontSize: "15px", fontWeight: 700, color: "#0f172a", margin: "0 0 4px 0", lineHeight: "1.4" }}>
                           {item.inventoryItem?.product?.name || "Product Entry Descriptor"}
                         </p>
                         <div style={{ display: "flex", flexWrap: "wrap", gap: "6px", alignItems: "center" }}>
                           {item.inventoryItem?.product?.brand && (
                             <span style={{ fontSize: "11px", fontWeight: 600, color: "#475569", background: "#f1f5f9", padding: "1px 6px", borderRadius: "4px" }}>
                               {item.inventoryItem.product.brand}
                             </span>
                           )}
                           <span style={{ fontSize: "12px", color: "#64748b", display: "inline-flex", alignItems: "center", gap: "4px" }}>
                             <i className="bi bi-shop" style={{ fontSize: "12px" }}></i> {item.inventoryItem?.store?.name || "Fulfillment Hub"}
                           </span>
                         </div>
                       </div>
                     </div>

                     {/* Right Layout Segment Price Calculations Block Row */}
                     <div className="price-block-md" style={{ display: "flex", alignItems: "center", justifyContent: "space-between", flex: "0 1 45%", gap: "20px" }}>
                       <div style={{ fontSize: "14px", color: "#475569", fontWeight: 500 }}>
                         <span style={{ fontWeight: 700, color: "#0f172a" }}>{item.quantity}</span> <span style={{ color: "#94a3b8" }}>×</span> {formatMoney(item.priceAtPurchase)}
                       </div>

                       <div style={{ display: "flex", flexDirection: "column", alignItems: "flex-end", minWidth: "120px" }}>
                         <div style={{ display: "flex", alignItems: "center", gap: "6px" }}>
                           {promo && (
                             <div className="gs-tooltip-wrapper" style={{ position: "relative", display: "inline-flex" }}>
                               <span style={{ cursor: "help", background: "#f0fdf4", color: "#16a34a", borderRadius: "50%", width: "16px", height: "16px", display: "flex", alignItems: "center", justifyContent: "center", fontSize: "10px", fontWeight: 800, border: "1px solid #bbf7d0" }}>
                                 %
                               </span>
                               <div className="gs-tooltip-box" style={{ visibility: "hidden", width: "220px", backgroundColor: "#0f172a", color: "#fff", textAlign: "left", borderRadius: "8px", padding: "12px", position: "absolute", zIndex: 10, bottom: "135%", right: "0", opacity: 0, transition: "all 0.2s ease", fontSize: "11px", lineHeight: "1.5", boxShadow: "0 10px 15px -3px rgba(0,0,0,0.3)" }}>
                                 <span style={{ fontWeight: 700, color: "#34d399", display: "block", marginBottom: "4px" }}>{promo.name || "Offer Applied"}</span>
                                 {promo.description || `${promo.percentage}% targeted promo discount computation checked.`}
                               </div>
                             </div>
                           )}
                           <span style={{ fontWeight: 700, color: "#0f172a", fontSize: "15px" }}>
                             {formatMoney(item.quantity * item.priceAtPurchase)}
                           </span>
                         </div>
                         
                         {itemSavings > 0 && (
                           <span style={{ fontSize: "11px", color: "#166534", fontWeight: 700, background: "#d1fae5", padding: "2px 6px", borderRadius: "4px", marginTop: "4px" }}>
                             Saved {formatMoney(itemSavings)}
                           </span>
                         )}
                       </div>
                     </div>

                   </div>
                 );
               })}
             </div>
           </div>

         </div>

         {/* RIGHT INTERFACE COLUMN: STICKY E-COMMERCE RECEIPT STATEMENTS TALLY */}
         <div className="checkout-summary-column">
           <div style={{ background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: "14px", padding: "24px", boxShadow: "0 4px 6px -1px rgba(0,0,0,0.02)", position: "sticky", top: "24px" }}>
             
             <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: "20px", paddingBottom: "12px", borderBottom: "1px solid #f1f5f9" }}>
               <h3 style={{ fontSize: "16px", fontWeight: 800, color: "#0f172a", margin: 0 }}>Payment Summary</h3>
               <span style={{ background: "#eff6ff", color: "#1e40af", padding: "4px 8px", borderRadius: "6px", fontSize: "11px", fontWeight: 700, border: "1px solid #bfdbfe", display: "inline-flex", alignItems: "center", gap: "4px" }}>
                 <i className="bi bi-shield-check" style={{ fontSize: "12px" }}></i> Paid Verified
               </span>
             </div>

             <div style={{ display: "flex", flexDirection: "column", gap: "14px" }}>
               <div style={{ display: "flex", justifyContent: "space-between", fontSize: "14px" }}>
                 <span style={{ color: "#64748b", fontWeight: 500 }}>Cart Subtotal</span>
                 <span style={{ fontWeight: 600, color: "#1e293b" }}>{formatMoney(grandTotalAmount + totalSavings)}</span>
               </div>

               {totalSavings > 0 && (
                 <div style={{ display: "flex", justifyContent: "space-between", fontSize: "14px" }}>
                   <span style={{ color: "#065f46", fontWeight: 600 }}>Promotional Offers</span>
                   <span style={{ color: "#065f46", fontWeight: 700 }}>-{formatMoney(totalSavings)}</span>
                 </div>
               )}

               <div style={{ display: "flex", justifyContent: "space-between", fontSize: "14px" }}>
                 <span style={{ color: "#64748b", fontWeight: 500 }}>Processing Fees</span>
                 <span style={{ fontWeight: 600, color: "#1e293b", fontSize: "12px", textTransform: "uppercase", letterSpacing: "0.5px" }}>FREE</span>
               </div>

               <div style={{ height: "1px", background: "#e2e8f0", margin: "6px 0" }}></div>

               <div style={{ display: "flex", justifyContent: "space-between", alignItems: "baseline" }}>
                 <span style={{ fontWeight: 800, fontSize: "15px", color: "#0f172a" }}>Total Amount</span>
                 <div style={{ textAlign: "right" }}>
                   <span style={{ fontSize: "26px", fontWeight: 900, color: "#0f172a", letterSpacing: "-0.5px" }}>{formatMoney(grandTotalAmount)}</span>
                   <p style={{ margin: "2px 0 0 0", fontSize: "11px", color: "#94a3b8" }}>Inclusive of GST details</p>
                 </div>
               </div>
             </div>

           </div>
         </div>

       </div>

       {/* Operational Classification Footer Banner */}
       <div style={{ textAlign: "center", marginTop: "40px", paddingTop: "24px", borderTop: "1px dashed #cbd5e1" }}>
         <p style={{ margin: 0, fontSize: "11px", color: "#94a3b8", fontFamily: "var(--mono)", letterSpacing: "0.3px", textTransform: "uppercase" }}>
           Document Classification: Secure Customer Invoice Ledger Record — GrocerSync Automated System Audit Tracking
         </p>
       </div>

     </div>
   </>
 );
}