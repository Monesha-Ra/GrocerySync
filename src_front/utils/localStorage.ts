import { User } from "../types/AuthTypes";

export class LocalStorage {
    static setUserData(user: User) {
        localStorage.setItem("id", user.id.toString())
        localStorage.setItem("name", user.name);
        localStorage.setItem("auth_token", user.authToken);
        localStorage.setItem("role", user.role)
    }

    static getUserData() {
        return {
            id: localStorage.getItem("id"),
            name: localStorage.getItem("name"),
            role: localStorage.getItem("role")
        }
    }

    static getUserId() { return Number(localStorage.getItem("id")) }

    static getUserRole() { return localStorage.getItem("role") }

    static getUserName() { return localStorage.getItem("name") }

    static getAuthToken() { return localStorage.getItem("auth_token") }

    static clearUserData() { localStorage.clear() }
}