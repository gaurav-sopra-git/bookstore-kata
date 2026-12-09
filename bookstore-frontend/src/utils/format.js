
const euro = new Intl.NumberFormat("en-IE", { style: "currency", currency: "EUR" });
const dateTime = new Intl.DateTimeFormat("en-GB", { dateStyle: "medium", timeStyle: "short" });

export const money = (value) => euro.format(Number(value ?? 0));

export const formatDate = (isoString) => (isoString ? dateTime.format(new Date(isoString)) : "");


export function getEurPrice(book) {
  return book?.prices?.find((price) => price.currency === "EUR")?.price ?? null;
}
