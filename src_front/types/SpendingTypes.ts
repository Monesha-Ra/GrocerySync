export interface SpendingDataPoint {
    date: string;
    totalAmount: number;
   }
   
   export type SpendingFilter =
    | "THIS_WEEK"
    | "LAST_10_DAYS"
    | "THIS_MONTH"
    | "LAST_MONTH"
    | "LAST_6_MONTHS"
    | "CUSTOM";