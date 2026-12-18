import { useEffect, useState } from "react";
import { api, StockItem, Warehouse } from "../../api/client";
import { t } from "../../i18n";

export default function AdminInventory() {
  const [warehouses, setWarehouses] = useState<Warehouse[]>([]);
  const [items, setItems] = useState<StockItem[]>([]);
  const [lowStock, setLowStock] = useState<StockItem[]>([]);
  const [skuFilter, setSkuFilter] = useState("");
  const [warehouse, setWarehouse] = useState({ name: "", city: "", address: "" });
  const [stock, setStock] = useState({ warehouseId: "", sku: "", quantityOnHand: "0", lowStockThreshold: "5" });
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  const load = async () => {
    try {
      const [warehousesRes, itemsRes] = await Promise.all([
        api.warehouses(),
        api.stockItems({ sku: skuFilter || undefined }),
      ]);
      setWarehouses(warehousesRes.data);
      setItems(itemsRes.data);
      const lowStockRes = await api.lowStockItems();
      setLowStock(lowStockRes.data);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, [skuFilter]);

  const createWarehouse = async () => {
    try {
      await api.createWarehouse(warehouse);
      setWarehouse({ name: "", city: "", address: "" });
      setMessage(t("pages.admin.AdminInventory.1"));
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const createStock = async () => {
    try {
      await api.createStockItem({
        warehouseId: stock.warehouseId,
        sku: stock.sku,
        quantityOnHand: Number(stock.quantityOnHand) || 0,
        lowStockThreshold: Number(stock.lowStockThreshold) || undefined,
      });
      setStock({ ...stock, sku: "", quantityOnHand: "0" });
      setMessage(t("pages.admin.AdminInventory.2"));
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  const adjust = async (item: StockItem, delta: number) => {
    try {
      await api.adjustStock(item.id, delta);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div className="space-y-6">
      {error && <p className="text-red-600 text-sm">{error}</p>}
      {message && <p className="text-green-600 text-sm">{message}</p>}

      {lowStock.length > 0 && (
        <div className="rounded-2xl border border-amber-300 bg-amber-50 p-4">
          <p className="font-semibold text-amber-800">
            {t("pages.admin.AdminInventory.3")} {lowStock.length} {t("pages.admin.AdminInventory.4")}
          </p>
          <div className="flex flex-wrap gap-2 mt-3">
            {lowStock.map((item) => (
              <span
                key={item.id}
                className="rounded-full bg-white border border-amber-300 px-3 py-1 text-xs text-amber-800"
              >
                {item.sku} — {item.availableQuantity} {t("pages.admin.AdminInventory.5")}
              </span>
            ))}
          </div>
        </div>
      )}

      <div className="card p-5 space-y-3">
        <h2 className="font-semibold">{t("pages.admin.AdminInventory.6")}</h2>
        <div className="grid md:grid-cols-3 gap-3">
          <input
            className="input"
            placeholder={t("pages.admin.AdminInventory.7")}
            value={warehouse.name}
            onChange={(e) => setWarehouse({ ...warehouse, name: e.target.value })}
          />
          <input
            className="input"
            placeholder={t("pages.admin.AdminInventory.8")}
            value={warehouse.city}
            onChange={(e) => setWarehouse({ ...warehouse, city: e.target.value })}
          />
          <input
            className="input"
            placeholder={t("pages.admin.AdminInventory.9")}
            value={warehouse.address}
            onChange={(e) => setWarehouse({ ...warehouse, address: e.target.value })}
          />
        </div>
        <button className="btn" onClick={createWarehouse}>
          {t("pages.admin.AdminInventory.10")}
        </button>
      </div>

      <div className="card p-5 space-y-3">
        <h2 className="font-semibold">{t("pages.admin.AdminInventory.11")}</h2>
        <div className="grid md:grid-cols-4 gap-3">
          <select
            className="input"
            value={stock.warehouseId}
            onChange={(e) => setStock({ ...stock, warehouseId: e.target.value })}
          >
            <option value="">{t("pages.admin.AdminInventory.12")}</option>
            {warehouses.map((item) => (
              <option key={item.id} value={item.id}>
                {item.name}
              </option>
            ))}
          </select>
          <input
            className="input"
            placeholder="SKU"
            value={stock.sku}
            onChange={(e) => setStock({ ...stock, sku: e.target.value })}
          />
          <input
            className="input"
            placeholder={t("pages.admin.AdminInventory.13")}
            value={stock.quantityOnHand}
            onChange={(e) => setStock({ ...stock, quantityOnHand: e.target.value })}
          />
          <input
            className="input"
            placeholder={t("pages.admin.AdminInventory.14")}
            value={stock.lowStockThreshold}
            onChange={(e) => setStock({ ...stock, lowStockThreshold: e.target.value })}
          />
        </div>
        <button className="btn" onClick={createStock}>
          {t("pages.admin.AdminInventory.15")}
        </button>
      </div>

      <div className="flex items-center gap-3">
        <h2 className="font-semibold">{t("pages.admin.AdminInventory.16")}</h2>
        <input
          className="input md:w-64"
          placeholder={t("pages.admin.AdminInventory.17")}
          value={skuFilter}
          onChange={(e) => setSkuFilter(e.target.value)}
        />
      </div>
      <div className="card overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-500">
            <tr>
              <th className="text-right p-3">SKU</th>
              <th className="text-right p-3">{t("pages.admin.AdminInventory.18")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminInventory.19")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminInventory.20")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminInventory.21")}</th>
              <th className="text-right p-3">{t("pages.admin.AdminInventory.22")}</th>
            </tr>
          </thead>
          <tbody>
            {items.length === 0 ? (
              <tr>
                <td colSpan={6} className="p-6 text-center text-slate-500">
                  {t("pages.admin.AdminInventory.23")}
                </td>
              </tr>
            ) : (
              items.map((item) => (
                <tr key={item.id} className="border-t border-slate-100">
                  <td className="p-3">{item.sku}</td>
                  <td className="p-3">{item.quantityOnHand}</td>
                  <td className="p-3">{item.quantityReserved}</td>
                  <td className="p-3">{item.availableQuantity}</td>
                  <td className="p-3">
                    {item.lowStock ? (
                      <span className="text-red-600">{t("pages.admin.AdminInventory.24")}</span>
                    ) : (
                      <span className="text-green-600">{t("pages.admin.AdminInventory.25")}</span>
                    )}
                  </td>
                  <td className="p-3 flex gap-2">
                    <button className="btn-outline py-1 px-2" onClick={() => adjust(item, 1)}>
                      {t("pages.admin.AdminInventory.26")}
                    </button>
                    <button className="btn-outline py-1 px-2" onClick={() => adjust(item, -1)}>
                      {t("pages.admin.AdminInventory.27")}
                    </button>
                  </td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
