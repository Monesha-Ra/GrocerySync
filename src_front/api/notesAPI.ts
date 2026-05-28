import { axios } from "./axiosInstance";
import { ApiError } from "../types/ApiErrorType";
import { AxiosError, AxiosRequestConfig, AxiosResponse } from "axios";

import { AddNotesRequestDTO, ShoppingListSharingRequestDTO } from "../types/SharingListType";
import { PermissionType } from "../types/SharingListType";
export class NotesAPI{

    static async addNote(note:AddNotesRequestDTO)
    {
        try {
         
            const response = await axios.post('/notes/addnote',note);
            return {
                success: true, data: response.data, error: ""
            }
        }
        catch (error) {
            const err: AxiosError<ApiError> = error as AxiosError<ApiError>

            return {
                success: false, data: null,
                error: err.response ? err.response.data.errorMessage : "Something went wrong"
            }
        }
    }

    
    static async getAllNotes(shoppingListItemId:number)
    {
        try {
         
            const response = await axios.get('/notes/allnotes',{params:{shoppingListItemId}});
            return {
                success: true, data: response.data, error: ""
            }
        }
        catch (error) {
            const err: AxiosError<ApiError> = error as AxiosError<ApiError>

            return {
                success: false, data: null,
                error: err.response ? err.response.data.errorMessage : "Something went wrong"
            }
        }
    }
     static async editNote(noteId:number,note:string)
    {
        try {
         
            const response = await axios.put('/notes/editnote',null,{params:{noteId,note}});
            return {
                success: true, data: response.data, error: ""
            }
        }
        catch (error) {
            const err: AxiosError<ApiError> = error as AxiosError<ApiError>

            return {
                success: false, data: null,
                error: err.response ? err.response.data.errorMessage : "Something went wrong"
            }
        }
    }
     static async deleteNote(noteId:number)
    {
        try {
         
            const response = await axios.delete('/notes/deletenote',{params:{noteId}});
            return {
                success: true, data: response.data, error: ""
            }
        }
        catch (error) {
            const err: AxiosError<ApiError> = error as AxiosError<ApiError>

            return {
                success: false, data: null,
                error: err.response ? err.response.data.errorMessage : "Something went wrong"
            }
        }
    }
}