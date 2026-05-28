import { AxiosError, AxiosRequestConfig, AxiosResponse } from "axios";
import { IndividualUpdateRequest, InventoryChangeLog, ProductForUpdate, StockUpdateResponse } from "../types/InventoryTypes";
import { axios } from "./axiosInstance";
import AxiosFormData from "form-data"
import { ApiError } from "../types/ApiErrorType";
export class InventoryAPI {
    static async bulkUpdate(file: File) {
        try {
            const form: AxiosFormData = new AxiosFormData();
            form.append("file", file);
            const res: AxiosResponse<StockUpdateResponse[]> = await axios.put("/inventory/bulk", form, {
                headers: { "Content-Type": "multipart/form-data" }
            });

            return {
                success: true, data: res.data
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    static async individualUpdate(product:IndividualUpdateRequest){
        try {
            const res:AxiosResponse<boolean> = await axios.put("/inventory/individual",product);
            console.log(res.data);
            
            return {
                success:res.data
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    static async getChangelog() {
        try {
            const res: AxiosResponse<InventoryChangeLog[]> = await axios.get("/inventory/log");
            return {
                success: true,
                data: res.data
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    static async getProductForUpdate(productId: number) {
        try {
            const res: AxiosResponse<ProductForUpdate> = await axios.get(`/inventory/products/${productId}`);
            
            return {
                success: true,
                data: res.data
            }
        } catch (e) {
            
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

}