import { useCallback, useEffect, useState } from "react";
import { api, ReviewItem } from "../../api/client";
import { t } from "../../i18n";

const statusLabels: Record<string, string> = {
  PENDING: t("pages.admin.AdminReviews.1"),
  APPROVED: t("pages.admin.AdminReviews.2"),
  REJECTED: t("pages.admin.AdminReviews.3"),
};

export default function AdminReviews() {
  const [reviews, setReviews] = useState<ReviewItem[]>([]);
  const [status, setStatus] = useState("PENDING");
  const [error, setError] = useState<string | null>(null);
  const [busyId, setBusyId] = useState<string | null>(null);

  const load = useCallback(() => {
    api
      .adminReviews({ status: status || undefined })
      .then((res) => setReviews(res.data))
      .catch((err) => setError((err as Error).message));
  }, [status]);

  useEffect(() => {
    load();
  }, [load]);

  async function moderate(reviewId: string, next: string) {
    setBusyId(reviewId);
    setError(null);
    try {
      await api.adminChangeReviewStatus(reviewId, next);
      load();
    } catch (err) {
      setError((err as Error).message);
    } finally {
      setBusyId(null);
    }
  }

  return (
    <div className="space-y-4">
      <select className="input md:w-56" value={status} onChange={(e) => setStatus(e.target.value)}>
        <option value="">{t("pages.admin.AdminReviews.4")}</option>
        {Object.entries(statusLabels).map(([value, label]) => (
          <option key={value} value={value}>
            {label}
          </option>
        ))}
      </select>
      {error && <p className="text-red-600">{error}</p>}
      <div className="space-y-3">
        {reviews.map((review) => (
          <div key={review.id} className="card p-4 space-y-2">
            <div className="flex items-center justify-between text-sm">
              <span className="font-medium">{t("pages.admin.AdminReviews.5")} {review.rating} {t("pages.admin.AdminReviews.6")}</span>
              <span className="text-slate-500">{statusLabels[review.moderationStatus] ?? review.moderationStatus}</span>
            </div>
            <p className="text-sm text-slate-700">{review.comment || t("pages.admin.AdminReviews.7")}</p>
            <p className="text-xs text-slate-400">{t("pages.admin.AdminReviews.8")} {review.productRefId.slice(0, 8)}</p>
            <div className="flex gap-2">
              {review.moderationStatus !== "APPROVED" && (
                <button
                  className="btn py-1 px-3 text-xs"
                  disabled={busyId === review.id}
                  onClick={() => moderate(review.id, "APPROVED")}
                >
                  {t("pages.admin.AdminReviews.9")}
                </button>
              )}
              {review.moderationStatus !== "REJECTED" && (
                <button
                  className="btn-outline py-1 px-3 text-xs"
                  disabled={busyId === review.id}
                  onClick={() => moderate(review.id, "REJECTED")}
                >
                  {t("pages.admin.AdminReviews.10")}
                </button>
              )}
            </div>
          </div>
        ))}
        {reviews.length === 0 && (
          <div className="card p-8 text-center text-slate-500">{t("pages.admin.AdminReviews.11")}</div>
        )}
      </div>
    </div>
  );
}
