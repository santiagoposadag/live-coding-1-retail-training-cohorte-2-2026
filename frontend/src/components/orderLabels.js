export const CHANNEL_LABELS = { WEB: "Web", STORE: "Tienda" };

export const STATUS_LABELS = {
  DRAFT: "Borrador",
  PENDING_PAYMENT: "Pendiente de pago",
  PAID: "Pagado",
  DISPATCHED: "Despachado",
  DELIVERED: "Entregado",
  CANCELLED: "Cancelado",
};

// The customer channel only offers these; the back office offers every allowed action.
export const CUSTOMER_ACTIONS = ["confirm", "pay", "cancel"];
