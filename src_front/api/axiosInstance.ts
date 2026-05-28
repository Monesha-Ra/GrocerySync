import axiosLib from "axios";
import { LocalStorage } from "../utils/localStorage";

export const axios = axiosLib.create({
    baseURL:"http://localhost:8765",
//     headers:{
//         Authorization:`Bearer ${LocalStorage.getAuthToken()}`,
//     }
})

axios.interceptors.request.use((config)=>{
    const token=LocalStorage.getAuthToken();
    if (token)config.headers.Authorization=`Bearer ${token}`;
    else{
    delete config.headers.Authorization;
    }
    return config
});