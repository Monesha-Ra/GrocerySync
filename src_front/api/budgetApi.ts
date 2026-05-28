import { axios } from "./axiosInstance";
import { BudgetRequestDTO, BudgetResponseDTO } from "../types/BudgetTypes";
import { AxiosError } from "axios";
import { ApiError } from "../types/ApiErrorType";
export const BudgetAPI = {

 // ✅ Set / Update budget
 setBudget: async (data: BudgetRequestDTO): Promise<BudgetResponseDTO> => {
   try {
     const response = await axios.put("/budget/amount", data);
     return response.data;
   } catch (err: any) {
     //console.error("Error setting budget:", err);
     throw err;
   }
 },

 // ✅ Get latest budget (MOST IMPORTANT API)
 getBudgetSummary: async (budget:string)=> {
   try {
     const response = await axios.get<BudgetResponseDTO>(`/budget`);
     return {data:response.data,success:true};
   } catch (error) {
               const err: AxiosError<ApiError> = error as AxiosError<ApiError>
   
               return {
                   success: false, data: null,
                   error: err.response ? err.response.data.errorMessage : "Something went wrong"
               }
           }
 },
 getRecommmend: async (cart_total:number,shoppinglistid:number): Promise<BudgetResponseDTO> => {
   try {
     const response = await axios.get(`/recommendations`,{params:{cartTotal:cart_total,shoppingListId:shoppinglistid}});
     return response.data;
   } catch (err: any) {
     console.error("Error fetching budget:", err);
     throw err;
   }
 }


 

};