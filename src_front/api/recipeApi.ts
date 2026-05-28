import { axios } from "./axiosInstance";

export class RecipeAPI {

    static async getAllProducts() {
        try {
            const res = await axios.get(`/grocsync/products`);
            return { success: true, data: res.data };
        } catch (e: any) {
            return { success: false, error: e.response?.data?.errorMessage || "Something went wrong" };
        }
    }

   static async searchByIngredient(ingredient: string) {
       try {
           const res = await axios.get(`/recipes/search?ingredient=${ingredient}`);
           return { success: true, data: res.data };
       } catch (e: any) {
           return { success: false, error: e.response?.data?.errorMessage || "Something went wrong" };
       }
   }

   static async getRecipesByShoppingList(shoppingListId: number) {
       try {
           const res = await axios.get(`/recipes/byList/${shoppingListId}`);
           return { success: true, data: res.data };
       } catch (e: any) {
           return { success: false, error: e.response?.data?.errorMessage || "Something went wrong" };
       }
   }

   static async getRecipesByPantry() {
       try {
           const res = await axios.get(`/recipes/byPantry`);
           return { success: true, data: res.data };
       } catch (e: any) {
           return { success: false, error: e.response?.data?.errorMessage || "Something went wrong" };
       }
   }

   static async getPantry() {
       try {
           const res = await axios.get(`/recipes/pantry`);
           return { success: true, data: res.data };
       } catch (e: any) {
           return { success: false, error: e.response?.data?.errorMessage || "Something went wrong" };
       }
   }

   static async addToPantry(productId: number, quantity: number, unit: string) {
       try {
           const res = await axios.post(`/recipes/pantry`, { productId, quantity, unit });
           return { success: true, data: res.data };
       } catch (e: any) {
           return { success: false, error: e.response?.data?.errorMessage || "Something went wrong" };
       }
   }

   static async addCustomToPantry(itemName: string, quantity: number, unit: string) {
    try {
        const res = await axios.post(`/recipes/pantry/custom`, { itemName, quantity, unit });
        return { success: true, data: res.data };
    } catch (e: any) {
        return { success: false, error: e.response?.data?.errorMessage || "Something went wrong" };
    }
}

   static async removeFromPantry(pantryItemId: number) {
       try {
           await axios.delete(`/recipes/pantry/${pantryItemId}`);
           return { success: true };
       } catch (e: any) {
           return { success: false, error: e.response?.data?.errorMessage || "Something went wrong" };
       }
   }
}