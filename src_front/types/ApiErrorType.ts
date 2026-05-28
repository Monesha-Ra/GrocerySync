export type ApiError = {
    statusCode:number;
    errorCode:string;
    errorMessage:string;
    timestamp:string;
    errors:string[]
}