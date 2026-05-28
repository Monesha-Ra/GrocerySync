import { AxiosError, AxiosResponse } from "axios";
import { InventoryItem, Promotion } from "../types/ProductTypes";
import { axios } from "./axiosInstance";
import { ApiError } from "../types/ApiErrorType";
import { AnalyticsRequest, CreatePromotionForm, PromotionAnalyticsReport, UpdatePromotionForm } from "../types/PromotionTypes";

export class PromotionAPI {
    static async getInventoryItems({ promotion, promotionId }: { promotion?: boolean, promotionId?: number }) {
        if (promotion !== undefined && promotionId !== undefined) return { success: false, error: "Promotion and PromotionID cannot be provided together" }
        try {
            let url = "/inventory";
            if (promotion !== undefined) url += `?promotion=${promotion}`
            else if (promotionId !== undefined) url += `?promotionId=${promotionId}`;
            const res: AxiosResponse<InventoryItem[]> = await axios.get(url);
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

    static async getAllPromotions({ active }: { active?: boolean }) {
        try {
            let url = active === undefined ? "/promotions" : `/promotions?active=${active}`;
            const res: AxiosResponse<Promotion[]> = await axios.get(url);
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

    static async createPromotion(promotion: CreatePromotionForm) {
        try {
            const res: AxiosResponse<Promotion> = await axios.post("/promotions", promotion);
            return {
                success: true,
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    static async applyPromotion(inventoryItemId: number, promotionId: number) {
        try {
            const res: AxiosResponse<Promotion> = await axios.patch(`/inventory/${inventoryItemId}/promotion/${promotionId}`);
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
    static async removePromotion(inventoryItemId: number) {
        try {
            await axios.delete(`/inventory/${inventoryItemId}/promotion`);
            return {
                success: true,
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    static async updatePromotion(promotionId: number, promotion: UpdatePromotionForm) {
        try {
            const res: AxiosResponse<Promotion> = await axios.put(`/promotions/${promotionId}`, promotion);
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
    static async deletePromotion(promotionId: number) {
        try {
            const res: AxiosResponse = await axios.delete(`/promotions/${promotionId}`);
            return {
                success: true,
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    static async getAnalytics(analytics: AnalyticsRequest) {
        try {
            const res: AxiosResponse<PromotionAnalyticsReport> = await axios.post(`/promotions/analytics`, analytics);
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