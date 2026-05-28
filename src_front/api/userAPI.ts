import { HomeResponse, ProductDTO, TagDTO} from "../types/ProductTypes";
import {axios} from "./axiosInstance";
import { AxiosError, AxiosRequestConfig, AxiosResponse } from "axios";
import { ApiError } from "../types/ApiErrorType";
import { UserDTO } from "../types/ShoppingListTypes";
import { data } from "react-router-dom";
import { error } from "console";
// JWT (later)
// API.interceptors.request.use((req) => {
//   const token = localStorage.getItem("token");
//   if (token) req.headers.Authorization = `Bearer ${token}`;
//   return req;
// });


export class userAPI{
static async getProfile()
{
    try{
        const response=await axios.get<UserDTO>("/user/profile");
        
         return {
                success: true, data: response.data ,error:""
            }
    }
    catch (error){
        const err: AxiosError<ApiError> = error as AxiosError<ApiError>
       
                   return {
                       success: false,data:null,
                       error: err.response ? err.response.data.errorMessage : "Something went wrong"
                   }
    }
   
};




static async addTag(name:string){

 try{
        // console.log(name)
        const response=await axios.post<TagDTO>("/user/addTag",{tagName:name});
        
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

static async getAllTags(){

 try{
        const response=await axios.get<TagDTO[]>(`/user/tags`);
        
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




