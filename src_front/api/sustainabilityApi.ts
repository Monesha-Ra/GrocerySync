import { AxiosError, AxiosResponse } from "axios";
import { axios } from "./axiosInstance";
import { ApiError } from "../types/ApiErrorType";

export class SustainabilityApi {
    static async getEcoFriendlyProducts(minScore: number) {
        try {
            const res= await axios.get(`/sustainability?minScore=${minScore}`);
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


    static async getEcoAlternativeProducts(inventoryId:number){
        try {
            const res= await axios.get(`/sustainability/alternatives/${inventoryId}`);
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