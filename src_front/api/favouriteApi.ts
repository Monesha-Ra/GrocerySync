import { HomeResponse, ProductDTO, TagDTO} from "../types/ProductTypes";
import {axios} from "./axiosInstance";
import { AxiosError, AxiosRequestConfig, AxiosResponse } from "axios";
import { ApiError } from "../types/ApiErrorType";

export class FavouriteAPI{



    static async toggleFavourite(productId:number){
        try{
            const res=await axios.post<boolean>(`/favourite/toggle/${productId}`);
            return {
                data:res.data,success:true
            }
        }

         catch (error){
        const err: AxiosError<ApiError> = error as AxiosError<ApiError>
       
                   return {
                       success: false,
                       error: err.response ? err.response.data.errorMessage : "Something went wrong"
                   }
    }
    }



    static async getAllFavourites(){
         try{
            const res=await axios.get<number[]>("/favourite/getAllFavourites");

            return {
                data:res.data,success:true
            }
        }

         catch (error){
        const err: AxiosError<ApiError> = error as AxiosError<ApiError>
       
                   return {
                       success: false,
                       error: err.response ? err.response.data.errorMessage : "Something went wrong"
                   }
    }
    }

}