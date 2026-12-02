export const API_BASE = import.meta.env.VITE_API_BASE_URL ?? "http://localhost:8080/api/v1";

const rwf = new Intl.NumberFormat("en-RW", {
	style: "currency",
	currency: "RWF",
	currencyDisplay: "code",
	maximumFractionDigits: 0
});

const dateTime = new Intl.DateTimeFormat("en-RW", {
	dateStyle: "medium",
	timeStyle: "short"
});

export function formatRwf(value: number) {
	return rwf.format(value);
}

export function formatDate(value: string) {
	return dateTime.format(new Date(value));
}
