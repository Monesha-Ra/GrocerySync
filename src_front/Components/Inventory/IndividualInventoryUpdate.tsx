import { useState } from "react";
import { S } from "../Global/GlobalStyle";
import { IndividualUpdateRequest, ProductForUpdate } from "../../types/InventoryTypes";
import { InventoryAPI } from "../../api/inventoryApi";
import { Link } from "react-router-dom";

export const IndividualInventoryUpdate = () => {

    const [productId, setProductId] = useState<string>("");

    const [isFetching, setIsFetching] = useState(false);

    const [existingProduct, setExistingProduct] = useState<ProductForUpdate>({ price: 0, stock: 0, productId: 0, productName: "" });

    const [newStock, setNewStock] = useState<string>("");

    const [newPrice, setNewPrice] = useState<string>("");

    const [isUpdating, setIsUpdating] = useState(false);

    const [error, setError] = useState<string>("");

    const [updateSuccess, setUpdateSuccess] = useState<string>("");

    const handleFetchProduct = async () => {
        setError("")
        // TODO: implement fetch logic

        setIsFetching(true);

        setExistingProduct({ price: 0, stock: 0, productId: 0, productName: "" });

        const res = await InventoryAPI.getProductForUpdate(Number(productId));

        if (res.success) {
            setExistingProduct(res.data!)
            setNewStock(""); setNewPrice("");
        } else {
            setError(res.error!)
        }


        setIsFetching(false);

    };

    const handleUpdate = async () => {

        // TODO: implement update logic

        setIsUpdating(true);
        const newProduct: IndividualUpdateRequest = {
            productId: Number(existingProduct.productId),
            stock: newStock ? Number(newStock) : null,
            price: newPrice ? Number(newPrice) : null,
        }
        console.log(newProduct);


        const res = await InventoryAPI.individualUpdate(newProduct);
        if (res.success) {
            setUpdateSuccess(`Product ${existingProduct.productId} updated successfully.`)
            handleFetchProduct()
        }
        setIsUpdating(false);

    };



    return (

        <div>

            {/* Lookup card */}

            <div style={S.card}>

                <p style={S.sectionTitle}>Look Up Product</p>

                <div style={{ ...S.row, marginBottom: 0 }}>

                    <div style={{ flex: 1 }}>

                        <label style={S.label}>Product ID</label>

                        <input

                            style={S.input}

                            placeholder="e.g. 1234"

                            value={productId!}

                            type="number"

                            onChange={(e) => setProductId(e.target.value)}

                            onKeyDown={(e) => e.key === "Enter" && handleFetchProduct()}


                        />

                    </div>

                    <button

                        style={{ ...S.primaryBtn, opacity: (!productId || isFetching) ? 0.5 : 1 }}

                        disabled={!productId || isFetching}

                        onClick={handleFetchProduct}

                    >

                        {isFetching ? "Fetching…" : "Get Details"}

                    </button>

                </div>

                <span className="text-danger" style={{ fontSize: "14px", fontWeight: "bold" }}>{error}</span>

            </div>

            {/* Current values display */}

            {existingProduct.productName && (

                <div style={{ ...S.card, borderColor: "rgba(79,142,247,.3)" }}>

                    <p style={S.sectionTitle}>Current Values</p>

                    <div style={S.infoBox}>

                        <div style={S.infoRow}>

                            <span style={{ color: "var(--muted)" }}>Product ID</span>

                            <span style={{ color: "var(--accent)" }}>{existingProduct.productId || "-"}</span>

                        </div>

                        <div style={{ ...S.infoRow, borderBottom: "none" }}>

                            <span style={{ color: "var(--muted)" }}>Name</span>

                            <span>{existingProduct.productName || "-"}</span>

                        </div>

                        <div style={{ ...S.infoRow, borderBottom: "none" }}>

                            <span style={{ color: "var(--muted)" }}>Stock</span>

                            <span>{existingProduct.stock || "-"}</span>

                        </div>

                        <div style={{ ...S.infoRow, borderBottom: "none" }}>

                            <span style={{ color: "var(--muted)" }}>Price</span>

                            <span>{existingProduct.price ? `Rs.${existingProduct.price}` : "-"}</span>

                        </div>

                    </div>

                </div>

            )}

            {/* Update form — only visible when product found */}

            {existingProduct.productName && (

                <div style={S.card}>

                    <p style={S.sectionTitle}>Update Values</p>

                    <div style={{ display: "grid", gridTemplateColumns: "1fr 1fr", gap: 16, marginBottom: 20 }}>

                        <div>

                            <label style={S.label}>New Stock</label>

                            <input

                                style={S.input}

                                type="number"

                                placeholder={`Current: ${existingProduct.stock}`}

                                value={newStock}

                                onChange={(e) => { setNewStock(e.target.value) }}

                            />

                        </div>

                        <div>

                            <label style={S.label}>New Price (Rs)</label>

                            <input

                                style={S.input}

                                type="number"

                                step="0.01"

                                placeholder={`Current: ${Number(existingProduct.price).toFixed(2)}`}

                                value={newPrice}

                                onChange={(e) => { setNewPrice(e.target.value) }}

                            />

                        </div>

                    </div>

                    <div style={{ display: "flex", justifyContent: "flex-end" }}>

                        <button

                            style={{

                                ...S.primaryBtn,

                                background: "linear-gradient(135deg, var(--accent) 0%, var(--accent2) 100%)",

                                opacity: (isUpdating || (!newPrice && !newStock)) ? 0.5 : 1,

                            }}

                            disabled={
                                isUpdating ||
                                (!newPrice && !newStock)
                            }

                            onClick={handleUpdate}

                        >

                            {isUpdating ? "Updating…" : "Update Inventory"}

                        </button>

                    </div>

                    {
                        updateSuccess && <span className="text-success" style={{ fontSize: "14px", fontWeight: "bold" }}>{updateSuccess} | <Link to={"/inventory/log"} >Changelog</Link> </span>
                    }
                </div>

            )}

            {/* Empty state when no product fetched yet */}

            {!existingProduct.productName && (

                <div style={{

                    textAlign: "center",

                    padding: "48px 0",

                    color: "var(--muted)",

                    fontSize: 13,

                    fontFamily: "var(--mono)",

                }}>

                    Enter a Product ID above and click <strong style={{ color: "var(--text)" }}>Get Details</strong> to begin.

                </div>

            )}

        </div>

    );

}