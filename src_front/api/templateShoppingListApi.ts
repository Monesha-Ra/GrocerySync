
import { axios } from "./axiosInstance";
export const TemplateShoppingListAPI =
{
    getAllTemplates: async () => {
        const res = await axios.get("/template-shopping-lists");
        return res.data;
    },
    createTemplate: async (name: string) => {
        const res = await axios.post("/template-shopping-lists",
            { name });
        return res.data;
    },
    deleteTemplate: async (id: number) => {
        await axios.delete(`/template-shopping-lists/${id}`);
    }, addItemToTemplate: async (
        templateId: number,
        productId: number) => {
        await axios.post(
            `/template-shopping-lists/${templateId}/items/${productId}`
        );
    },
    createShoppingListFromTemplate: async (templateId: number) => {
        const res = await axios.post(`/template-shopping-lists/templates/${templateId}/use`);
        return res.data;
    },

    getTemplateById: async (id: number) => {

        const res = await axios.get(
            `/template-shoppinglists/${id}`
        );

        return res.data;
    },




};
