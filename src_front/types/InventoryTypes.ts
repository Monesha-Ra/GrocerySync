export type StockReport = {
    rowNum: number;
    productId: number;
    stock: number;
    price: number;
    errors: string[];
}

export type StockUpdateResponse = {
    rowNum: number,
    isSuccess: boolean,
    data: StockReport,
    errors: string[]
}

export type InventoryChangeLog = {
    id: number,
    productId: number,
    productName: string,
    oldPrice: number,
    oldStock: number,
    newPrice: number,
    newStock: number,
    recordedAt: string
}

export type ProductForUpdate = {
    productId: number,
    productName: string;
    price: number;
    stock: number;
}

export type IndividualUpdateRequest = {
    productId: number;
    stock: number | null;
    price: number | null;
}