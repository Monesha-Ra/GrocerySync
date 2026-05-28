import { AxiosError, AxiosResponse } from "axios";
import { axios } from "./axiosInstance";
import { DeliverySchedule, PurchaseListItem, ScheduleEntry, ScheduleUpdatePayload, StoreSlotInfo } from "../types/SchedulingTypes";
import { ApiError } from "../types/ApiErrorType";

export class ScheduleAPI {
    static async getSlots(purchaseListId: number) {
        try {
            const res: AxiosResponse<StoreSlotInfo[]> = await axios.get(`/delivery/slots/${purchaseListId}`);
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

    static async getPurchaseListItems(purchaseListId:number){
        try {
            const res: AxiosResponse<{purchaseListItems:PurchaseListItem[]}> = await axios.get(`/purchaselists/${purchaseListId}`);
            return {
                success: true,
                data: res.data.purchaseListItems
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    static async scheduleDelivery(payload:ScheduleEntry[]){
        try {
            const res:AxiosResponse<DeliverySchedule[]> = await axios.post("/delivery",payload);
            return {
                success:true,
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    static async getMySchedules(){
        try {
            const res:AxiosResponse<DeliverySchedule[]> = await axios.get("/delivery/my");
            return {
                success:true,
                data:res.data
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    static async updateSchedule(scheduleId:number, payload:ScheduleUpdatePayload){
        try {
            const res:AxiosResponse<DeliverySchedule> = await axios.put(`/delivery/${scheduleId}`,payload);
            return {success:true,data:res.data}
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
        
    }

    static async deleteSchedule(scheduleId:number){
        try {
            const res:AxiosResponse<DeliverySchedule> = await axios.delete(`/delivery/${scheduleId}`);
            return {success:true}
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
        
    }

    static async completeSchedule(scheduleId:number){
        try {
            const res:AxiosResponse<DeliverySchedule> = await axios.patch(`/delivery/${scheduleId}`);
            return {success:true}
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
        
    }
}