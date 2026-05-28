
import { User } from "./AuthTypes"
import { ShoppingListDTO, ShoppingListItemDTO, UserDTO } from "./ShoppingListTypes"

export type ShoppingListSharingRequestDTO={
shoppingListId:number,
email:string,
permission:PermissionType

}
export enum PermissionType{
    READ="READ",
    UPDATE="UPDATE"
}
export enum ActionType{
     ADD="ADD",
    UPDATE="UPDATE",
   DELETE="DELETE",ADD_NOTE="ADD_NOTE",DELETE_NOTE="DELETE_NOTE",
   EDIT_NOTE="EDIT_NOTE"
}

export type ShoppingListSharedUsers={
    id:number,
    user:UserDTO,
    shoppingList:ShoppingListDTO;
    permission:PermissionType;
    createdAt:string;
    updatedAt:string;

}
export type Note={

    id:number,
    user:UserDTO,
    shoppingListItem:ShoppingListItemDTO,
    note:string;
    createdAt:string
}

export type ShoppingListItemLogDTO={
    id:number;
    user:UserDTO;
    shoppingListItem:ShoppingListItemDTO;
    action:ActionType;
    recurring_list_log:boolean;
    createdAt:string;
}

export type AddNotesRequestDTO={

    note:string;
    shoppingListItem:ShoppingListItemDTO;
}