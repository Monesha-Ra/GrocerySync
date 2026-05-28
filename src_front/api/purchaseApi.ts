import { axios } from "../api/axiosInstance";

export interface PurchaseListItemRequestDTO {
  productId: number;
  storeId: number;
  quantity: number;
  priceAtPurchase: number;
}

export interface PurchaseListResponseDTO{

  id:number;
  totalAmount:number;
  createdAt:string;
}

export const createPurchaseList = async (
  items: PurchaseListItemRequestDTO[]
) :Promise<PurchaseListResponseDTO>=> {
  const response = await axios.post("/purchaselists", items);
  return response.data;
};
