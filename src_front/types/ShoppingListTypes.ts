import { User } from "./AuthTypes";
import { ProductDTO, TagDTO } from "./ProductTypes";
import { PromotionType } from "./PromotionTypes";
import { Note, ShoppingListSharedUsers } from "./SharingListType";
import { ShoppingListItemLogDTO } from "./SharingListType";
export interface CartItem{
    id:number;
    emoji:string;
    name:string;
    category:string;
    qty:number;
    unit:string;

    productId:number;
    storeId:number;
    price:number;

}

export interface GroceryList{
    id:number;
    name:string;
    emoji:string;
    count:number;
    tag:string;
}

export enum UserRole{
    USER="USER",
    ADMIN="ADMIN"
}

export interface UserDTO{
    id:number;
    name:string;
    phone:number;
    email:string;
   // password?:string;
    role:UserRole;
    address:string;
    createdAt:string;
    tags:TagDTO[];
    shoppingListSharing:ShoppingListSharedUsers[];
    shoppingListItemLog:ShoppingListItemLogDTO[];
    notes:Note[];
}

export interface StoreDTO{
    id:number;
    name:string;
    location:string;
    admin:UserDTO;
    createdAt:string;
}



export interface StorePriceDTO {
  storeId: number;
  storeName: string;
  price: number; 
  stockQuantity: number;
  lastUpdated: string;
  promotion :PromotionDTO;
}

export interface ProductPriceComparisonDTO {
  productId: number;
  productName: string;
  unit: string;
  prices: StorePriceDTO[];
  
}

export interface PromotionDTO{
    id: number;
    name: string;
    type: PromotionType;
    percentage?: number;
    description?: string;
    startDate: string;
    endDate: string;
    isSeasonal: boolean;
}

export interface PriceComparisonRequestDTO{
    productIds:number[],
    storeIds:number[]
}

export interface ShoppingListItemDTO {
  id: number;
  product:ProductDTO;
    quantity:number;
    // shoppingList?:ShoppingListDTO;
    notes:Note[];
    shoppingListItemLog:ShoppingListItemLogDTO[];
   
    notificationThreshold:number;
}



export interface ShoppingListDTO{
    id:number;
    user:UserDTO;
    name:string;
    tag:string;
    createdAt:string;
    recurring:boolean;
    shoppingListItems:ShoppingListItemDTO[];
    shoppingListSharing:ShoppingListSharedUsers[];

}



// export type ShoppingList={
//     id:number;
//     user:User;
//     name:string;
//     tag:string;
//     createdAt:string;
//     shoppingListItems:ShoppingListItemDTO[];

// }