import React,{ useEffect, useMemo, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { axios } from "../../api/axiosInstance";
import { createPurchaseList } from "../../api/purchaseApi";
import type {
 ShoppingListItemDTO,
 ProductPriceComparisonDTO,
 StoreDTO,
 PriceComparisonRequestDTO,
 StorePriceDTO,
 PromotionDTO
} from "../../types/ShoppingListTypes";
import { formatDateTime } from "../../utils/format";
import { CartesianGrid, Legend, Line, LineChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import { BudgetAPI } from "../../api/budgetApi";
import { SustainabilityApi } from "../../api/sustainabilityApi";

function Icon({ name, size = 18 }: { name: "plus" | "minus" | "trash" | "x" | "sort" | "chevron-down" | "trendingup" | "info"; size?: number }) {
 const iconMap = {
   plus: "bi-plus-lg",
   minus: "bi-dash-lg",
   trash: "bi-trash3",
   x: "bi-x-lg",
   sort: "bi-filter-left",
   "chevron-down": "bi-chevron-down",
   trendingup: "bi-graph-up-arrow",
   info: "bi-info-circle"
 };
 return <i className={`bi ${iconMap[name]}`} style={{ fontSize: size, lineHeight: 1 }}></i>;
}

export default function PriceComparisonPage() {
 const { listId } = useParams<{ listId: string }>();
 const navigate = useNavigate();
 const [items, setItems] = useState<ShoppingListItemDTO[]>([]);
 const [allStores, setAllStores] = useState<StoreDTO[]>([]);
 const [comparisonResults, setComparisonResults] = useState<ProductPriceComparisonDTO[]>([]);
 const [visibleStoreIds, setVisibleStoreIds] = useState<number[]>([]);
 const [chosenStoreByProdId, setChosenStoreByProdId] = useState<Record<number, number>>({});
 const [sortBy, setSortBy] = useState<string>("name");
 const [loading, setLoading] = useState(true);
 const [activeNotificationItem,setActiveNotificationItem]= useState<number|null>(null);
 const [thresholdValue,setThresholdValue] =useState<string>("");
 const [similarProducts, setSimilarProducts] = useState<Record<number, any[]>>({});
 const [trendModal, setTrendModal] = useState<{ isOpen: boolean, data: any[], productName: string }>({
   isOpen: false,
   data: [],
   productName: ""
 });
  const [ecoModal, setEcoModal] = useState<{ isOpen: boolean, productId: number, productName: string }>({
    isOpen: false,
    productId: 0,
    productName: ""
  });
  
  const [ecoInfo, setEcoInfo] = useState<any[]>([]);

  const formatMoney = (val: number) => `₹${val}`;
  const formatDate = (dateStr: string) => new Date(dateStr).toLocaleTimeString([], { hour: '2-digit', minute: '2-digit' });

  
  const [userRemainingBudget, setUserRemainingBudget] = useState<number>(0);

  const [isRecurring, setIsRecurring] = useState(false); 

const [userSpentAmount, setUserSpentAmount] = useState(0);
const [userBudgetAmount, setUserBudgetAmount] = useState(0);

const [showRecurringModal, setShowRecurringModal] = useState(false);

const [recurringType, setRecurringType] = useState("WEEKLY");

const [recurringFrequency, setRecurringFrequency] = useState(1);

const [recommendations, setRecommendations] = useState<any>(null); 
const [loadingRecommendations, setLoadingRecommendations] =  useState(false);

const [removeRecurring, setRemoveRecurring] = useState(false);

 const calculateEffectivePrice = (price: number, quantity: number, promotion?: PromotionDTO | null) => {
   if (!promotion) return price * quantity;
   const type = promotion.type as string;
   switch (type) {
     case "FLAT_DISCOUNT":
       return (price * (1 - (promotion.percentage || 0) / 100)) * quantity;
     case "BUY_1_GET_1":
       return price * Math.ceil(quantity / 2);
     case "BUY_2_GET_OFF": {
       const setsOfTwo = Math.floor(quantity / 2);
       const remainder = quantity % 2;
       const discountedSetPrice = (price * 2) * (1 - (promotion.percentage || 0) / 100);
       return (setsOfTwo * discountedSetPrice) + (remainder * price);
     }
     case "BUY_3_GET_OFF": {
       const setsOfThree = Math.floor(quantity / 3);
       const remainder = quantity % 3;
       const discountedSetPrice = (price * 3) * (1 - (promotion.percentage || 0) / 100);
       return (setsOfThree * discountedSetPrice) + (remainder * price);
     }
     default:
       return price * quantity;
   }
 };

 const buildCheckoutPayload = () => {
   return items
     .filter((item) => chosenStoreByProdId[item.product.id])
     .map((item) => {
       const selectedStoreId = chosenStoreByProdId[item.product.id];
       const data = getPriceData(selectedStoreId, item.product.id);
       const originalPrice = data?.price || 0;
       const totalEffectivePrice = calculateEffectivePrice(originalPrice, item.quantity, data?.promotion);
       const effectiveUnitPrice = item.quantity > 0 ? totalEffectivePrice / item.quantity : originalPrice;
       return {
         productId: item.product.id,
         storeId: selectedStoreId,
         quantity: item.quantity,
         priceAtPurchase: effectiveUnitPrice,
       };
     });
 };


  const handleMarkRecurring = async () => {
    try {
      await axios.put(`/shoppinglists/${listId}/recurring`, {
        recurringType,
        recurringFrequency
      });

      // Close modal
      setShowRecurringModal(false);

      // Mark as recurring in UI
      setIsRecurring(true);
    } catch (err) {
      console.error(err);
      alert("Failed to mark recurring list");
    }
  };

const getPriceData = (storeId: number, productId: number): StorePriceDTO | null => {
 const productData = comparisonResults.find(r => r.productId === productId);
 const data = productData?.prices.find(p => p.storeId === storeId) || null;
 
 if (data && data.price !== undefined) {
   data.price = parseFloat(Number(data.price).toFixed(2));
 }
 return data;
};
 const handleSetNotificationThreshold = async (itemId: number) => {
 const parsedThreshold = parseFloat(thresholdValue);
 
 if (isNaN(parsedThreshold) || parsedThreshold < 0) {
   alert("Please enter a valid numeric value.");
   return;
 }

 try {
   await axios.patch(`/shoppinglists/items/${itemId}/threshold`, null, {
     params: { threshold: parsedThreshold }
   });
   
   alert("Notification alert criteria saved successfully!");
   setActiveNotificationItem(null); // Close input field
   setThresholdValue("");           // Clear value
 } catch (err) {
   console.error("Failed to apply alert rules:", err);
   alert("Could not process request configurations. Please try again.");
 }
};

 useEffect(() => {
   const initData = async () => {
     try {
       setLoading(true);
       const [storesRes, listRes] = await Promise.all([
         axios.get("/shoppinglists/stores"),
         axios.get(`/shoppinglists/${listId}`)
       ]);
       setAllStores(storesRes.data);
       setItems(listRes.data.shoppingListItems||[]);
       setIsRecurring(listRes.data.recurring)
       console.log(isRecurring)
       if (storesRes.data.length > 0) {
         setVisibleStoreIds(storesRes.data.slice(0, 3).map((s: StoreDTO) => s.id));
       }
     } catch (err) { console.error(err); } finally { setLoading(false); }
   };
   initData();
 }, [listId]);

useEffect(() => {  const fetchBudget = async () => {    try {    
    const res = await BudgetAPI.getBudgetSummary("MONTHLY"); 
         setUserRemainingBudget(res.data?.remainingBudget||0);  
             setUserSpentAmount(res.data?.spentAmount||0);  
                 setUserBudgetAmount(res.data?.budgetAmount||0);   
                 } catch (err) {  
                      console.error("Failed to fetch budget");   

                  }  };  fetchBudget(); }, []);

useEffect(() => {
 const fetchComparison = async () => {
   if (items.length === 0 || visibleStoreIds.length === 0) {
     setChosenStoreByProdId({});
     setComparisonResults([]);
     return;
   };
   try {
     const pids = items.map(it => it.product?.id).filter(id => id) as number[];
     const res = await axios.post(`/inventory/pricecomp`, { productIds: pids, storeIds: visibleStoreIds });
     setComparisonResults(res.data);

     setChosenStoreByProdId((prevSelections) => {
       const newSelections = { ...prevSelections };
       
       res.data.forEach((prod: ProductPriceComparisonDTO) => {
         const currentSelection = newSelections[prod.productId];
         const isCurrentStillVisible = currentSelection && visibleStoreIds.includes(currentSelection);

         if (!isCurrentStillVisible) {
           const inStockPrices = prod.prices.filter(p => p.stockQuantity > 0);
           const source = inStockPrices.length > 0 ? inStockPrices : prod.prices;
           
           if (source.length > 0) {
             const cheapest = source.reduce((prev: StorePriceDTO, curr: StorePriceDTO) => {
               const pEff = calculateEffectivePrice(prev.price, 1, prev.promotion);
               const cEff = calculateEffectivePrice(curr.price, 1, curr.promotion);
               return pEff < cEff ? prev : curr;
             });
             newSelections[prod.productId] = cheapest.storeId;
           }
         }
       });
       return newSelections;
     });
   } catch (err) { console.error(err); }
 };
 fetchComparison();
}, [items, visibleStoreIds]); 


 useEffect(() => {
  const fetchSimilar = async () => {
    
    // get out of stock items
    const outOfStockItems = items.filter((it) => {
      const status = getAggregateStatus(it.product.id, it.quantity);
      return status?.label === "LOW STOCK";
    });
    console.log(outOfStockItems);
    // nothing out of stock
    if (outOfStockItems.length === 0) {
      setSimilarProducts({});
      return;
    }
    try {
      const result: Record<number, any[]> = {};
      await Promise.all(
        outOfStockItems.map(async (it) => {
          const res = await axios.get("/grocsync/searchcatg", {
            params: {
              category: it.product.category
            }
          });
          console.log("SIMILAR PRODUCTS:", res.data);
          const outOfStockIds = outOfStockItems.map((it: any) => it.product.id);
          result[it.product.id] = res.data
            .filter((p: any) => !outOfStockIds.includes(p.id))
            .slice(0, 4);
        })
      );
      setSimilarProducts(result);
      console.log("SIMILAR PRODUCTS:", result);
    } catch (err) {
      console.error("Similar products fetch failed:", err);
    }
  };
  if (comparisonResults.length > 0) {
    fetchSimilar();
  }
}, [comparisonResults, items]);

  const handleAddSimilarToList = async(productId:number) => {
    console.log("Calling", `/shoppinglists/${listId}/items/${productId}`);
    try{
      await axios.post(`/shoppinglists/${listId}/items/${productId}`);
      
      const updatedList = await axios.get(`/shoppinglists/${listId}`);
      setItems(updatedList.data.shoppingListItems);
      
      alert("Added to list!");
    }catch(err)
    {
      console.error("Failed to add item:", err);
    }
  }


 const handleUpdateQty = async (itemId: number, newQty: number) => {
   if (newQty < 1) return;
   try {
     await axios.put(`/shoppinglists/items/${itemId}/quantity`, null, { params: { qty: newQty } });
     setItems(prev => prev.map(it => it.id === itemId ? { ...it, quantity: newQty } : it));
   } catch (err) { console.error(err); }
 };

 const handleShowTrend = async (productId: number, productName: string) => {
   try {
     const payload = { productId, storeIds: visibleStoreIds };
     const res = await axios.post(`purchaselists/trend`, payload);
     setTrendModal({ isOpen: true, data: res.data, productName });
   } catch (err) { console.error("Trend fetch failed", err); }
 };

const chartData = useMemo(() => {
 if (!trendModal.data || trendModal.data.length === 0) return [];

 const dateMap: Record<string, any> = {};
 const currentTimestamp = new Date().toISOString();

 trendModal.data.forEach(store => {
   if (!store.history || store.history.length === 0) {
     const startOfGraph = new Date().toISOString();
     if (!dateMap[startOfGraph]) dateMap[startOfGraph] = { date: startOfGraph };
     dateMap[startOfGraph][store.storeName] = 0;
   } else {
     const sortedHistory = [...store.history].sort((a: any, b: any) =>
       new Date(a.date).getTime() - new Date(b.date).getTime()
     );

     const firstEntryDate = sortedHistory[0].date;
     if (!dateMap[firstEntryDate]) dateMap[firstEntryDate] = { date: firstEntryDate };
     dateMap[firstEntryDate][store.storeName] = 0;

     store.history.forEach((point: any) => {
       const timestamp = point.date;
       if (!dateMap[timestamp]) dateMap[timestamp] = { date: timestamp };
       dateMap[timestamp][store.storeName] = point.price;
     });

     const lastKnownPrice = sortedHistory[sortedHistory.length - 1].price;
     if (!dateMap[currentTimestamp]) dateMap[currentTimestamp] = { date: currentTimestamp };
     dateMap[currentTimestamp][store.storeName] = lastKnownPrice;
   }
 });

 return Object.values(dateMap).sort((a: any, b: any) =>
   new Date(a.date).getTime() - new Date(b.date).getTime()
 );
}, [trendModal.data]);


 const handleDeleteItem = async (itemId: number) => {
   if (!window.confirm("Delete this item?")) return;
   try {
     await axios.delete(`/shoppinglists/items/${itemId}`);
     setItems(prev => prev.filter(it => it.id !== itemId));
   } catch (err) { console.error(err); }
 };

 const handleShowEco = async(productId: number, productName: string) => {
  const res = await SustainabilityApi.getEcoFriendlyProducts(0);
  if(res.success)
  {
    const matches = res.data.filter((item: any) => item.productId === productId);
    setEcoInfo(matches);
  }
  setEcoModal({isOpen: true,productId, productName})
 }

 const handleUnmarkRecurring = async () => {
 try {

   await axios.put(`/shoppinglists/${listId}/recurring/remove`);

   setIsRecurring(false);


 } catch (err) {

   console.error(err);

   alert("Failed to unmark recurring list");

 }
};

 const handleSecureCheckout = async () => {
   try {
     const checkoutData = buildCheckoutPayload();
     if (checkoutData.some((data) => !data.storeId)) {
       alert("Please assign a fullfillment store for all items before checkout.");
       return;
     }
     const response = await axios.post("/purchaselists", checkoutData);
     navigate(`/schedule/${response.data.id}`);
   } catch (error: any) {
     alert(error.response?.data?.message || "Failed to Process Checkout.");
   }
 };

const getAggregateStatus = (productId: number, userQty: number, selectedStoreId?: number) => {
 const prodData = comparisonResults.find(r => r.productId === productId);
 if (!prodData) return { label: 'SELECT STORE', color: '#64748b', bg: '#f1f5f9' };

 // 1. If ALL visible columns have 0 stock, instantly show OUT OF STOCK
 if (visibleStoreIds.length > 0) {
   const totalAvailableStock = prodData.prices
     .filter(p => visibleStoreIds.includes(p.storeId))
     .reduce((sum, p) => sum + (p.stockQuantity || 0), 0);

   if (totalAvailableStock === 0) {
     return { label: 'OUT OF STOCK', color: '#991b1b', bg: '#fef2f2' };
   }
 }

 // 2. Intercept stale selection states pointing outside current displayed indexes
 if (!selectedStoreId || !visibleStoreIds.includes(selectedStoreId)) {
   return { label: 'SELECT STORE', color: '#64748b', bg: '#f1f5f9' };
 }

 // 3. Fallback evaluation logic per specific fulfillment target store
 const storeData = prodData.prices.find(p => p.storeId === selectedStoreId);

 if (!storeData || storeData.stockQuantity === 0) 
   return { label: 'OUT OF STOCK', color: '#991b1b', bg: '#fef2f2' };

 if (storeData.stockQuantity < userQty) 
   return { label: 'LOW STOCK', color: '#9a3412', bg: '#fff7ed' };

 return { label: 'IN STOCK', color: '#166534', bg: '#f0fdf4' };
};

 const sortedItems = useMemo(() => {
   const list = [...items];
   if (sortBy === "name") return list.sort((a, b) => a.product.name.localeCompare(b.product.name));
   if (sortBy === "price-asc") {
     return list.sort((a, b) => {
       const pA = getPriceData(chosenStoreByProdId[a.product.id], a.product.id)?.price || 0;
       const pB = getPriceData(chosenStoreByProdId[b.product.id], b.product.id)?.price || 0;
       return pA - pB;
     });
   }
   return list;
 }, [items, sortBy, chosenStoreByProdId, comparisonResults]);

 const storeTotals = useMemo(() => {
  if(visibleStoreIds.length===0)return {};
   return visibleStoreIds.reduce((acc, sid) => {
     acc[sid] = items.reduce((sum, it) => {
       const data = getPriceData(sid, it.product.id);
       return sum + ((data && data.stockQuantity > 0) ? calculateEffectivePrice(data.price, it.quantity, data.promotion) : 0);
     }, 0);
     return acc;
   }, {} as Record<number, number>);
 }, [items, visibleStoreIds, comparisonResults]);

 const finalCheckoutTotal = useMemo(() => {
  if(visibleStoreIds.length ===0) return 0;
    return items.reduce((sum, it) => {
      const sid = chosenStoreByProdId[it.product.id];
      if(sid &&visibleStoreIds.includes(sid)){
       const data = sid ? getPriceData(sid, it.product.id) : null;
      if(data)
       {return sum + (data?calculateEffectivePrice(data.price,it.quantity,data.promotion) :0);}
    }
     return sum;
  }, 0);
}, [items, chosenStoreByProdId, comparisonResults,visibleStoreIds]);

  const marketValueTotal = useMemo(() => {
    if(visibleStoreIds.length===0) return 0;
    return items.reduce((sum, it) => {
      const prices = visibleStoreIds.map(sid => getPriceData(sid, it.product.id)?.price || 0).filter(p => p > 0);
      const maxPrice = prices.length > 0 ? Math.max(...prices) : 0;
      return sum + (maxPrice * it.quantity);
    }, 0);
  }, [items, visibleStoreIds, comparisonResults]);

  const chosenBaseTotal = useMemo(() => {
    return items.reduce((sum, it) => {
      const sid = chosenStoreByProdId[it.product.id];
      const data = sid ? getPriceData(sid, it.product.id) : null;
      return sum + (data?.price || 0) * it.quantity;
    }, 0);
  }, [items, chosenStoreByProdId, comparisonResults]);
 

  const fetchRecommendations = async () => {
    try {
      setLoadingRecommendations(true);
      const res = await axios.get(`/recommendations`, {
        params: {
          cartTotal : finalCheckoutTotal,
          shoppingListId: listId
        }
      });
     // console.log(res.data);

      setRecommendations(res.data);
    }
    catch (err) {
      console.error("Failed to fetch recommendations", err);
    }
    finally {
      setLoadingRecommendations(false);
    }
  };

  useEffect(() => {
    if (finalCheckoutTotal > 0) {
      fetchRecommendations();
    }
  }, [finalCheckoutTotal]);

  const calculatedRemainingBudget = (recommendations?.remainingBudget ?? 0) - finalCheckoutTotal;

  const budgetStatus = useMemo(() => {
    if (userBudgetAmount === 0) return null;
    if (finalCheckoutTotal > userBudgetAmount) {
      return { label: "BUDGET EXCEEDED", color: "#b91c1c", bg: "#fee2e2", icon: "bi-exclamation-triangle-fill" };
    }
    const usagePercent = (finalCheckoutTotal / userBudgetAmount) * 100;
    if (usagePercent >= 80) {
      return { label: "NEAR BUDGET LIMIT", color: "#9a3412", bg: "#fff7ed", icon: "bi-exclamation-circle-fill" };
    }
    return { label: "WITHIN BUDGET", color: "#166534", bg: "#f0fdf4", icon: "bi-check-circle-fill" };
   }, [userBudgetAmount, finalCheckoutTotal]);

  if (loading) return <div style={styles.loading}>Optimizing List...</div>;
  //console.log("Recommendations:", recommendations);


 return (
   <div style={styles.pageShell}>
     <div style={styles.mainContent}>
       <style>{`
         .tooltip-trigger { position: relative; cursor: pointer; display: inline-flex; align-items: center; margin-left: 6px; color: #94a3b8; }
         .tooltip-box {
           visibility: hidden; opacity: 0; position: absolute; bottom: 125%; left: 50%; transform: translateX(-50%) translateY(10px);
           background: #1e293b; color: white; padding: 10px; border-radius: 8px; font-size: 11px; width: 150px; z-index: 100;
           transition: all 0.2s; pointer-events: none; box-shadow: 0 10px 15px -3px rgba(0,0,0,0.2);
         }
         .tooltip-trigger:hover .tooltip-box { visibility: visible; opacity: 1; transform: translateX(-50%) translateY(0); }
         .btn-delete:hover { color: #dc2626 !important; }
         .checkout-hero-btn { transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1); }
         .checkout-hero-btn:hover { transform: translateY(-3px); box-shadow: 0 12px 20px -5px rgba(6, 78, 59, 0.3); background: #064e3b !important; }
       `}</style>
       <header style={styles.header}>
         <div style={styles.storeControls}>
           <div style={styles.selectWrapper}>
             <select style={styles.dropdown} onChange={(e) => setVisibleStoreIds([...visibleStoreIds, Number(e.target.value)])} value="">
               <option value="" disabled>SELECT STORE</option>
               {allStores.filter(s => !visibleStoreIds.includes(s.id)).map(s => (
                 <option key={s.id} value={s.id}>{s.name}</option>
               ))}
             </select>
             <div style={styles.selectIcon}><Icon name="chevron-down" size={14} /></div>
           </div>
          <div style={styles.badgeRow}>
          {visibleStoreIds.map(id => (
            <div key={id} style={styles.storeBadge}>
              {allStores.find(s => s.id === id)?.name}
              <button 
                onClick={() => {
                  setVisibleStoreIds(visibleStoreIds.filter(v => v !== id));
                  setChosenStoreByProdId(prev => {
                    const updated = { ...prev };
                    Object.keys(updated).forEach(productId => {
                      if (updated[Number(productId)] === id) {
                        delete updated[Number(productId)];
                      }
                    });
                    return updated;
                  });
                }} 
                style={styles.badgeClose}
              >
                <Icon name="x" size={12} />
              </button>
            </div>
          ))}
          </div>
         </div>
         {budgetStatus && (
            <div style={{ ...styles.heroBadge, backgroundColor: budgetStatus.bg, color: budgetStatus.color, border: `1px solid ${budgetStatus.color}40` }}>
              <i className= {`bi ${budgetStatus.icon}`} style={{marginRight: '6px'}}></i>
              {budgetStatus.label}
            </div>
          )}

         <div style={styles.sortGroup}>
           <Icon name="sort" size={16} />
           <select style={styles.sortSelect} value={sortBy} onChange={(e) => setSortBy(e.target.value)}>
             <option value="name">Name (A-Z)</option>
             <option value="price-asc">Price (Low to High)</option>
           </select>
         </div>
       </header>
       <div style={styles.card}>
         <table style={styles.table}>
           <thead>
             <tr>
               <th style={styles.th}>PRODUCT DETAILS</th>
               <th style={styles.thCenter}>ECO INFO</th>
               <th style={styles.thCenter}>AVAILABILITY</th>
               <th style={styles.thCenter}>QUANTITY</th>
               {visibleStoreIds.map(id => (
                 <th key={id} style={styles.th}>{allStores.find(s => s.id === id)?.name?.toUpperCase()}</th>
               ))}
               <th style={styles.th}>FULFILLMENT</th>
               <th style={styles.thCenter}>TRENDS</th>
               <th style={styles.thRight}>SUBTOTAL</th>
             </tr>
           </thead>
           <tbody>
             {sortedItems.map((it) => {
               const status = getAggregateStatus(it.product.id, it.quantity,chosenStoreByProdId[it.product.id]);
               const prices = visibleStoreIds.map(sid => {
                 const d = getPriceData(sid, it.product.id);
                 return d ? calculateEffectivePrice(d.price, 1, d.promotion) : Infinity;
               });
               const minPrice = Math.min(...prices);
               return (
                 <tr key={it.id} style={styles.tr}>
                   <td style={styles.td}>
                  <div style={styles.productCell}>
                    <div style={{ display: "flex", alignItems: "center", gap: "8px" }}>
                      <div style={styles.itemName}>{it.product.name}</div>
                      
                      <button 
                        onClick={() => {
                          setActiveNotificationItem(activeNotificationItem === it.id ? null : it.id);
                          setThresholdValue("");
                        }}
                        style={{ background: "none", border: "none", cursor: "pointer", color: activeNotificationItem === it.id ? "#0284c7" : "#94a3b8", padding: 0 }}
                        title="Set Price Alert Notification"
                      >
                        <i className={`bi ${activeNotificationItem === it.id ? 'bi-bell-fill' : 'bi-bell'}`} style={{ fontSize: "14px" }}></i>
                      </button>
                    </div>
                    
                    <div style={styles.itemUnit}>Standard Unit</div>

                    {activeNotificationItem === it.id && (
                      <div style={{ display: "flex", alignItems: "center", gap: "6px", marginTop: "8px", background: "#f8fafc", padding: "6px", borderRadius: "6px", border: "1px solid #e2e8f0", width: "fit-content" }}>
                        <input
                          type="number" 
                          placeholder="Min Discount %" 
                          value={thresholdValue}
                          onChange={(e) => setThresholdValue(e.target.value)}
                          style={{ width: "110px", padding: "4px 8px", fontSize: "11px", border: "1px solid #cbd5e1", borderRadius: "4px" }}
                        />
                        <button 
                          onClick={() => handleSetNotificationThreshold(it.id)}
                          style={{ background: "#064e3b", color: "#ffffff", border: "none", padding: "4px 8px", borderRadius: "4px", fontSize: "11px", fontWeight: 700, cursor: "pointer" }}
                        >
                          Set
                        </button>
                      </div>
                    )}
                  </div>
                  </td>

                  {/* ECO Button */}
                  <td style={styles.tdCenter}>
                    <button onClick={() => handleShowEco(it.product.id, it.product.name)}
                    style={{background:'none', border:'none', cursor:'pointer', color:'#28a745'}}
                    >🌿</button>
                  </td>

                   <td style={styles.tdCenter}>
                     {status && <span style={{ ...styles.statusBadge, backgroundColor: status?.bg || '#f1f5f9', color: status?.color || '#64748b' }}>{status?.label || 'SELECT STORE'}</span>}
                   </td>
                   <td style={styles.tdCenter}>
                     <div style={styles.qtyRow}>
                       <div style={styles.qtyPicker}>
                         <button onClick={() => handleUpdateQty(it.id, it.quantity - 1)} style={styles.qtyBtn}><Icon name="minus" size={12} /></button>
                         <span style={styles.qtyValue}>{it.quantity}</span>
                         <button onClick={() => handleUpdateQty(it.id, it.quantity + 1)} style={styles.qtyBtn}><Icon name="plus" size={12} /></button>
                       </div>
                       <button onClick={() => handleDeleteItem(it.id)} className="btn-delete" style={styles.deleteIcon}><Icon name="trash" size={16} /></button>
                     </div>
                   </td>
                   {visibleStoreIds.map(id => {
                     const data = getPriceData(id, it.product.id);
                     const isOutOfStock = !data || data.stockQuantity === 0;
                     const basePrice = data?.price ? Number(data.price): 0;
                     const discountedUnitPrice = data ? parseFloat(calculateEffectivePrice(basePrice, 1, data.promotion).toFixed(2)) : 0;
                     const hasDiscount = !!data?.promotion && discountedUnitPrice < basePrice;
                     const isBest = data && discountedUnitPrice === minPrice && !isOutOfStock;
                     return (
                       <td key={id} style={styles.td}>
                         <div style={{ display: 'flex', flexDirection: 'column', alignItems: 'flex-start' }}>
                           <div style={{ display: 'flex', alignItems: 'center', gap: '6px' }}>
                             {isOutOfStock ? <span style={styles.mutedText}>—</span> : (
                               <>
                                 {hasDiscount && <span style={styles.strikeMRP}>{formatMoney(basePrice)}</span>}
                                 <span style={{ fontWeight: isBest ? 800 : 500, color: isBest ? "#16a34a" : "#475569" }}>{formatMoney(discountedUnitPrice)}</span>

                                 {data &&(
                                  <div className="tooltip-trigger">
                                    <Icon name="info" size={14}/>
                                    <div className="tooltip-box">
                                      <strong>{data.storeName}</strong><br/>
                                      Stock: {data.stockQuantity}<br/>
                                      <small>Updated: {formatDateTime(data.lastUpdated)}</small>
                                    </div>
                                  </div>
                                 )}
                               </>
                             )}
                           </div>
                           {data?.promotion && (
                             <div style={styles.darkGreenBadge}>
                               {(data.promotion.type as string) === 'B1G1' ? 'BUY 1 GET 1' : 
                                (data.promotion.type as string) === 'FLAT_DISCOUNT' ? `${data.promotion.percentage}% OFF` :
                                (data.promotion.type as string).replace(/_/g, ' ')}
                             </div>
                           )}
                         </div>
                       </td>
                     );
                   })}
                   <td style={styles.td}>
                  <select 
                    style={styles.innerSelect} 
                    value={chosenStoreByProdId[it.product.id] || ""} 
                    onChange={(e) => setChosenStoreByProdId({ ...chosenStoreByProdId, [it.product.id]: Number(e.target.value) })}
                  >
                    <option value="" disabled>Select Store</option>
                    {allStores
                      .filter(s => visibleStoreIds.includes(s.id))
                      .map(s => {
                        const storeData = getPriceData(s.id, it.product.id);
                      
                        const isUnavailable = !storeData || storeData.stockQuantity === 0;

                        return (
                          <option
                            key={s.id}
                            value={s.id}
                            disabled={isUnavailable}
                          >
                            {s.name} {isUnavailable ? "(OUT OF STOCK)" : ""}
                          </option>
                        );
                      })}
                  </select>
                  </td>
                   <td style={styles.tdCenter}>
                     <button onClick={() => handleShowTrend(it.product.id, it.product.name)} style={{ background: 'none', border: 'none', cursor: 'pointer', color: '#64748b' }}><Icon name="trendingup" size={16} /></button>
                   </td>
                   <td style={styles.tdRight}>
                    {chosenStoreByProdId[it.product.id] ? (
                      (() => {
                        const data = getPriceData(chosenStoreByProdId[it.product.id], it.product.id);
                       
                        if (!data) return <span style={styles.mutedText}>—</span>;
                        
                        return (
                          <span style={{ fontWeight: 800 }}>
                            {formatMoney(parseFloat(calculateEffectivePrice(Number(data.price), it.quantity, data.promotion).toFixed(2)))}
                          </span>
                        );
                      })()
                    ) : "0"}
                    </td>

          
                 </tr>
               );
             })}
           </tbody>
           <tfoot>
             <tr style={styles.totalRow}>
               <td colSpan={4} style={styles.totalLabel}>Store Aggregate </td>
               {visibleStoreIds.map(id => (<td key={id} style={styles.totalAmountColumn}>{formatMoney(storeTotals[id] ||0)}</td>))}
               <td colSpan={2}></td>
               <td style={styles.tdRight}><div style={{ fontWeight: 800, color: "#0f172a" }}>{formatMoney(finalCheckoutTotal)}</div></td>
             </tr>
           </tfoot>
         </table>
       </div>

        {/* RECOMMENDATIONS FOR ALTERNATIVE PRODUCTS */}

        {recommendations && recommendations.alternatives && 
        Object.keys(recommendations.alternatives).length > 0 && (
        <section style={{ marginTop: '48px' }}>

          {/* Budget Bar */}
          <div style={{
            display: 'flex', gap: '24px', alignItems: 'center',
            background: '#fff', borderRadius: '16px',
            border: '1px solid #e2e8f0', padding: '20px 28px',
            marginBottom: '28px', flexWrap: 'wrap'
          }}>
            <div>
              <div style={{ fontSize: '0.7rem', color: '#94a3b8', fontWeight: 700 }}>CART TOTAL</div>
              <div style={{ fontSize: '1.2rem', fontWeight: 900, color: '#0f172a' }}>
                {/* ₹{recommendations.cartTotal} */}
                ₹{Math.round(finalCheckoutTotal)}
              </div>
            </div>
            <div>
              <div style={{ fontSize: '0.7rem', color: '#94a3b8', fontWeight: 700 }}>REMAINING BUDGET</div>
              <div style={{ fontSize: '1.2rem', fontWeight: 900, color: '#059669' }}>
                {/* ₹{recommendations.remainingBudget} */}
                {/* ₹{userRemainingBudget} */}
                ₹{Math.max(0, Math.round(calculatedRemainingBudget))}
              </div>
            </div>
            {/* {recommendations.cartTotal > recommendations.remainingBudget && ( */}
            {finalCheckoutTotal > userBudgetAmount && (
              <div style={{
                background: '#fee2e2', color: '#b91c1c',
                padding: '8px 16px', borderRadius: '10px',
                fontWeight: 800, fontSize: '0.8rem'
              }}>
                ⚠ Over Budget
              </div>
            )}
          </div>

          <h2 style={{ fontSize: '1.3rem', fontWeight: 900, color: '#0f172a', marginBottom: '24px' }}>
            Similar Items Available
          </h2>

          {/* Two Column Layout */}
          <div style={{ display: 'flex', gap: '32px', alignItems: 'flex-start' }}>

            {/* LEFT — Out of Stock */}
            {items.some(item => {
              const alts = recommendations.alternatives[item.product.id];
              return alts && alts.length > 0 && alts[0].reason === 'OUT_OF_STOCK';
            }) && (
              <div style={{ flex: 1 }}>
                <div style={{
                  display: 'flex', alignItems: 'center', gap: '10px',
                  marginBottom: '20px'
                }}>
                  <span style={{
                    background: '#fef2f2', color: '#991b1b',
                    padding: '6px 14px', borderRadius: '8px',
                    fontWeight: 900, fontSize: '0.8rem'
                  }}>
                    <i className="bi bi-exclamation-triangle-fill" style = {{marginRight:'6px'}}></i> Out of Stock
                  </span>
                  <div style={{ flex: 1, height: '1px', background: '#fecaca' }}></div>
                </div>

                {items.map(item => {
                  const alts = recommendations.alternatives[item.product.id];
                  if (!alts || alts.length === 0) return null;
                  if (alts[0].reason !== 'OUT_OF_STOCK') return null;
                  return (
                    <div key={item.product.id} style={{ marginBottom: '28px' }}>
                      <h4 style={{
                        fontSize: '0.85rem', fontWeight: 800,
                        color: '#334155', marginBottom: '12px'
                      }}>
                        Alternatives for {item.product.name}
                      </h4>
                      <div style={{ display: 'flex', gap: '12px', flexWrap: 'wrap' }}>
                        {alts.filter((alt:any, index:number, self: any[]) =>
                          index === self.findIndex((a:any) => a.productId === alt.productId)
                        ).map((alt:any) => (
                        
                          <div key={alt.productId} style={{
                            background: '#fff', borderRadius: '14px',
                            border: '1px solid #fecaca', padding: '14px',
                            width: '160px',
                            boxShadow: '0 1px 3px rgba(0,0,0,0.06)'
                          }}>
                            <div style={{
                              width: '100%', height: '90px',
                              background: '#f1f5f9', borderRadius: '8px',
                              marginBottom: '10px', overflow: 'hidden'
                            }}>
                              <img
                                src={require(`../../assets/${alt.productId}.png`)}
                                alt={alt.productName}
                                style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                                onError={(e) => {
                                  (e.target as HTMLImageElement).style.display = 'none';
                                  (e.target as HTMLImageElement).parentElement!.innerHTML =
                                    `<div style="display:flex;align-items:center;justify-content:center;height:100%;font-size:1.5rem">🛒</div>`;
                                }}
                              />
                            </div>
                            <div style={{ fontWeight: 700, fontSize: '0.85rem', marginBottom: '2px' }}>
                              {alt.productName}
                            </div>
                            <div style={{ color: '#059669', fontWeight: 800, fontSize: '0.85rem', marginBottom: '2px' }}>
                              ₹{alt.price}
                            </div>
                            <div style={{ fontSize: '0.65rem', color: '#94a3b8', marginBottom: '10px' }}>
                              {alt.stock} in stock
                            </div>
                            <button
                              onClick={() => handleAddSimilarToList(alt.productId)}
                              style={{
                                width: '100%', padding: '7px',
                                borderRadius: '7px', border: '1px solid #064e3b',
                                background: 'none', color: '#064e3b',
                                fontWeight: 700, cursor: 'pointer',
                                fontSize: '0.75rem', marginBottom: '6px'
                              }}
                            >
                              + Add to List
                            </button>
                            <button
                              onClick={() => navigate(`/products/${alt.productId}`)}
                              style={{
                                width: '100%', padding: '7px',
                                borderRadius: '7px', border: '1px solid #cbd5e1',
                                background: 'none', color: '#64748b',
                                fontWeight: 700, cursor: 'pointer', fontSize: '0.75rem'
                              }}
                            >
                              View Product
                            </button>
                          </div>
                        ))}
                      </div>
                    </div>
                  );
                })}
              </div>
            )}

            {/* Divider — only show if both columns exist */}
            {items.some(item => {
              const alts = recommendations.alternatives[item.product.id];
              return alts && alts.length > 0 && alts[0].reason === 'OUT_OF_STOCK';
            }) && items.some(item => {
              const alts = recommendations.alternatives[item.product.id];
              return alts && alts.length > 0 && alts[0].reason === 'CHEAPER';
            }) && (
              <div style={{ width: '1px', background: '#e2e8f0', alignSelf: 'stretch' }}></div>
            )}

            {/* RIGHT — Over Budget */}
            {items.some(item => {
              const alts = recommendations.alternatives[item.product.id];
              return alts && alts.length > 0 && alts[0].reason === 'CHEAPER';
            }) && (
              <div style={{ flex: 1 }}>
                <div style={{
                  display: 'flex', alignItems: 'center', gap: '10px',
                  marginBottom: '20px'
                }}>
                  <span style={{
                    background: '#fff7ed', color: '#9a3412',
                    padding: '6px 14px', borderRadius: '8px',
                    fontWeight: 900, fontSize: '0.8rem'
                  }}>
                    <i className="bi bi-cash-stack" style = {{marginRight:'6px'}}></i> Over Budget
                  </span>
                  <div style={{ flex: 1, height: '1px', background: '#fed7aa' }}></div>
                </div>

                {items.map(item => {
                  const alts = recommendations.alternatives[item.product.id];
                  if (!alts || alts.length === 0) return null;
                  if (alts[0].reason !== 'CHEAPER') return null;
                  return (
                    <div key={item.product.id} style={{ marginBottom: '28px' }}>
                      <h4 style={{
                        fontSize: '0.85rem', fontWeight: 800,
                        color: '#334155', marginBottom: '12px'
                      }}>
                        Alternatives for {item.product.name}
                      </h4>
                      <div style={{ display: 'flex', gap: '12px', flexWrap: 'wrap' }}>
                        {alts.filter((alt:any, index:number, self: any[]) =>
                          index === self.findIndex((a:any) => a.productId === alt.productId)
                        ).map((alt:any) => (
                          <div key={alt.productId} style={{
                            background: '#fff', borderRadius: '14px',
                            border: '1px solid #fed7aa', padding: '14px',
                            width: '160px',
                            boxShadow: '0 1px 3px rgba(0,0,0,0.06)'
                          }}>
                            <div style={{
                              width: '100%', height: '90px',
                              background: '#f1f5f9', borderRadius: '8px',
                              marginBottom: '10px', overflow: 'hidden'
                            }}>
                              <img
                                src={require(`../../assets/${alt.productId}.png`)}
                                alt={alt.productName}
                                style={{ width: '100%', height: '100%', objectFit: 'cover' }}
                                onError={(e) => {
                                  (e.target as HTMLImageElement).style.display = 'none';
                                  (e.target as HTMLImageElement).parentElement!.innerHTML =
                                    `<div style="display:flex;align-items:center;justify-content:center;height:100%;font-size:1.5rem">🛒</div>`;
                                }}
                              />
                            </div>
                            <div style={{ fontWeight: 700, fontSize: '0.85rem', marginBottom: '2px' }}>
                              {alt.productName}
                            </div>
                            <div style={{ color: '#059669', fontWeight: 800, fontSize: '0.85rem', marginBottom: '2px' }}>
                              ₹{alt.price}
                            </div>
                            <div style={{ fontSize: '0.65rem', color: '#94a3b8', marginBottom: '10px' }}>
                              {alt.stock} in stock
                            </div>
                            <button
                              onClick={() => handleAddSimilarToList(alt.productId)}
                              style={{
                                width: '100%', padding: '7px',
                                borderRadius: '7px', border: '1px solid #064e3b',
                                background: 'none', color: '#064e3b',
                                fontWeight: 700, cursor: 'pointer',
                                fontSize: '0.75rem', marginBottom: '6px'
                              }}
                            >
                              + Add to List
                            </button>
                            <button
                              onClick={() => navigate(`/products/${alt.productId}`)}
                              style={{
                                width: '100%', padding: '7px',
                                borderRadius: '7px', border: '1px solid #cbd5e1',
                                background: 'none', color: '#64748b',
                                fontWeight: 700, cursor: 'pointer', fontSize: '0.75rem'
                              }}
                            >
                              View Product
                            </button>
                          </div>
                        ))}
                      </div>
                    </div>
                  );
                })}
              </div>
            )}

          </div>
        </section>
        )}


       {trendModal.isOpen && (
         <div className="modal-overlay" style={styles.modalOverlay} onClick={() => setTrendModal({ ...trendModal, isOpen: false })}>
           <div className="modal-content" style={styles.modalContent} onClick={e => e.stopPropagation()}>
             <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
               <h3 style={{ margin: 0, fontWeight: 900 }}>Price Trend: {trendModal.productName}</h3>
               <button onClick={() => setTrendModal({ ...trendModal, isOpen: false })} style={{ background: 'none', border: 'none', cursor: 'pointer' }}><Icon name="x" size={24} /></button>
             </div>
             <div style={{ height: '300px', width: '100%' }}>
               <ResponsiveContainer width="100%" height="100%">
                 <LineChart data={chartData}>
                   <CartesianGrid strokeDasharray="3 3" vertical={false} />
                   <XAxis dataKey="date" tickFormatter={(t) => new Date(t).toLocaleDateString([], { month: 'short', day: 'numeric' })} />
                   <YAxis domain={['auto', 'auto']} />
                   <Tooltip labelFormatter={(l) => new Date(l).toLocaleString()} />
                   <Legend />
                   {visibleStoreIds.map((sid, idx) => {
                     const name = allStores.find(s => s.id === sid)?.name;
                     return name ? <Line key={sid} type="monotone" dataKey={name} stroke={["#064e3b", "#1e293b", "#059669"][idx % 3]} strokeWidth={3} dot={{ r: 4 }} connectNulls /> : null;
                   })}
                 </LineChart>
               </ResponsiveContainer>
             </div>
           </div>
         </div>
       )}

        {ecoModal.isOpen && (
          <div className="modal-overlay" style={styles.modalOverlay} onClick={() => setEcoModal({ ...ecoModal, isOpen: false })}>
            <div className="modal-content" style={{...styles.modalContent, maxHeight: '80vh', overflowY: 'auto'}} onClick={e => e.stopPropagation()}>
              <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '20px' }}>
                <h3 style={{ margin: 0, fontWeight: 900 }}>Eco Info: {ecoModal.productName}</h3>
                <button onClick={() => setEcoModal({ ...ecoModal, isOpen: false })} style={{ background: 'none', border: 'none', cursor: 'pointer' }}><Icon name="x" size={24} /></button>
              </div>
              {ecoInfo.length > 0 ? (
                <div style={{ display: "flex", flexDirection: "column", gap: "16px" }}>
                  {ecoInfo.map((info: any, idx: number) => {
                    // Determine semantic badge color configurations matching the platform design theme
                    const isExcellent = info.sustainabilityScore >= 75;
                    const isModerate = info.sustainabilityScore >= 50;
                    
                    const scoreBg = isExcellent ? '#ecfdf5' : isModerate ? '#fff7ed' : '#fef2f2';
                    const scoreColor = isExcellent ? '#065f46' : isModerate ? '#9a3412' : '#991b1b';
                    const scoreBorder = isExcellent ? '#d1fae5' : isModerate ? '#ffedd5' : '#fee2e2';

                    return (
                      <div key={idx} style={{
                        background: '#ffffff',
                        borderRadius: '16px',
                        border: '1px solid #e2e8f0',
                        padding: '20px',
                        boxShadow: '0 1px 3px rgba(0,0,0,0.02)'
                      }}>
                        {/* Header Row */}
                        <div style={{ display: 'flex', justifyContent: 'space-between', alignItems: 'center', marginBottom: '16px' }}>
                          <strong style={{ fontSize: '1.05rem', fontWeight: 800, color: '#0f172a' }}>
                            {info.storeName || `Store ${idx + 1}`}
                          </strong>
                          <span style={{
                            backgroundColor: scoreBg,
                            color: scoreColor,
                            border: `1px solid ${scoreBorder}`,
                            borderRadius: '30px',
                            padding: '6px 14px',
                            fontSize: '0.85rem',
                            fontWeight: 800,
                            display: 'inline-flex',
                            alignItems: 'center'
                          }}>
                            Score: {info.sustainabilityScore}/100
                          </span>
                        </div>

                        {/* Details Grid */}
                        <div style={{ 
                          display: 'grid', 
                          gridTemplateColumns: 'repeat(auto-fit, minmax(140px, 1fr))', 
                          gap: '12px',
                          fontSize: '0.85rem', 
                          color: '#475569' 
                        }}>
                          <div style={{ background: '#f8fafc', padding: '12px', borderRadius: '10px', border: '1px solid #f1f5f9' }}>
                            <span style={{ color: '#94a3b8', display: 'block', fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', marginBottom: '4px' }}>Packaging</span>
                            <strong style={{ color: '#1e293b', fontWeight: 700 }}> {info.packagingType || "N/A"}</strong>
                          </div>

                          <div style={{ background: '#f8fafc', padding: '12px', borderRadius: '10px', border: '1px solid #f1f5f9' }}>
                            <span style={{ color: '#94a3b8', display: 'block', fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', marginBottom: '4px' }}>Recyclable</span>
                            <strong style={{ color: info.isRecyclable ? '#16a34a' : '#dc2626', fontWeight: 700 }}>
                              {info.isRecyclable ? "Yes" : "No"}
                            </strong>
                          </div>

                          <div style={{ background: '#f8fafc', padding: '12px', borderRadius: '10px', border: '1px solid #f1f5f9' }}>
                            <span style={{ color: '#94a3b8', display: 'block', fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', marginBottom: '4px' }}>Eco Label</span>
                            <strong style={{ color: '#1e293b', fontWeight: 700 }}> {info.ecoLabel || "None"}</strong>
                          </div>

                          <div style={{ background: '#f8fafc', padding: '12px', borderRadius: '10px', border: '1px solid #f1f5f9' }}>
                            <span style={{ color: '#94a3b8', display: 'block', fontSize: '0.75rem', fontWeight: 700, textTransform: 'uppercase', marginBottom: '4px' }}>Rating Benchmark</span>
                            <strong style={{ color: scoreColor, fontWeight: 700 }}>
                              {isExcellent ? '🌿 Excellent' : isModerate ? 'Moderate' : ' Poor'}
                            </strong>
                          </div>
                        </div>
                      </div>
                    );
                  })}
                </div>
              ) : (
                <div style={{ 
                  textAlign: 'center', 
                  padding: '40px 20px', 
                  color: '#64748b', 
                  fontSize: '0.9rem',
                  background: '#f8fafc',
                  borderRadius: '16px',
                  border: '1px dashed #cbd5e1'
                }}>
                  <i className="bi bi-info-circle" style={{ fontSize: '1.5rem', display: 'block', marginBottom: '8px', color: '#94a3b8' }}></i>
                  No eco information available for this product item.
                </div>
              )}
            </div>
          </div>
          )}

        <section style={styles.billSection}>
          <div style={styles.billCard}>
            <div style={styles.billMain}>
              <div style={styles.billDetails}>
                <div style={styles.billHeader}>
                  <h2 style={styles.billTitle}>Order Summary</h2>
                  <div style={styles.heroBadge}>
                    <div style={styles.pulseDot}></div>
                    OPTIMIZED SAVINGS
                  </div>
                </div>
                <div style={styles.billBody}>
                  <div style={styles.billRow}>
                    <span style={styles.billLabel}>Market Value Total</span>
                    <span style={styles.billValue}>{formatMoney(marketValueTotal)}</span>
                  </div>
                  <div style={styles.billRow}>
                    <span style={styles.billLabel}>SmartSync Optimization</span>
                    <span style={{...styles.billValue, color: "#059669"}}>- {formatMoney((marketValueTotal - finalCheckoutTotal)>=0? parseFloat((marketValueTotal-finalCheckoutTotal).toFixed(2)):0)}</span>
                  </div>
                  <div style={styles.divider}></div>
                  <div style={styles.billRow}>
                    <span style={{...styles.billLabel, color: "#0f172a", fontWeight: 700}}>Platform Subtotal</span>
                    <span style={{...styles.billValue, color: "#0f172a", fontWeight: 800}}>{formatMoney(finalCheckoutTotal)}</span>
                  </div>
                </div>
              </div>
              <div style={styles.billAction}>
                <div style={styles.totalBlock}>
                  <span style={styles.totalLabel}>FINAL ESTIMATE</span>
                  <div style={styles.amountWrapper}>
                    <span style={styles.totalAmount}>{formatMoney(finalCheckoutTotal)}</span><br/>
                    <span style={styles.taxNote}>Incl. all applicable taxes</span>
                  </div>
                </div>


                {showRecurringModal && (

 <div
   style={styles.modalOverlay}
   onClick={() => {
 setRemoveRecurring(false);
 setShowRecurringModal(true);
}}
 >

   <div
     style={styles.recurringModal}
     onClick={(e) => e.stopPropagation()}
   >

     <h2 style={{ marginBottom: "20px" }}>
       Recurring Shopping List
     </h2>

     <div style={{ marginBottom: "18px" }}>

       <label style={styles.modalLabel}>
         Recurring Type
       </label>

       <select
         value={recurringType}
         onChange={(e) => setRecurringType(e.target.value)}
         style={styles.modalInput}
       >

         <option value="WEEKLY">Weekly</option>

         <option value="BIWEEKLY">Biweekly</option>

         <option value="MONTHLY">Monthly</option>

       </select>

     </div>

     <div style={{ marginBottom: "25px" }}>

       <label style={styles.modalLabel}>
         Repeat Count
       </label>

       <input
         type="number"
         min={1}
         value={recurringFrequency}
         onChange={(e) => setRecurringFrequency(Number(e.target.value))}
         style={styles.modalInput}
       />

     </div>

     <div
 style={{
   display: "flex",
   justifyContent: "space-between",
   alignItems: "center",
   marginTop: "20px"
 }}
>

 {/* LEFT SIDE */}

{isRecurring && (
 <label
   style={{
     display: "flex",
     alignItems: "center",
     gap: "8px",
     fontWeight: 700,
     color: "#dc2626",
     cursor: "pointer"
   }}
 >
   <input
     type="checkbox"
     checked={removeRecurring}
     onChange={(e) => setRemoveRecurring(e.target.checked)}
   />

   Unmark Recurring List
 </label>
)}




 {/* RIGHT SIDE */}

 <div
   style={{
     display: "flex",
     gap: "12px"
   }}
 >

   <button
     onClick={() => setShowRecurringModal(false)}
     style={styles.cancelBtn}
   >
     Cancel
   </button>

   <button
 onClick={async () => {

   if (removeRecurring) {

     await handleUnmarkRecurring();

   } else {

     await handleMarkRecurring();
   }

   setShowRecurringModal(false);
 }}
 style={styles.confirmRecurringBtn}
>
 Save
</button>

 </div>

</div>


     </div>

   </div>


)}

      <div>
      {/* Recurring Button */}
      <button
        onClick={() => {setShowRecurringModal(true)}}
        style={{
          ...styles.recurringBtn,
          backgroundColor: isRecurring ? "green" : "#007bff",
          color: "white"
        }}
      >
        {isRecurring ? "MARKED AS RECURRING" : "MARK AS RECURRING"}
      </button>

     
    </div>


                <button  
                  className="checkout-hero-btn"
                  onClick={handleSecureCheckout} 
                  style={styles.checkoutBtn}
                >
                  SECURE CHECKOUT
                </button>
                
              </div>
            </div>
          </div>
        </section>
      </div>
    </div>
  );
}
const styles: Record<string, React.CSSProperties> = {
 pageShell: { minHeight: "100vh", background: "#f8fafc", fontFamily: "'Inter', sans-serif" },
 mainContent: { maxWidth: "1400px", margin: "0 auto", padding: "40px 24px" },
 loading: { textAlign: "center", padding: "100px", color: "#064e3b", fontWeight: 600 },
 header: { display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "32px" },
 storeControls: { display: "flex", alignItems: "center", gap: "16px" },
 selectWrapper: { position: "relative" },
 dropdown: { appearance: "none", background: "#fff", border: "1px solid #e2e8f0", padding: "10px 20px", borderRadius: "10px", fontWeight: 700, fontSize: "0.8rem", cursor: "pointer" ,width:'100px'},
 selectIcon: { position: "absolute", right: "12px", top: "11px", pointerEvents: "none", color: "#64748b" },
 badgeRow: { display: "flex", gap: "8px" },
 storeBadge: { background: "#1e293b", color: "white", padding: "8px 14px", borderRadius: "20px", fontSize: "0.75rem", fontWeight: 700, display: "flex", alignItems: "center", gap: "8px" },
 badgeClose: { border: "none", background: "none", color: "white", cursor: "pointer" },
 sortGroup: { display: "flex", alignItems: "center", gap: "10px", background: "#fff", padding: "8px 16px", borderRadius: "10px", border: "1px solid #e2e8f0" },
 sortSelect: { border: "none", background: "none", fontWeight: 700, color: "#475569", cursor: "pointer" },
 card: { background: "#fff", borderRadius: "20px", border: "1px solid #e2e8f0", overflowX: "auto",boxSizing:"border-box", boxShadow: "0 4px 6px -1px rgba(0,0,0,0.05)",width:'1233px' },
 table: { width: "100%", borderCollapse: "collapse" },
 th: { textAlign: "left", padding: "18px 24px", background: "#f1f5f9", color: "#475569", fontSize: "0.7rem", fontWeight: 800, borderBottom: "1px solid #e2e8f0" ,whiteSpace:"nowrap"},
 thCenter: { textAlign: "center", padding: "18px 24px", background: "#f1f5f9", color: "#475569", fontSize: "0.7rem", fontWeight: 800, borderBottom: "1px solid #e2e8f0" ,whiteSpace:"nowrap"},
 thRight: { textAlign: "right", padding: "18px 24px", background: "#f1f5f9", color: "#475569", fontSize: "0.7rem", fontWeight: 800, borderBottom: "1px solid #e2e8f0" ,whiteSpace:"nowrap"},
 tr: { borderBottom: "1px solid #f1f5f9" },
 td: { padding: "18px 24px", verticalAlign: "middle" },
 tdCenter: { textAlign: "center", verticalAlign: "middle" },
 tdRight: { textAlign: "right", padding: "18px 24px" },
 productCell: { display: "flex", flexDirection: "column" },
 itemName: { fontWeight: 700, color: "#0f172a" },
 itemUnit: { fontSize: "0.7rem", color: "#94a3b8" },
 statusBadge: { padding: "4px 10px", borderRadius: "6px", fontSize: "0.65rem", fontWeight: 900 },
 qtyRow: { display: "flex", alignItems: "center", justifyContent: "center", gap: "10px" },
 qtyPicker: { display: "flex", alignItems: "center", background: "#f1f5f9", padding: "4px", borderRadius: "8px" },
 qtyBtn: { background: "#fff", border: "none", borderRadius: "6px", width: "24px", height: "24px", cursor: "pointer" },
 qtyValue: { padding: "0 10px", fontWeight: 700, fontSize: "0.9rem" },
 deleteIcon: { background: "none", border: "none", color: "#cbd5e1", cursor: "pointer" },
 innerSelect: { padding: "8px", borderRadius: "8px", border: "1px solid #e2e8f0", fontSize: "0.8rem", width: "130px" },
 strikeMRP: { textDecoration: 'line-through', color: '#94a3b8', fontSize: '0.8rem', marginRight: '4px' },
 darkGreenBadge: { fontSize: '0.6rem', background: '#064e3b', color: '#fff', padding: '3px 8px', borderRadius: '5px', marginTop: '4px', fontWeight: 800, whiteSpace: 'nowrap' },
 totalRow: { background: "#fafafa", borderTop: "2px solid #e2e8f0" },
 totalLabel: { padding: "20px", fontWeight: 800, color: "#64748b", textTransform: "uppercase" },
 totalAmountColumn: { fontWeight: 800, color: "#16a34a", padding: "20px", textAlign: "left" },
 modalOverlay: { position: 'fixed', top: 0, left: 0, right: 0, bottom: 0, background: 'rgba(0,0,0,0.5)', display: 'flex', alignItems: 'center', justifyContent: 'center', zIndex: 1000 },
 modalContent: { background: '#fff', padding: '30px', borderRadius: '24px', width: '90%', maxWidth: '800px' },
 mutedText: { color: "#cbd5e1" },
 billSection: { marginTop: "50px", marginBottom: "50px" },
 billCard: { background: "#fff", borderRadius: "30px", border: "1px solid #e2e8f0", overflow: "hidden", boxShadow: "0 25px 50px -12px rgba(0, 0, 0, 0.08)" },
 billMain: { display: "flex", flexWrap: "wrap" },
 billDetails: { flex: 1, padding: "50px", minWidth: "320px" },
 billHeader: { display: "flex", alignItems: "center", justifyContent: "space-between", marginBottom: "40px" },
 billTitle: { fontSize: "1.8rem", fontWeight: 900, color: "#0f172a", margin: 0 },
 billBody: { display: "flex", flexDirection: "column", gap: "20px", marginTop: "30px" },
 billRow: { display: "flex", justifyContent: "space-between", alignItems: "center" },
 billLabel: { fontSize: "1rem", color: "#64748b", fontWeight: 500 },
 billValue: { fontSize: "1.1rem", fontWeight: 700, color: "#334155" },
 divider: { height: "1px", background: "#f1f5f9", margin: "10px 0" },
 billAction: { flex: "0 0 420px", padding: "50px", background: "#f8fafc", display: "flex", flexDirection: "column", justifyContent: "center", borderLeft: "1px solid #f1f5f9" },
 totalBlock: { textAlign: "right", marginBottom: "40px" },
 amountWrapper: { marginTop: "8px" },
 totalAmount: { fontSize: "3.5rem", fontWeight: 900, color: "#064e3b", lineHeight: "1" },
 checkoutBtn: { background: "#064e3b", color: "white", border: "none", padding: "24px", borderRadius: "18px", fontWeight: 900, fontSize: "1.1rem", cursor: "pointer", width: "100%" },
 heroBadge: { background: "#ecfdf5", color: "#065f46", padding: "8px 16px", borderRadius: "30px", fontSize: "0.75rem", fontWeight: 800, display: "flex", alignItems: "center", gap: "10px", border: "1px solid #d1fae5" },
 pulseDot: { width: "8px", height: "8px", background: "#10b981", borderRadius: "50%", boxShadow: "0 0 0 4px rgba(16, 185, 129, 0.2)" }
,

 recurringBtn: {
 background: "#fff",
 color: "#064e3b",
 border: "2px solid #064e3b",
 padding: "18px",
 borderRadius: "18px",
 fontWeight: 900,
 fontSize: "1rem",
 cursor: "pointer",
 width: "100%",
 marginBottom: "14px"
},
  modal: {
    background: "#fff",
    padding: "20px",
    border: "1px solid #ccc",
    borderRadius: "5px",
    marginTop: "10px"
  }

,

recurringModal: {
 background: "#fff",
 padding: "30px",
 borderRadius: "24px",
 width: "90%",
 maxWidth: "420px"
},

modalLabel: {
 display: "block",
 marginBottom: "8px",
 fontWeight: 700,
 color: "#334155"
},

modalInput: {
 width: "100%",
 padding: "12px",
 borderRadius: "10px",
 border: "1px solid #cbd5e1",
 fontSize: "0.95rem"
},

cancelBtn: {
 padding: "10px 18px",
 borderRadius: "10px",
 border: "1px solid #cbd5e1",
 background: "#fff",
 cursor: "pointer",
 fontWeight: 700
},

confirmRecurringBtn: {
 padding: "10px 18px",
 borderRadius: "10px",
 border: "none",
 background: "#064e3b",
 color: "#fff",
 cursor: "pointer",
 fontWeight: 700
}
};