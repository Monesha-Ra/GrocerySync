import { axios } from "./axiosInstance";

export const PurchaseListAPI = {

 async getUserPurchaseLists() {
   try {
     const res = await axios.get("/purchaselists/user");
     return { success: true, data: res.data };
   } catch (err: any) {
     return {
       success: false,
       error: err.response?.data?.message || "Failed to fetch purchase lists",
     };
   }
 },

async getUserPurchaseHistory() {
    try { 
      const res = await axios.get(`/purchaselists/purchasehistory`); 
      return { success: true, data: res.data }; 
    } 
    catch (err: any) {
       return { success: false, error: err.response?.data?.message || "Failed to fetch purchase history", };
    } 
  },

async getPurchaseListById(id: number) {
  try { 
    const res = await axios.get(`/purchaselists/${id}`);
    return { success: true, data: res.data }; 
  } catch (err: any) {
    return { success: false, error: err.response?.data?.message || "Failed to fetch order details", }; 
  } 
},
 async createPurchaseList(payload: any[]) {
   try {
     const res = await axios.post("/purchaselists", payload);

     return {
       success: true,
       data: res.data
     };

   } catch (err: any) {
     return {
       success: false,
       error: err.response?.data?.message || "Failed to create purchase list",
     };
   }
 }

};