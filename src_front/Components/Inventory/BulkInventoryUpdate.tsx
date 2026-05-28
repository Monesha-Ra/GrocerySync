import { ChangeEvent, DragEventHandler, FC, useState } from "react";
import { S } from "../Global/GlobalStyle";
import { StockReport, StockUpdateResponse } from "../../types/InventoryTypes";
import { StockUpdateReport } from "./StockUpdateReport";
import { InventoryAPI } from "../../api/inventoryApi";

export const BulkInventoryUpdate: FC = () => {

    const [selectedFile, setSelectedFile] = useState<File | null>(null);

    const [isUploading, setIsUploading] = useState<boolean>(false);

    const [reportRows, setReportRows] = useState<StockUpdateResponse[]>([]);
    const [dragging, setDragging] = useState(false);

    const handleFileChange = (file: File) => {

        setSelectedFile(file);

        setReportRows([]); // clear previous report on new file select

    };

    const handleUpload = async () => {

        // console.log(selectedFile);

        setIsUploading(true)
        const result = await InventoryAPI.bulkUpdate(selectedFile!);
        if (!result.success) {
            alert(result.error)
            return;
        }

        setReportRows(result.data!)
        setIsUploading(false)

    };

    const handleDrop: DragEventHandler<HTMLDivElement> = (e) => {

        e.preventDefault();

        setDragging(false);

        const file = e.dataTransfer && e.dataTransfer.files?.[0];

        if (file) handleFileChange(file)

    };

    const handleFileInput = (e: ChangeEvent<HTMLInputElement>) => {

        const file = e.target.files?.[0];

        if (file) handleFileChange(file)

    };

    return (

        <div>

            {/* Upload card */}

            <div style={S.card}>

                <p style={S.sectionTitle}>Upload Excel File</p>

                {/* Drop zone */}

                <div

                    onDragOver={(e) => { e.preventDefault(); setDragging(true); }}

                    onDragLeave={() => setDragging(false)}

                    onDrop={handleDrop}

                    style={{

                        border: `2px dashed ${dragging ? "var(--accent)" : "var(--border)"}`,

                        borderRadius: "var(--radius)",

                        padding: "36px 24px",

                        textAlign: "center",

                        transition: "all .2s",

                        background: dragging ? "rgba(37,99,235,.06)" : "var(--bg)",

                        cursor: "pointer",

                        marginBottom: 16,

                    }}

                    onClick={() => document.getElementById("bulk-file-input")!.click()}

                >

                    <div style={{ fontSize: 28, marginBottom: 10 }}>📂</div>

                    <p style={{ color: "var(--muted)", fontSize: 13 }}>

                        Drag & drop your <strong style={{ color: "var(--text)" }}>.xlsx / .xls</strong> file here,

                        or <span style={{ color: "var(--accent)", cursor: "pointer" }}>browse</span>

                    </p>

                    {selectedFile && (

                        <p style={{

                            marginTop: 10,

                            fontFamily: "var(--mono)",

                            fontSize: 12,

                            color: "var(--success)",

                        }}>

                            ✓ {selectedFile.name}

                        </p>

                    )}

                    <input

                        id="bulk-file-input"

                        type="file"

                        accept=".xlsx,.xls,.csv"

                        style={{ display: "none" }}

                        onChange={handleFileInput}

                    />

                </div>

                <div style={{ display: "flex", justifyContent: "flex-end" }}>

                    <button

                        style={{ ...S.primaryBtn, opacity: (!selectedFile || isUploading) ? 0.5 : 1 }}

                        disabled={!selectedFile || isUploading}

                        onClick={handleUpload}

                    >

                        {isUploading ? "Uploading…" : "Upload & Process"}

                    </button>

                </div>

            </div>

            {/* Report card */}

            <div style={S.card}>

                <p style={S.sectionTitle}>

                    Update Report

                    {reportRows.length > 0 && (

                        <span style={{

                            marginLeft: 10,

                            fontSize: 10,

                            background: "var(--border)",

                            padding: "2px 8px",

                            borderRadius: 20,

                            color: "var(--muted)",

                        }}>

                            {reportRows.length} rows

                        </span>

                    )}

                </p>

                <StockUpdateReport rows={reportRows} />

            </div>

        </div>

    );

}