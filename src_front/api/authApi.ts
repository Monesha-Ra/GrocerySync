import { Axios, AxiosError, AxiosResponse } from "axios";
import { LoginRequest, User } from "../types/AuthTypes";
import { axios } from "./axiosInstance";
import { ApiError } from "../types/ApiErrorType";
import { LocalStorage } from "../utils/localStorage";

export class AuthAPI {
    static async login(loginRequest: LoginRequest) {
        try {
            const res: AxiosResponse<User> = await axios.post("/auth/login", loginRequest, { headers: { Authorization: null } });
            LocalStorage.setUserData(res.data);
            return { success: true }
        } catch (e) {
            const error: AxiosError<ApiError> = e as AxiosError<ApiError>;
            return {
                success: false,
                error: error.response ? error.response.data.errorMessage : "Something went wrong"
            }

        }
    }

    static async logout(){
        LocalStorage.clearUserData();
    }
}