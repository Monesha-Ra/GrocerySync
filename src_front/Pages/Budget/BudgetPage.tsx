
import React, { useEffect, useState } from "react";
import { BudgetAPI } from "../../api/budgetApi";
import { BudgetRequestDTO, BudgetResponseDTO } from "../../types/BudgetTypes";
import "../../Components/Global/Global.css"
import { AlertContextType, useAlertContext } from "../../context/AlertContext";
import { ReactElement } from "react";
import { Messages } from "../../utils/messages";

type BudgetProps={
  show:boolean,
  onclose:()=>void;
}
export default function BudgetPage({show,onclose}:BudgetProps):ReactElement {

 const [budget, setBudget] = useState<BudgetResponseDTO | null>(null);
 const [amount, setAmount] = useState<number>(0);
 const [budgetType, setBudgetType] = useState<"MONTHLY" | "WEEKLY">("MONTHLY");
 const [loading, setLoading] = useState<boolean>(false);
const [budget1, setBudget1] = useState<BudgetResponseDTO | null>(null);
 const { showAlert } = useAlertContext() as AlertContextType;
 // ✅ Load budget on page load
 useEffect(() => {
   loadBudget();
 }, []);

 const loadBudget = async () => {
   try {
     const res = await BudgetAPI.getBudgetSummary(budgetType)
     setBudget(res.data); // 🔥 this updates UI correctly
     //if(!res.success)showAlert({ type: "danger", duration: 3000, message:res.error })
   } catch (err) {
    // console.error("Failed to load budget", err);
    console.log("Something went wrong")
      showAlert({ type: "danger", duration: 3000, message:String(err) })
   }
 };

 // ✅ Generate correct date range
 const getBudgetDates = (type: "MONTHLY" | "WEEKLY") => {
   const today = new Date();
   let start: Date, end: Date;

   if (type === "MONTHLY") {
     start = new Date(today.getFullYear(), today.getMonth(), 1);
     end = new Date(today.getFullYear(), today.getMonth() + 1, 0);
   } else {
     const day = today.getDay();
     start = new Date(today);
     start.setDate(today.getDate() - day);
     end = new Date(start);
     end.setDate(start.getDate() + 6);
   }

   const format = (d: Date) => d.toISOString().split("T")[0];
   return { start: format(start), end: format(end) };
 };

 // ✅ Update budget
 const updateBudget = async () => {
   try {
     setLoading(true);

     const { start, end } = getBudgetDates(budgetType);

     const request: BudgetRequestDTO = {
       budgetAmount: amount,
       budgetType,
       budgetStartDate: start,
       budgetEndDate: end,
     };

     const res = await BudgetAPI.setBudget(request);

     // 🔥 CRITICAL: update UI immediately
     setBudget(res);
      showAlert({ type: "success", duration: 3000, message:Messages.Budget_update_success })


   } catch (err) {
     //console.error("Failed to update budget", err);
      showAlert({ type: "danger", duration: 3000, message:String(err)})
   } finally {
     setLoading(false);
   }
 };
if (!show) return <></>;
 return (
   <div style={styles.container}>
     <h2 style={styles.heading}>Budget Summary</h2>

     {/* ✅ SHOW DATA */}
     {budget ? (
       <div style={styles.summaryBox}>
         <p><strong>Total Budget:</strong> ₹{budget.budgetAmount}</p>
         <p><strong>Remaining Budget:</strong> ₹{budget.remainingBudget}</p>
       </div>
     ) : (
       <p style={styles.noData}>No budget found</p>
     )}
    

     {/* INPUT */}
     <input
       type="number"
       placeholder="Enter budget amount"
       value={amount}
       onChange={(e) => setAmount(Number(e.target.value))}
       style={styles.input}
       min={0}
     />

     {/* TYPE */}
     <select
       value={budgetType}
       onChange={(e) => setBudgetType(e.target.value as "MONTHLY" | "WEEKLY")}
       style={styles.select}
     >
       <option value="MONTHLY">Monthly</option>
       <option value="WEEKLY">Weekly</option>
     </select>

     {/* BUTTON */}
     <button onClick={updateBudget} className="btn" style={styles.button} disabled={loading}>
       {loading ? "Updating..." : budget?"Update Budget":"Set Budget"}
     </button>
   </div>
 );
}

// Simple styles
const styles: { [key: string]: React.CSSProperties } = {
 container: {
   maxWidth: "400px",
   margin: "20px auto",
   padding: "20px",
   border: "1px solid #ddd",
   borderRadius: "8px",
   backgroundColor: "#f9f9f9"
 },
 heading: {
   textAlign: "center",
   marginBottom: "15px"
 },
 summaryBox: {
   backgroundColor: "#fff",
   padding: "10px",
   borderRadius: "6px",
   marginBottom: "20px",
   border: "1px solid #ccc"
 },
 noData: {
   textAlign: "center",
   color: "#888"
 },
 input: {
   width: "100%",
   padding: "10px",
   marginBottom: "10px"
 },
 select: {
   width: "100%",
   padding: "10px",
   marginBottom: "10px"
 },
 button: {
   width: "100%",
   padding: "10px",
   background: "#198754",
   color: "#fff",
   border: "none",
   cursor: "pointer"
 }
};


