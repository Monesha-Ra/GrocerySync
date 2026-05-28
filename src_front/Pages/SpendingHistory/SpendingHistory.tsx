import { useState, useEffect } from "react";
import { GlobalStyle, S } from "../../Components/Global/GlobalStyle";
import { SpendingAPI } from "../../api/spendingApi";
import { SpendingDataPoint, SpendingFilter } from "../../types/SpendingTypes";
import {
    LineChart, Line, BarChart, Bar,
    XAxis, YAxis, CartesianGrid,
    Tooltip, ResponsiveContainer
   } from "recharts";

const FILTERS: { label: string; value: SpendingFilter }[] = [
 { label: "This Week", value: "THIS_WEEK" },
 { label: "Last 10 Days", value: "LAST_10_DAYS" },
 { label: "This Month", value: "THIS_MONTH" },
 { label: "Last Month", value: "LAST_MONTH" },
 { label: "Last 6 Months", value: "LAST_6_MONTHS" },
 { label: "Custom", value: "CUSTOM" },
];

function getDateRange(filter: SpendingFilter): { start: string; end: string } {
 const today = new Date();
 const fmt = (d: Date) => d.toISOString().split("T")[0];
 const sub = (days: number) => {
   const d = new Date(today);
   d.setDate(d.getDate() - days);
   return d;
 };

 switch (filter) {
   case "THIS_WEEK": return { start: fmt(sub(7)), end: fmt(today) };
   case "LAST_10_DAYS": return { start: fmt(sub(10)), end: fmt(today) };
   case "THIS_MONTH": return {
     start: fmt(new Date(today.getFullYear(), today.getMonth(), 1)),
     end: fmt(today)
   };
   case "LAST_MONTH": return {
     start: fmt(new Date(today.getFullYear(), today.getMonth() - 1, 1)),
     end: fmt(new Date(today.getFullYear(), today.getMonth(), 0))
   };
   case "LAST_6_MONTHS": return { start: fmt(sub(180)), end: fmt(today) };
   default: return { start: fmt(sub(30)), end: fmt(today) };
 }
}

export default function SpendingHistoryPage() {
 const [data, setData] = useState<SpendingDataPoint[]>([]);
 const [isLoading, setIsLoading] = useState(false);
 const [error, setError] = useState<string | null>(null);
 const [filter, setFilter] = useState<SpendingFilter>("THIS_MONTH");
 const [customStart, setCustomStart] = useState("");
 const [customEnd, setCustomEnd] = useState("");
 const [chartType, setChartType] = useState<"line" | "bar">("line");

 const fetchData = async () => {
   setError(null);
   setIsLoading(true);
   const range = filter === "CUSTOM"
     ? { start: customStart, end: customEnd }
     : getDateRange(filter);

   if (filter === "CUSTOM" && (!customStart || !customEnd)) {
     setError("Please select start and end dates.");
     setIsLoading(false);
     return;
   }

   const res = await SpendingAPI.getSpendingHistory(range.start, range.end);
   if (res.success) {
     setData(res.data!);
   } else {
     setError(res.error!);
   }
   setIsLoading(false);
 };

 useEffect(() => {
   if (filter !== "CUSTOM") fetchData();
 }, [filter]);

 const total = data.reduce((sum, d) => sum + d.totalAmount, 0);

 return (
   <>
     <GlobalStyle />
     <div style={{ ...S.page, paddingTop: 24 }}>

       {/* Header */}
       <div style={{ marginBottom: 32 }}>
         <p style={{ fontSize: 11, fontWeight: 700, letterSpacing: "2px",
             color: "var(--accent)", marginBottom: 4 }}>ANALYTICS</p>
         <h1 style={{ fontSize: 28, fontWeight: 800, letterSpacing: "-0.5px",
             background: "linear-gradient(135deg, #111827 0%, #2563eb 100%)",
             WebkitBackgroundClip: "text", WebkitTextFillColor: "transparent" }}>
           Spending History
         </h1>
       </div>

       {/* Filter bar */}
       <div style={{ display: "flex", gap: 8, flexWrap: "wrap", marginBottom: 24 }}>
         {FILTERS.map((f) => {
           const isActive = filter === f.value;
           return (
             <button key={f.value} onClick={() => setFilter(f.value)}
               style={{
                 padding: "10px 24px", borderRadius: 20, fontSize: 12,
                 fontWeight: 700, cursor: "pointer", transition: "all .15s",
                 border: `1px solid ${isActive ? "var(--accent)" : "var(--border)"}`,
                 background: isActive ? "#eff6ff" : "var(--surface)",
                 color: isActive ? "var(--accent)" : "var(--muted)",
               }}>
               {f.label}
             </button>
           );
         })}
       </div>

       {/* Chart type toggle */}
        <div style={{ display: "flex", gap: 8, marginBottom: 24 }}>
        <button
        onClick={() => setChartType("line")}
        style={{
            padding: "10px 24px", borderRadius: 20, fontSize: 17,
            fontWeight: 700, cursor: "pointer",
            border: `1px solid ${chartType === "line" ? "var(--accent)" : "var(--border)"}`,
            background: chartType === "line" ? "#eff6ff" : "var(--surface)",
            color: chartType === "line" ? "var(--accent)" : "var(--muted)",
        }}>
        📈 Line
        </button>
        <button
        onClick={() => setChartType("bar")}
        style={{
            padding: "10px 24px", borderRadius: 20, fontSize: 17,
            fontWeight: 700, cursor: "pointer",
            border: `1px solid ${chartType === "bar" ? "var(--accent)" : "var(--border)"}`,
            background: chartType === "bar" ? "#eff6ff" : "var(--surface)",
            color: chartType === "bar" ? "var(--accent)" : "var(--muted)",
        }}>
        📊 Bar
        </button>
        </div>

       {/* Custom date picker */}
       {filter === "CUSTOM" && (
         <div style={{ display: "flex", gap: 12, alignItems: "center",
             marginBottom: 24, flexWrap: "wrap" }}>
           <input type="date" value={customStart}
             onChange={(e) => setCustomStart(e.target.value)}
             style={{ padding: "8px 12px", borderRadius: 8,
                 border: "1px solid var(--border)", fontFamily: "var(--mono)",
                 fontSize: 13 }} />
           <span style={{ color: "var(--muted)" }}>to</span>
           <input type="date" value={customEnd}
             onChange={(e) => setCustomEnd(e.target.value)}
             style={{ padding: "8px 12px", borderRadius: 8,
                 border: "1px solid var(--border)", fontFamily: "var(--mono)",
                 fontSize: 13 }} />
           <button style={S.primaryBtn} onClick={fetchData}>
             Apply
           </button>
         </div>
       )}

       {/* Error banner */}
       {error && (
         <div style={{ background: "#fee2e2", border: "1px solid #fca5a5",
             borderRadius: "var(--radius)", padding: "12px 16px",
             marginBottom: 20 }}>
           <p style={{ fontSize: 13, color: "var(--danger)" }}>{error}</p>
         </div>
       )}

       {/* Total summary card */}
       <div style={{ ...S.card, marginBottom: 24, display: "flex",
           justifyContent: "space-between", alignItems: "center" }}>
         <div>
           <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px",
               color: "var(--muted)", textTransform: "uppercase",
               marginBottom: 4 }}>Total Spent</p>
           <p style={{ fontSize: 28, fontWeight: 800,
               color: "var(--text)" }}>
             ₹{total.toFixed(2)}
           </p>
         </div>
         <div>
           <p style={{ fontSize: 10, fontWeight: 700, letterSpacing: "1px",
               color: "var(--muted)", textTransform: "uppercase",
               marginBottom: 4 }}>Orders</p>
           <p style={{ fontSize: 28, fontWeight: 800,
               color: "var(--text)" }}>{data.length}</p>
         </div>
       </div>

       {/* Chart */}
       <div style={{ ...S.card, padding: "24px 8px" }}>
            <ResponsiveContainer width="100%" height={300}>
            {chartType === "line" ? (
                <LineChart data={data}
                margin={{ top: 10, right: 30, left: 0, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                <XAxis dataKey="date" tick={{ fontSize: 11, fill: "var(--muted)" }} tickLine={false} />
                <YAxis tick={{ fontSize: 11, fill: "var(--muted)" }} tickLine={false}
                    axisLine={false} tickFormatter={(v: number) => `₹${v}`} />
                <Tooltip formatter={(value: any) => [`₹${Number(value).toFixed(2)}`, "Spent"]} 
                    contentStyle={{
                        borderRadius: 8,
                        border: "1px solid var(--border)",
                        fontFamily: "var(--mono)",
                        fontSize: 12
                    }}
                />
                <Line type="monotone" dataKey="totalAmount"
                    stroke="var(--accent)" strokeWidth={2}
                    dot={{ fill: "var(--accent)", r: 4 }} activeDot={{ r: 6 }} />
                </LineChart>
            ) : (
                <BarChart data={data}
                barSize={40} barCategoryGap= "30%" margin={{ top: 10, right: 30, left: 0, bottom: 0 }}>
                <CartesianGrid strokeDasharray="3 3" stroke="var(--border)" />
                <XAxis dataKey="date" tick={{ fontSize: 11, fill: "var(--muted)" }} tickLine={false} />
                <YAxis tick={{ fontSize: 11, fill: "var(--muted)" }} tickLine={false}
                    axisLine={false} tickFormatter={(v: number) => `₹${v}`} />
                <Tooltip formatter={(value: any) => [`₹${Number(value).toFixed(2)}`, "Spent"]} 
                    contentStyle={{
                        borderRadius: 8,
                        border: "1px solid var(--border)",
                        fontFamily: "var(--mono)",
                        fontSize: 12
                    }}
                />
                <Bar dataKey="totalAmount" fill="var(--accent)" radius={[4, 4, 0, 0]} />
                </BarChart>
            )}
            </ResponsiveContainer>
            </div>
     </div>
   </>
 );
}