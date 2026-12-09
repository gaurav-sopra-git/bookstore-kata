const euro = new Intl.NumberFormat("en-IE", { style: "currency", currency: "EUR" });

export const money = (value) => euro.format(value);
export const eurPrice = (book) => book.prices.find((price) => price.currency === "EUR")?.price;
