import { AnimatePresence, motion } from "framer-motion"
import { AlertContextType, useAlertContext } from "../../context/AlertContext"
import { useEffect } from "react";



export default function GlobalAlert() {
    const { message, isVisible, type, setIsVisible }: AlertContextType = useAlertContext() as AlertContextType;


    return (
        <AnimatePresence mode="wait" >
            {isVisible &&
                <motion.div
                    key={message}
                    initial={{ opacity: 0 }}
                    animate={{ opacity: 1 }}
                    exit={{ opacity: 0 }}
                    transition={{ duration: 0.1 }}
                // className="d-flex justify-content-end"
                >

                    <div className={`alert alert-${type} position-fixed top-0 w-100`} style={{ zIndex: 999 }}>
                        <div className="d-flex justify-content-between">
                            {message}
                            <strong onClick={() => { setIsVisible(false) }} style={{ cursor: "pointer" }} >✕</strong>
                        </div>
                    </div>
                </motion.div>}
        </AnimatePresence>
    )
}