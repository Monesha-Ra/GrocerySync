import { AxiosError, AxiosResponse } from "axios";
import { axios } from "./axiosInstance";
import { ApiError } from "../types/ApiErrorType";
import { AnalyticsRequest } from "../types/PromotionTypes";
import { ProductAnalyticsReport } from "../types//ProductTypes"; // Import your new type here

export class AnalyticsAPI {
 
 static async getAnalytics(analytics: AnalyticsRequest) {
   try {
     const res: AxiosResponse<ProductAnalyticsReport> = await axios.post(`/inventory/analytics`, analytics);
     return {
       success: true,
       data: res.data
     };
   } catch (e) {
     const error: AxiosError<ApiError> = e as AxiosError<ApiError>;
     return {
       success: false,
       error: error.response ? error.response.data.errorMessage : "Something went wrong"
     };
   }
 }

 static async exportAnalytics(analytics: AnalyticsRequest): Promise<boolean> {
   try {
     const res: AxiosResponse<Blob> = await axios.post(`/inventory/analytics/export`, analytics, {
       responseType: "blob",
     });

     const blobUrl = window.URL.createObjectURL(new Blob([res.data]));
     const linkElement = document.createElement("a");
     linkElement.href = blobUrl;
     linkElement.setAttribute("download", "analytics-report.xlsx");
     document.body.appendChild(linkElement);
     linkElement.click();

     // Clean browser runtime layout tree nodes explicitly
     linkElement.parentNode?.removeChild(linkElement);
     window.URL.revokeObjectURL(blobUrl);
     return true;
   } catch (e) {
     alert("Failed to export Excel spreadsheet workbook statement summary sheet.");
     return false;
   }
 }
}