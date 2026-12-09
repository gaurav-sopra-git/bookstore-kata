export const PAYMENT_PROVIDERS = [
  { value: "STRIPE", label: "Stripe" },
  { value: "PAYPAL", label: "PayPal" },
];


export const ORDER_STATUS_LABELS = {
  PENDING_PAYMENT: "Pending payment",
  PLACED: "Placed",
  PAYMENT_FAILED: "Payment failed",
  CANCELLED: "Cancelled",
};
