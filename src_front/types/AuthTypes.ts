export type LoginRequest = {
    email:string;
    password:string;
}

export enum UserRole{
    USER = "USER",ADMIN="ADMIN"
}

export type User = {
    authToken:string;
    role:UserRole
    id:number;
    name:string;
}


