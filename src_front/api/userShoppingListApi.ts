import { data } from "react-router-dom";
import {  ShoppingListDTO,ShoppingListItemDTO } from "../types/ShoppingListTypes";
import { ShoppingListItemLogDTO } from "../types/SharingListType";
import { ProductDTO } from "../types/ProductTypes";
import {axios} from "./axiosInstance";
import { AxiosError } from "axios";
import { ApiError } from "../types/ApiErrorType";


export class ShoppingListAPI{

    static async getUserLists(){
        try{
            const res=await axios.get<ShoppingListDTO[]>("/shoppinglists");
            return {
                success:true,data:res.data
            };

        }
        catch (e){
            const err=e as AxiosError<ApiError>;
            return {
                success:false,error:err.response?.data?.errorMessage
            }
        }
    }
    static async addToLists(shoppingListId:number,productId:number){
        try{
            const res=await axios.post(`/shoppinglists/${shoppingListId}/items/${productId}`);
            return {
                success:true
            };

        }
        catch (e){
            const err=e as AxiosError<ApiError>;
            return {
                success:false,error:err.response?.data?.errorMessage
            }
        }

    }
     static async getProduct(id:number){
        try{
            const res=await axios.get<ProductDTO>(`/grocsync/getProductById/${id}`);
            return {
                success:true,data:res.data
            };

        }
        catch (e){
            const err=e as AxiosError<ApiError>;
            return {
                success:false,error:err.response?.data?.errorMessage,data:null
            }
        }
    }
    static async getShoppingListById(id:number){
        try{
            const res=await axios.get<ShoppingListDTO>(`/shoppinglists/${id}`);
            return {
                success:true,data:res.data
            };

        }
        catch (e){
            const err=e as AxiosError<ApiError>;
            return {
                success:false,error:err.response?.data?.errorMessage,data:null
            }
        }
    }
    static async updateQty(itemId:number,qty:number){
        try{
           const res=await axios.put(`/shoppinglists/items/${itemId}/quantity`, null, { params: { qty: qty } });
            return {
                success:true,data:res.data
            };

        }
        catch (e){
            const err=e as AxiosError<ApiError>;
            return {
                success:false,error:err.response?.data?.errorMessage,data:null
            }
        }
    }
      static async getShoppingListLogs(shoppingListId:number){
        try{
            const res=await axios.get<ShoppingListItemLogDTO[]>(`/shoppinglists/logs`,{params:{shoppingListId}});
            return {
                success:true,data:res.data
            };

        }
        catch (e){
            const err=e as AxiosError<ApiError>;
            return {
                success:false,error:err.response?.data?.errorMessage,data:null
            }
        }
    }

};