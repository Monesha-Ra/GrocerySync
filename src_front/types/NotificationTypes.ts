import { ShoppingListDTO } from "./ShoppingListTypes";

export interface Notification {

    id: number;
    message: string;
    name: string;
    type: "PROMOTION" | "DELIVERY" | "RECURRING_LIST";
    isRead: boolean;
    shoppingList:partialShoppingListDTO
}

export type partialShoppingListDTO={
    id:number;
    name:string;
}

