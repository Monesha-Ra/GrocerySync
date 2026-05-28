export type CreatePromotionForm = {
    name: string,
    type: string,
    percentage: string,
    description: string,
    isSeasonal: boolean,
    startDate: string,
    endDate: string,
}

export type UpdatePromotionForm = {
    name: string;
    type: string;
    description: string
    startDate: string;
    endDate: string
}

export type PromotionType = "FLAT_DISCOUNT" | "BUY_1_GET_1" | "BUY_2_GET_OFF" | "BUY_3_GET_OFF"

export type PromotionAnalyticsReport = {
    dailyPromotionUsage: {date:string,[key:string]:string|number}[]
    perItemUsage: {
        promotion: string,
        promotionId:number;
        promotionType:string;
        totalSales:number;
        totalQuantity:number;
        products: {
            product: string,
            quantity: number
            sales:number
        }[]
    }[],
    promotionNames:string[]
}

export type AnalyticsRequest = {
    ids:number[]
    startDate?:string;
    endDate?:string;
}