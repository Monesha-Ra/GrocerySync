import { ShoppingListItemDTO } from "./ShoppingListTypes"; 
export interface TemplateShoppingListDTO { 
     id: number;  name: string;  tag?: string; 
      templateShoppingListItems
: ShoppingListItemDTO[]; }