import { AxiosError, AxiosResponse } from "axios";
import { axios } from "./axiosInstance";
import { SpendingDataPoint } from "../types/SpendingTypes";
import { ApiError } from "../types/ApiErrorType";

export class SpendingAPI {
 static async getSpendingHistory(startDate: string, endDate: string) {
   try {
     const res: AxiosResponse<SpendingDataPoint[]> = await axios.get(
       `/purchaselists/spendinghistory`,
       { params: { startDate, endDate } }
     );
     return { success: true, data: res.data };
   } catch (e) {
     const error: AxiosError<ApiError> = e as AxiosError<ApiError>;
     return {
       success: false,
       error: error.response
         ? error.response.data.errorMessage
         : "Something went wrong",
     };
   }
 }
}