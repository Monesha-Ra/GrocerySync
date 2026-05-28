import { HomeResponse, ProductDTO, TagDTO} from "../types/ProductTypes";
import {axios} from "./axiosInstance";
import { AxiosError, AxiosRequestConfig, AxiosResponse } from "axios";
import { ApiError } from "../types/ApiErrorType";
// JWT (later)
// API.interceptors.request.use((req) => {
//   const token = localStorage.getItem("token");
//   if (token) req.headers.Authorization = `Bearer ${token}`;
//   return req;
// });


export class HomeAPI{
static async getHomeData()
{
    try{
        const response=await axios.get<HomeResponse>("/grocsync");
        
         return {
                success: true, data: response.data 
            }
    }
    catch (error){
        const err: AxiosError<ApiError> = error as AxiosError<ApiError>
       
                   return {
                       success: false,
                       error: err.response ? err.response.data.errorMessage : "Something went wrong"
                   }
    }
   
};

// static async addToFavourite(userId:number,productId:number){


//      try{
//         const response=await axios.post<{}>("/grocsync");
//          return {
//                 success: true, data: response.data
//             }
//     }
//     catch (error){
//         const err: AxiosError<ApiError> = error as AxiosError<ApiError>
       
//                    return {
//                        success: false,
//                        error: err.response ? err.response.data.errorMessage : "Something went wrong"
//                    }
//     }
// }


static async searchProduct(name:string){

 try{
        const response=await axios.get<ProductDTO[]>("/grocsync/searchProduct",{params:{name}});
        
         return {
                success: true, data: response.data 
            }
    }
    catch (error){
        const err: AxiosError<ApiError> = error as AxiosError<ApiError>
       
                   return {
                       success: false,
                       data:[],
                       error: err.response ? err.response.data.errorMessage : "Something went wrong"
                   }
    }
    
}


static async filterProductsByTags(tags:TagDTO|null){
    try{
        const response=await axios.get<ProductDTO[]>("/grocsync/filterProductsByTags",{"params":{id:tags?.id}});
        
         return {
                success: true, data: response.data 
            }
    }
    catch (error){
        const err: AxiosError<ApiError> = error as AxiosError<ApiError>
       
                   return {
                       success: false,
                       data:[],
                       error: err.response ? err.response.data.errorMessage : "Something went wrong"
                   }
    }


}
    
static async getFavouriteProducts(ids:number[]){

 try{
        const response=await axios.post<ProductDTO[]>("/grocsync/favProducts",ids);
        //console.log(response.data.length)
         return {
                success: true, data: response.data
            }
    }
    catch (error){
        const err: AxiosError<ApiError> = error as AxiosError<ApiError>
       
                   return {
                       success: false,
                       data:[],
                       error: err.response ? err.response.data.errorMessage : "Something went wrong"
                   }
    }
}

}




