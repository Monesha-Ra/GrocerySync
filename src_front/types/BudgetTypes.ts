export interface BudgetRequestDTO {
    budgetAmount: number;
    budgetType: "MONTHLY" | "WEEKLY"; // e.g., "MONTHLY"
    budgetStartDate: string; // ISO date string
    budgetEndDate: string;   // ISO date string
}

export interface BudgetResponseDTO {
    budgetAmount: number;
    remainingBudget: number;
    spentAmount:number;
    budgetType: "MONTHLY" | "WEEKLY";
    budgetStartDate: string;
    budgetEndDate: string;
}