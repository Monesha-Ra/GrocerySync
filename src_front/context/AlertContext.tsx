import { createContext, ReactNode, useContext, useState } from "react";

export type AlertContextType = {
    message?: string;
    type: string;
    isVisible: boolean;
    setIsVisible: React.Dispatch<React.SetStateAction<boolean>>;
    showAlert: (alert: AlertType) => void
}

type AlertType = {
    message?: string;
    type: "success" | "danger",
    duration?: number
}

const AlertContext = createContext<AlertContextType | null>(null);

export default function AlertContextProvider({ children }: { children: ReactNode }) {
    const [message, setMessage] = useState<string>("");
    const [isVisible, setIsVisible] = useState<boolean>(false);
    const [type, setType] = useState<"success" | "danger" | "">("");

    const showAlert = ({ message, type, duration = 3000 }: AlertType) => {
        setMessage(message!);
        setType(type);
        setIsVisible(true)
        setTimeout(() => {
            setIsVisible(false);
            setMessage("")
            setType("");
        }, duration);
    }

    return <AlertContext.Provider value={{ message, type, isVisible, setIsVisible, showAlert }} >
        {children}
    </AlertContext.Provider>

}

export const useAlertContext = () => useContext(AlertContext);