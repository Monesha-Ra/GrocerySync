import { AxiosError, AxiosResponse } from "axios";
import { axios } from "./axiosInstance";
import { ApiError } from "../types/ApiErrorType";
import { Notification } from "../types/NotificationTypes";

export class NotificationAPI {
    static async getNotifications() {
        try {
            // const res: AxiosResponse<Notification[]> = await axios.get("/notifications");
            const res= await axios.get("/notifications");
            return {
                success: true,
                data: res.data.map((n:any) => ({
                    ...n,
                    isRead: n.isRead != null ? n.isRead : false
                })) as Notification[]
            }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
    }


    static async deleteNotifications(notificationId:number){
        try {
            const res:AxiosResponse<Notification> = await axios.delete(`/notifications/${notificationId}`);
            return {success:true}
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
        
    }

    static async markAsRead(notificationId:number){
        try {
            const res:AxiosResponse<Notification> = await axios.patch(`/notifications/${notificationId}`);
            return {success:true};
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>

            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }
        }
        
    }
}