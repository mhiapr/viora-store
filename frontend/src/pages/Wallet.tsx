import { useEffect, useState } from "react";
import { api, WalletAccount, WalletEntry } from "../api/client";
import { t } from "../i18n";

const REFERENCE_LABELS: Record<string, string> = {
  TOPUP: t("pages.Wallet.1"),
  REFUND: t("pages.Wallet.2"),
  PURCHASE_PAYMENT: t("pages.Wallet.3"),
};

export default function Wallet() {
  const [account, setAccount] = useState<WalletAccount | null>(null);
  const [entries, setEntries] = useState<WalletEntry[]>([]);
  const [amount, setAmount] = useState("");
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  const load = async () => {
    try {
      const [acc, statement] = await Promise.all([api.wallet(), api.walletStatement()]);
      setAccount(acc.data);
      setEntries(statement.data);
    } catch (err) {
      setError((err as Error).message);
    }
  };

  useEffect(() => {
    load();
  }, []);

  const credit = async () => {
    const value = Number(amount);
    if (!value || value <= 0) {
      setError(t("pages.Wallet.4"));
      return;
    }
    try {
      await api.walletCredit(value, "TOPUP");
      setAmount("");
      setMessage(t("pages.Wallet.5"));
      setError(null);
      await load();
    } catch (err) {
      setError((err as Error).message);
    }
  };

  return (
    <div className="mx-auto max-w-3xl space-y-5 px-4 py-8">
      <h1 className="text-2xl font-bold">{t("pages.Wallet.6")}</h1>
      <div className="card p-6 flex items-center justify-between">
        <div>
          <p className="text-sm text-slate-500">{t("pages.Wallet.7")}</p>
          <p className="text-3xl font-bold text-brand-700">
            {account ? account.balanceAmount.toLocaleString("fa-IR") : t("pages.Wallet.8")}{" "}
            <span className="text-base font-normal">{account?.balanceCurrency ?? "IRR"}</span>
          </p>
        </div>
        <div className="flex gap-2">
          <input
            className="input w-40"
            placeholder={t("pages.Wallet.9")}
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
          />
          <button className="btn" onClick={credit}>
            {t("pages.Wallet.10")}
          </button>
        </div>
      </div>
      {error && <p className="text-red-600 text-sm">{error}</p>}
      {message && <p className="text-green-600 text-sm">{message}</p>}
      <div className="card overflow-hidden">
        <table className="w-full text-sm">
          <thead className="bg-slate-50 text-slate-500">
            <tr>
              <th className="text-right p-3">{t("pages.Wallet.11")}</th>
              <th className="text-right p-3">{t("pages.Wallet.12")}</th>
              <th className="text-right p-3">{t("pages.Wallet.13")}</th>
              <th className="text-right p-3">{t("pages.Wallet.14")}</th>
              <th className="text-right p-3">{t("pages.Wallet.15")}</th>
            </tr>
          </thead>
          <tbody>
            {entries.length === 0 ? (
              <tr>
                <td colSpan={5} className="p-6 text-center text-slate-500">
                  {t("pages.Wallet.16")}
                </td>
              </tr>
            ) : (
              entries.map((entry) => (
                <tr key={entry.id} className="border-t border-slate-100">
                  <td className="p-3">{entry.entryType === "CREDIT" ? t("pages.Wallet.17") : t("pages.Wallet.18")}</td>
                  <td className="p-3">{entry.amount.toLocaleString("fa-IR")}</td>
                  <td className="p-3">{entry.balanceAfter.toLocaleString("fa-IR")}</td>
                  <td className="p-3">{REFERENCE_LABELS[entry.referenceType] ?? entry.referenceType}</td>
                  <td className="p-3">{new Date(entry.createdAt).toLocaleDateString("fa-IR")}</td>
                </tr>
              ))
            )}
          </tbody>
        </table>
      </div>
    </div>
  );
}
