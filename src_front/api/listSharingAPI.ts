import { axios } from "./axiosInstance";
import { ApiError } from "../types/ApiErrorType";
import { AxiosError, AxiosRequestConfig, AxiosResponse } from "axios";

import { ShoppingListSharingRequestDTO } from "../types/SharingListType";
import { PermissionType } from "../types/SharingListType";
export class ListSharingAPI{

    static async getShares(shoppingListId: number)
    {
        try {
            const response = await axios.get('/sharing/getAllShares',{params:{shoppingListId}});
            return {
                success: true, data: response.data, error: ""
            }
        }
        catch (error) {
            const err: AxiosError<ApiError> = error as AxiosError<ApiError>

            return {
                success: false, data: null,
                error: err.response ? err.response.data.errorMessage : "Something went wrong"
            }
        }
    }
     static async getUserShares()
    {
        try {
            const response = await axios.get('/sharing/getAllUserShares');
            return {
                success: true, data: response.data, error: ""
            }
        }
        catch (error) {
            const err: AxiosError<ApiError> = error as AxiosError<ApiError>

            return {
                success: false, data: null,
                error: err.response ? err.response.data.errorMessage : "Something went wrong"
            }
        }
    }
    static async shareList(shoppingListId: number,email:string,permission:PermissionType)
    {
        try {
            const  requestbody:ShoppingListSharingRequestDTO={shoppingListId,email,permission};
            const response = await axios.post('/sharing/share',{shoppingListId,email,permission});
            return {
                success: true, data: response.data, error: ""
            }
        }
        catch (error) {
            const err: AxiosError<ApiError> = error as AxiosError<ApiError>

            return {
                success: false, data: null,
                error: err.response ? err.response.data.errorMessage : "Something went wrong"
            }
        }
    }
    static async updateSharePermission(shareId:number,permission:PermissionType)
    {
        try {
            const response = await axios.put('/sharing/update',null,{params:{shareId:shareId,permission:permission}});
            return {
                success: true, data: response.data, error: ""
            }
        }
        catch (error) {
            const err: AxiosError<ApiError> = error as AxiosError<ApiError>

            return {
                success: false, data: null,
                error: err.response ? err.response.data.errorMessage : "Something went wrong"
            }
        }
    }
    // static async removeSharedUser(shareId:number)
    // {
    //     try {
    //         const response = await axios.delete('/sharing/${shareId}');
    //         return {
    //             success: true, data: response.data, error: ""
    //         }
    //     }
    //     catch (error) {
    //         const err: AxiosError<ApiError> = error as AxiosError<ApiError>

    //         return {
    //             success: false, data: null,
    //             error: err.response ? err.response.data.errorMessage : "Something went wrong"
    //         }
    //     }
    // }

    static async getViewLists(shoppingListId:number)
    {
        try {
            const response = await axios.get('/sharing/viewLists',{params:{shoppingListId:shoppingListId}});
            return {
                success: true, data: response.data, error: ""
            }
        }
        catch (error) {
            const err: AxiosError<ApiError> = error as AxiosError<ApiError>

            return {
                success: false, data: null,
                error: err.response ? err.response.data.errorMessage : "Something went wrong"
            }
        }
    }




};