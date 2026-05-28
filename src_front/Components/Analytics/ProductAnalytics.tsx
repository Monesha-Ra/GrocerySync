import { ChangeEvent, FC, useEffect, useState } from "react";
import { S } from "../Global/GlobalStyle";
import { AnalyticsAPI } from "../../api/analyticsApi";
import { Bar, BarChart, Cell, Legend, Line, LineChart, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis, CartesianGrid, AreaChart, Area } from "recharts";
import { TypeBadge } from "../Scheduling/TypeBadge";
import { formatMoney } from "../../utils/format";
import jsPDF from "jspdf";
import html2canvas from "html2canvas";

type Props = {};
interface DailySalesData { date: string; total: number; promoted: number; unpromoted: number; }
interface ProductMetric { product: string; quantity?: number; sales?: number; }
interface PeakMetric { quantity: number; interval?: string; day?: string; }
interface TrendMetric { month: number; sales: number; }

interface ProductAnalyticsResponse {
 sales: { totalSales: number; withPromotionSales: number; withoutPromotionSales: number; averagePerPurchaseList: number; averageSalePerformance: number; dailySales: DailySalesData[]; };
 popularItems: { byQuantity: ProductMetric[]; byRevenue: ProductMetric[]; };
 peakShoppingTimes: { peakShoppingHours: PeakMetric[]; peakShoppingDays: PeakMetric[]; };
 trends: { monthlySales: TrendMetric[]; industrySales: TrendMetric[]; percentageChangeSinceLastMonth: number; };
}

const COLORS = ["#10B981", "#3B82F6", "#F59E0B", "#EF4444", "#8B5CF6"];
const GRAPH_TYPES = ["Pie Chart", "Bar Graph"];

const ProductAnalytics: FC<Props> = () => {
 const [volType, setVolType] = useState<number>(0);
 const [revType, setRevType] = useState<number>(0);
 const [isLoading, setIsLoading] = useState<boolean>(false);
 const [isActionRunning, setIsActionRunning] = useState<boolean>(false);
 const [analytics, setAnalytics] = useState<ProductAnalyticsResponse | null>(null);
 const [filterType, setFilterType] = useState<string>("custom");
 const [startDate, setStartDate] = useState<string>("");
 const [endDate, setEndDate] = useState<string>("");

 const getPastDate = (days: number) => {
   const d = new Date();
   d.setDate(d.getDate() - days);
   return d.toISOString().split("T")[0];
 };

 const handleFetchData = async (fStart?: string, fEnd?: string) => {
   const s = fStart || startDate;
   const e = fEnd || endDate;
   if (!s || !e) return alert("Please pick your dates first.");

   setIsLoading(true);
   const res = await AnalyticsAPI.getAnalytics({ ids: [], startDate: s || undefined, endDate: e || undefined });
   if (res.success) setAnalytics(res.data as unknown as ProductAnalyticsResponse);
   else alert(res.error || "Failed to load sales data.");
   setIsLoading(false);
 };

 const handleExportAction = async (e: ChangeEvent<HTMLSelectElement>) => {
   const chosenFormat = e.target.value;
   if (!chosenFormat) return;

   if (!startDate || !endDate) {
     alert("Please select a date range before running an export.");
     e.target.value = "";
     return;
   }

   setIsActionRunning(true);
   if (chosenFormat === "excel") {
     await AnalyticsAPI.exportAnalytics({ ids: [], startDate, endDate });
   } else if (chosenFormat === "pdf") {
     const renderTarget = document.getElementById("pdf-dashboard-render-zone");
     if (!renderTarget) {
       alert("No active data view to print.");
     } else {
       try {
         const canvas = await html2canvas(renderTarget, { scale: 2, useCORS: true, backgroundColor: "#f8fafc" });
         const imgData = canvas.toDataURL("image/png");
         const pdf = new jsPDF("p", "mm", "a4");
         const w = pdf.internal.pageSize.getWidth();
         pdf.addImage(imgData, "PNG", 0, 0, w, (canvas.height * w) / canvas.width);
         pdf.save(`sales-report-${startDate}-to-${endDate}.pdf`);
       } catch (err) {
         alert("Failed to build PDF package.");
       }
     }
   }
   setIsActionRunning(false);
   e.target.value = "";
 };

 const handlePresetChange = (e: ChangeEvent<HTMLSelectElement>) => {
   const preset = e.target.value;
   setFilterType(preset);
   if (preset === "custom") return (setStartDate(""), setEndDate(""));

   const start = getPastDate(preset === "today" ? 0 : preset === "last_week" ? 7 : 30);
   const end = getPastDate(0);
   setStartDate(start); setEndDate(end);
   handleFetchData(start, end);
 };

 const combinedTrends = analytics?.trends.industrySales.map(ind => {
   const internalMatch = analytics.trends.monthlySales.find(m => m.month === ind.month);
   return {
     month: ind.month,
     "Market Average": ind.sales || 0,
     "Your Store": internalMatch ? internalMatch.sales : 0
   };
 }) || [];

 // Helper check logic to safeguard interface displays from blank query returns
 const hasDailySales = analytics?.sales.dailySales.some(d => d.total > 0);
 const hasVolumeData = analytics?.popularItems.byQuantity && analytics.popularItems.byQuantity.length > 0;
 const hasRevenueData = analytics?.popularItems.byRevenue && analytics.popularItems.byRevenue.length > 0;
 const hasPeakHours = analytics?.peakShoppingTimes.peakShoppingHours && analytics.peakShoppingTimes.peakShoppingHours.length > 0;
 const hasPeakDays = analytics?.peakShoppingTimes.peakShoppingDays && analytics.peakShoppingTimes.peakShoppingDays.length > 0;

 return (
   <div style={{ display: "flex", flexDirection: "column", gap: "24px", maxWidth: "1200px", margin: "0 auto", padding: "16px", backgroundColor: "#f8fafc" }}>
     
     {/* Layman Control Panel Row */}
     <div style={{ ...S.card, padding: "20px 24px", border: "1px solid #e2e8f0", borderRadius: "12px", background: "#ffffff", boxShadow: "0 1px 3px rgba(0,0,0,0.02)" }}>
       <div style={{ display: "flex", flexWrap: "wrap", alignItems: "center", justifyContent: "space-between", gap: "16px" }}>
         <div style={{ display: "flex", flexWrap: "wrap", alignItems: "center", gap: "16px" }}>
           <div style={{ display: "flex", flexDirection: "column", gap: "4px" }}>
             <span style={{ fontSize: "11px", fontWeight: 700, color: "#64748b", textTransform: "uppercase" }}>Timeframe</span>
             <select value={filterType} onChange={handlePresetChange} style={{ ...S.input, width: "150px", height: "38px", margin: 0, padding: "0 10px", borderRadius: "6px", fontSize: "13px", border: "1px solid #cbd5e1" }}>
               <option value="custom">Custom Range</option>
               <option value="today">Today</option>
               <option value="last_week">Last 7 Days</option>
               <option value="last_month">Last 30 Days</option>
             </select>
           </div>
           {["From", "To"].map((lbl, i) => (
             <div key={lbl} style={{ display: "flex", flexDirection: "column", gap: "4px" }}>
               <span style={{ fontSize: "11px", fontWeight: 700, color: "#64748b", textTransform: "uppercase" }}>{lbl}</span>
               <input type="date" disabled={filterType !== "custom"} value={i === 0 ? startDate : endDate} onChange={(e) => i === 0 ? setStartDate(e.target.value) : setEndDate(e.target.value)} style={{ ...S.input, width: "150px", height: "38px", margin: 0, padding: "0 10px", borderRadius: "6px", fontSize: "13px", border: "1px solid #cbd5e1", backgroundColor: filterType !== "custom" ? "#f1f5f9" : "#ffffff" }} />
             </div>
           ))}
         </div>
         
         <div style={{ display: "flex", gap: "8px", alignItems: "center" }}>
           <button disabled={isLoading || (!startDate && filterType === "custom")} onClick={() => handleFetchData()} style={{ ...S.secondaryBtn, height: "38px", margin: 0, padding: "0 16px", borderRadius: "6px", fontWeight: 600 }}>
             {isLoading ? "Loading..." : "Show Data"}
           </button>
           <button onClick={() => { setFilterType("custom"); setStartDate(""); setEndDate(""); setAnalytics(null); }} style={{ ...S.ghostBtn, height: "38px", margin: 0, padding: "0 12px", borderRadius: "6px", border: "1px solid #cbd5e1" }}>Reset</button>
           
           <div style={{ position: "relative", display: "flex", alignItems: "center" }}>
             <select 
               disabled={isActionRunning || !analytics}
               onChange={handleExportAction}
               defaultValue=""
               style={{ background: "#065f46", color: "#ffffff", border: "none", cursor: !analytics ? "not-allowed" : "pointer", opacity: !analytics ? 0.6 : 1, padding: "0 36px 0 12px", height: "38px", borderRadius: "6px", fontSize: "13px", fontWeight: 700, outline: "none", appearance: "none" }}
             >
               <option value="" disabled>{isActionRunning ? "Processing..." : "Export Report"}</option>
               <option value="excel" style={{ background: "#ffffff", color: "#0f172a" }}>Excel Worksheet (.xlsx)</option>
               <option value="pdf" style={{ background: "#ffffff", color: "#0f172a" }}>Print Dashboard (.pdf)</option>
             </select>
             <svg width="10" height="10" fill="#ffffff" style={{ position: "absolute", right: "14px", pointerEvents: "none" }} viewBox="0 0 16 16">
               <path fillRule="evenodd" d="M1.646 4.646a.5.5 0 0 1 .708 0L8 10.293l5.646-5.647a.5.5 0 0 1 .708.708l-6 6a.5.5 0 0 1-.708 0l-6-6a.5.5 0 0 1 0-.708z"/>
             </svg>
           </div>
         </div>
       </div>
     </div>

     {analytics ? (
       <div id="pdf-dashboard-render-zone" style={{ display: "flex", flexDirection: "column", gap: "24px" }}>
         
         {/* Summary Metric Counters */}
         <div style={{ display: "grid", gridTemplateColumns: "repeat(auto-fit, minmax(220px, 1fr))", gap: "16px" }}>
           {[
             { label: "Total Revenue", val: formatMoney(analytics.sales.totalSales), color: "#0f172a", bg: "linear-gradient(135deg, #ffffff 0%, #f8fafc 100%)" },
             { label: "Offer Sales", val: formatMoney(analytics.sales.withPromotionSales), color: "#065f46", bg: "linear-gradient(135deg, #ffffff 0%, #f0fdf4 100%)" },
             { label: "Regular Sales", val: formatMoney(analytics.sales.withoutPromotionSales), color: "#3B82F6", bg: "linear-gradient(135deg, #ffffff 0%, #eff6ff 100%)" }
           ].map(kpi => (
             <div key={kpi.label} style={{ ...S.card, padding: "20px", background: kpi.bg, border: "1px solid #e2e8f0", borderRadius: "10px", boxShadow: "0 1px 2px rgba(0,0,0,0.02)" }}>
               <p style={{ fontSize: "10px", fontWeight: 700, textTransform: "uppercase", color: "#64748b", margin: "0 0 6px 0" }}>{kpi.label}</p>
               <p style={{ fontSize: "24px", fontWeight: 800, color: kpi.color, fontFamily: "var(--mono)", margin: 0 }}>{kpi.val}</p>
             </div>
           ))}
           <div style={{ ...S.card, padding: "20px", background: "linear-gradient(135deg, #ffffff 0%, #fbf7f5 100%)", border: "1px solid #e2e8f0", borderRadius: "10px", boxShadow: "0 1px 2px rgba(0,0,0,0.02)" }}>
             <p style={{ fontSize: "10px", fontWeight: 700, textTransform: "uppercase", color: "#64748b", margin: "0 0 6px 0" }}>Monthly Growth</p>
             <div style={{ display: "flex", alignItems: "center", justifyContent: "space-between" }}>
               <p style={{ fontSize: "24px", fontWeight: 800, color: analytics.sales.averageSalePerformance >= 0 ? "#065f46" : "#EF4444", fontFamily: "var(--mono)", margin: 0 }}>{analytics.sales.averageSalePerformance}%</p>
               <TypeBadge type={analytics.sales.averageSalePerformance >= 0 ? "UP" : "DOWN"} />
             </div>
           </div>
         </div>

         {/* Daily line performance timeline grid panel */}
         <div style={{ ...S.card, padding: "24px", background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: "12px", boxShadow: "0 1px 3px rgba(0,0,0,0.02)" }}>
           <div style={{ ...S.label, fontSize: "15px", marginBottom: "20px", fontWeight: 700, color: "#0f172a" }}>Daily Sales Trends</div>
           <div style={{ height: 320, width: "100%" }}>
             {hasDailySales ? (
               <ResponsiveContainer width="100%" height="100%">
                 <LineChart data={analytics.sales.dailySales} margin={{ left: -10, right: 10 }}>
                   <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                   <XAxis dataKey="date" stroke="#94a3b8" fontSize={11} tickLine={false} />
                   <YAxis stroke="#94a3b8" fontSize={11} tickLine={false} />
                   <Tooltip formatter={(v) => [`₹${v}`, ""]} />
                   <Legend />
                   <Line type="monotone" connectNulls dataKey="total" name="Total Sales" stroke="#0f172a" strokeWidth={3} dot={{ r: 4, fill: "#ffffff" }} />
                   <Line type="monotone" connectNulls dataKey="promoted" name="Offer Items" stroke="#065f46" strokeWidth={2} dot={{ r: 3, fill: "#ffffff" }} />
                   <Line type="monotone" connectNulls dataKey="unpromoted" name="Regular Price Items" stroke="#3B82F6" strokeWidth={2} dot={{ r: 3, fill: "#ffffff" }} />
                 </LineChart>
               </ResponsiveContainer>
             ) : (
               <div style={{ display: "flex", height: "100%", alignItems: "center", justifyContent: "center", color: "#64748b", fontSize: "13px", fontWeight: 500 }}>No sales recorded for this specific date selection.</div>
             )}
           </div>
         </div>

         {/* Side by side popularity layouts block */}
         <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "24px" }}>
           {[
             { title: "Top Products by Volume", type: volType, setType: setVolType, data: analytics.popularItems.byQuantity, hasData: hasVolumeData, key: "quantity", unit: "sold" },
             { title: "Top Products by Value", type: revType, setType: setRevType, data: analytics.popularItems.byRevenue, hasData: hasRevenueData, key: "sales", unit: "₹" }
           ].map(panel => (
             <div key={panel.title} style={{ ...S.card, padding: "24px", background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: "12px", boxShadow: "0 1px 3px rgba(0,0,0,0.02)" }}>
               <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "20px", borderBottom: "1px solid #f1f5f9", paddingBottom: "12px" }}>
                 <span style={{ ...S.label, fontSize: "14px", margin: 0, fontWeight: 700, color: "#0f172a" }}>{panel.title}</span>
                 <div style={{ display: "flex", gap: "4px", background: "#f1f5f9", padding: "2px", borderRadius: "6px" }}>
                   {GRAPH_TYPES.map((t, idx) => (
                     <button key={t} disabled={!panel.hasData} onClick={() => panel.setType(idx)} style={{ border: "none", padding: "4px 10px", borderRadius: "4px", fontSize: "11px", fontWeight: 700, cursor: panel.hasData ? "pointer" : "not-allowed", background: panel.type === idx && panel.hasData ? "#ffffff" : "transparent", color: panel.type === idx && panel.hasData ? "#0f172a" : "#64748b", boxShadow: panel.type === idx && panel.hasData ? "0 1px 2px rgba(0,0,0,0.05)" : "none" }}>{t}</button>
                   ))}
                 </div>
               </div>
               <div style={{ height: 280, display: "flex", alignItems: "center", justifyContent: "center" }}>
                 {panel.hasData ? (
                   <ResponsiveContainer width="100%" height="100%">
                     {panel.type === 0 ? (
                       <PieChart>
                         <Pie data={panel.data} dataKey={panel.key} nameKey="product" cx="50%" cy="50%" outerRadius={90} innerRadius={55} paddingAngle={4} label={({ name, percent }) => `${name} (${((percent || 0) * 100).toFixed(0)}%)`}>
                           {panel.data.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} stroke="#ffffff" strokeWidth={1.5} />)}
                         </Pie>
                         <Tooltip formatter={(v) => [`${panel.unit === "₹" ? "₹" : ""}${v} ${panel.unit !== "₹" ? panel.unit : ""}`, "Total"]} />
                       </PieChart>
                     ) : (
                       <BarChart data={panel.data} layout="vertical" margin={{ left: 10, right: 10 }}>
                         <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" horizontal={false} />
                         <XAxis type="number" stroke="#94a3b8" fontSize={11} tickLine={false} />
                         <YAxis dataKey="product" type="category" stroke="#475569" fontSize={11} width={100} tickLine={false} />
                         <Tooltip formatter={(v) => [`${panel.unit === "₹" ? "₹" : ""}${v}`, "Total"]} />
                         <Bar dataKey={panel.key} radius={[0, 4, 4, 0]} maxBarSize={20}>{panel.data.map((_, i) => <Cell key={i} fill={COLORS[i % COLORS.length]} />)}</Bar>
                       </BarChart>
                     )}
                   </ResponsiveContainer>
                 ) : (
                   <span style={{ fontSize: "13px", color: "#64748b", fontWeight: 500 }}>No products found matching active constraints.</span>
                 )}
               </div>
             </div>
           ))}
         </div>

         {/* Footer Split Row: Peak Load Hours vs Upgraded Smooth Area Trends Grid */}
         <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: "24px" }}>
           <div style={{ ...S.card, padding: "24px", background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: "12px", boxShadow: "0 1px 3px rgba(0,0,0,0.02)" }}>
             <div style={{ ...S.label, fontSize: "14px", marginBottom: "20px", borderBottom: "1px solid #f1f5f9", paddingBottom: "12px", fontWeight: 700, color: "#0f172a" }}>Busiest Shopping Times</div>
             <div style={{ display: "flex", flexDirection: "column", gap: "24px" }}>
               {[
                 { label: "Busiest Hours (Items Bought)", data: analytics.peakShoppingTimes.peakShoppingHours, hasData: hasPeakHours, dataKey: "interval", fill: "#3B82F6" },
                 { label: "Busiest Days of the Week", data: analytics.peakShoppingTimes.peakShoppingDays, hasData: hasPeakDays, dataKey: "day", fill: "#065f46" }
               ].map(bar => (
                 <div key={bar.label}>
                   <span style={{ fontSize: "11px", fontWeight: 700, color: "#64748b", display: "block", marginBottom: "8px" }}>{bar.label}</span>
                   <div style={{ height: 90, display: "flex", alignItems: "center", justifyContent: "center" }}>
                     {bar.hasData ? (
                       <ResponsiveContainer width="100%" height="100%">
                         <BarChart data={bar.data}><XAxis dataKey={bar.dataKey} stroke="#94a3b8" fontSize={10} tickLine={false} />{bar.dataKey === "day" && <YAxis fontSize={10} hide /> }<Tooltip /><Bar dataKey="quantity" fill={bar.fill} radius={[4, 4, 0, 0]} maxBarSize={24} /></BarChart>
                       </ResponsiveContainer>
                     ) : (
                       <span style={{ fontSize: "12px", color: "#64748b", fontWeight: 500 }}>No checkout patterns compiled for this period.</span>
                     )}
                   </div>
                 </div>
               ))}
             </div>
           </div>

           {/* Market Comparison Area Layout Panel */}
           <div style={{ ...S.card, padding: "24px", background: "#ffffff", border: "1px solid #e2e8f0", borderRadius: "12px", boxShadow: "0 1px 3px rgba(0,0,0,0.02)" }}>
             <div style={{ display: "flex", justifyContent: "space-between", alignItems: "center", marginBottom: "20px", borderBottom: "1px solid #f1f5f9", paddingBottom: "12px" }}>
               <div style={{ ...S.label, fontSize: "14px", margin: 0, fontWeight: 700, color: "#0f172a" }}>Store Performance vs Market</div>
               <span style={{ background: analytics.trends.percentageChangeSinceLastMonth >= 0 ? "#d1fae5" : "#fee2e2", color: analytics.trends.percentageChangeSinceLastMonth >= 0 ? "#065f46" : "#991b1b", padding: "4px 8px", borderRadius: "6px", fontSize: "11px", fontWeight: 700 }}>
                 {analytics.trends.percentageChangeSinceLastMonth >= 0 ? "↑ +" : "↓ "}{analytics.trends.percentageChangeSinceLastMonth}%
               </span>
             </div>
             <div style={{ height: 230, display: "flex", alignItems: "center", justifyContent: "center" }}>
               {combinedTrends.length > 0 ? (
                 <ResponsiveContainer width="100%" height="100%">
                   <AreaChart data={combinedTrends} margin={{ top: 10, right: 10, left: 10 }}>
                     <defs>
                       <linearGradient id="storeGrad" x1="0" y1="0" x2="0" y2="1">
                         <stop offset="5%" stopColor="#1e293b" stopOpacity={0.2}/>
                         <stop offset="95%" stopColor="#1e293b" stopOpacity={0.01}/>
                       </linearGradient>
                       <linearGradient id="marketGrad" x1="0" y1="0" x2="0" y2="1">
                         <stop offset="5%" stopColor="#065f46" stopOpacity={0.2}/>
                         <stop offset="95%" stopColor="#065f46" stopOpacity={0.01}/>
                       </linearGradient>
                     </defs>
                     <CartesianGrid strokeDasharray="3 3" stroke="#f1f5f9" />
                     <XAxis dataKey="month" tickFormatter={(m) => new Date(2026, m - 1, 1).toLocaleString("default", { month: "short" })} stroke="#94a3b8" fontSize={11} tickLine={false} />
                     <YAxis stroke="#94a3b8" fontSize={11} tickLine={false} />
                     <Tooltip contentStyle={{ borderRadius: "8px" }} formatter={(v) => [`₹${Number(v).toLocaleString()}`, ""]} />
                     <Legend verticalAlign="top" height={32} iconType="circle" />
                     <Area type="monotone" connectNulls dataKey="Your Store" stroke="#0f172a" strokeWidth={3} fillOpacity={1} fill="url(#storeGrad)" dot={{ r: 3, fill: "#ffffff" }} />
                     <Area type="monotone" connectNulls dataKey="Market Average" stroke="#065f46" strokeWidth={2.5} fillOpacity={1} fill="url(#marketGrad)" dot={{ r: 2, fill: "#ffffff" }} />
                   </AreaChart>
                 </ResponsiveContainer>
               ) : (
                 <span style={{ fontSize: "13px", color: "#64748b", fontWeight: 500 }}>No comparative historical metrics available.</span>
               )}
             </div>
           </div>
         </div>

       </div>
     ) : (
       <div style={{ ...S.card, padding: "100px 32px", textAlign: "center", border: "2px dashed #cbd5e1", backgroundColor: "#ffffff", borderRadius: "12px" }}>
         <div style={{ width: "50px", height: "50px", borderRadius: "50%", background: "#eff6ff", display: "flex", alignItems: "center", justifyContent: "center", margin: "0 auto 16px auto" }}>
           <svg width="22" height="22" fill="#2563eb" viewBox="0 0 16 16">
             <path d="M11 2a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v12a1 1 0 0 1-1 1h-2a1 1 0 0 1-1-1V2zm1 1v10h2V3h-2zm-4 4a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v7a1 1 0 0 1-1 1H9a1 1 0 0 1-1-1V7zm1 1v5h2V8H9zm-4 3a1 1 0 0 1 1-1h2a1 1 0 0 1 1 1v3a1 1 0 0 1-1 1H5a1 1 0 0 1-1-1v-3zm1 1v2h2v-2H5z"/>
           </svg>
         </div>
         <h3 style={{ fontSize: "18px", fontWeight: 800, color: "#0f172a", margin: "0 0 6px 0" }}>Dashboard Empty</h3>
         <p style={{ fontSize: "13px", color: "#64748b", maxWidth: "420px", margin: "0 auto", lineHeight: "1.6" }}>
           Pick a quick preset range format option or custom target filters from above to initialize your metrics workspace.
         </p>
       </div>
     )}
     <p style={{ textAlign: "center", marginTop: "8px", fontSize: "11px", color: "#94a3b8", fontFamily: "var(--mono)" }}>
       GrocerySync Automated Business Analytics Panel — Management Portal Ledger
     </p>
   </div>
 );
};

export default ProductAnalytics;