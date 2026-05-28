
export type ProductDTO={
id:number;
name:string;
description:string;
category:string;
subCategory:string;
brand:string;
nutritionInformation:string;
allergenWarnings:string;
ingredientsList:string;
url:string;
health_score:number;
tags:TagDTO[];
createdAt:string;

}
export type TagDTO={
    id:number;
    name:string;
    created_at:string;
}
export type Favourite={
userId:number;
productId:number;

}
export type Promotion = {

    id: number;
    name: string;
    type: string;
    percentage: number;
    description: string;
    isSeasonal: boolean;
    store: Store;
    startDate: string;
    endDate: string;
}


export type Store = {
    id: number;
    name: string;
    location: string;
    adminEmailId: string;
    createdAt: string;

}

export type InventoryItem = {
    id: number;
    store: Store;
    product: ProductDTO;
    price: number;
    stock: number;
    rating: number;
    promotion: Promotion | null;
    createdAt: string;
    updatedAt: string;
    isSuggested: boolean
}

export type HomeResponse = {
    products: ProductDTO[],
    inventoryItems: InventoryItem[]
}

export interface DailySalesData {
 date: string;
 total: number;
 promoted: number;
 unpromoted: number;
}

export interface ProductMetric {
 product: string;
 quantity?: number;
 sales?: number;
}

export interface PeakTimeMetric {
 quantity: number;
 interval?: string; // e.g., "12:00 PM - 01:00 PM"
 day?: string;      // e.g., "Friday"
}

export interface TrendMetric {
 month: number;
 sales: number;
}

// 🟢 Complete type mapping your backend ProductAnalyticsReportDTO structure
export interface ProductAnalyticsReport {
 sales: {
   totalSales: number;
   withPromotionSales: number;
   withoutPromotionSales: number;
   averagePerPurchaseList: number | null;
   averageSalePerformance: number;
   dailySales: DailySalesData[];
 };
 popularItems: {
   byQuantity: ProductMetric[];
   promotedByQuantity: ProductMetric[];
   unpromotedByQuantity: ProductMetric[];
   byRevenue: ProductMetric[];
   promotedByRevenue: ProductMetric[];
   unpromotedByRevenue: ProductMetric[];
 };
 peakShoppingTimes: {
   peakShoppingHours: PeakTimeMetric[];
   peakShoppingDays: PeakTimeMetric[];
 };
 trends: {
   monthlySales: TrendMetric[];
   industrySales: TrendMetric[];
   percentageChangeSinceLastMonth: number;
 };
}