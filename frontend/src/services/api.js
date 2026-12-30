const BASE_URL = "http://localhost:8080";

async function request(method, path, body) {
  const response = await fetch(`${BASE_URL}${path}`, {
    method,
    headers: body ? { "Content-Type": "application/json" } : undefined,
    body: body ? JSON.stringify(body) : undefined,
  });

  // Read as text: the stub endpoints answer with an empty body.
  return { method, path, status: response.status, body: await response.text() };
}

export function getProducts() {
  return request("GET", "/api/products");
}

export function createProduct(product) {
  return request("POST", "/api/products", product);
}

export function updateInventory(productId, onHand) {
  return request("PUT", `/api/products/${productId}/inventory`, { onHand });
}

export function createOrder(customerId, channel) {
  return request("POST", "/api/orders", { customerId, channel });
}

export function updateOrderItems(orderId, items) {
  return request("PUT", `/api/orders/${orderId}/items`, { items });
}

export function confirmOrder(orderId) {
  return request("POST", `/api/orders/${orderId}/confirm`);
}

export function payOrder(orderId) {
  return request("POST", `/api/orders/${orderId}/pay`);
}

export function dispatchOrder(orderId) {
  return request("POST", `/api/orders/${orderId}/dispatch`);
}

export function deliverOrder(orderId) {
  return request("POST", `/api/orders/${orderId}/deliver`);
}

export function cancelOrder(orderId) {
  return request("POST", `/api/orders/${orderId}/cancel`);
}

export function getOrder(orderId) {
  return request("GET", `/api/orders/${orderId}`);
}

export function getOrdersByCustomer(customerId) {
  return request("GET", `/api/orders?customerId=${encodeURIComponent(customerId)}`);
}

export function getCustomer(customerId) {
  return request("GET", `/api/customers/${encodeURIComponent(customerId)}`);
}

export function createCustomer(customer) {
  return request("POST", "/api/customers", customer);
}

export function getCustomerPoints(customerId) {
  return request("GET", `/api/customers/${encodeURIComponent(customerId)}/points`);
}

const ERROR_MESSAGES = {
  INVALID_TRANSITION: "La acción no está permitida en el estado actual del pedido",
  ORDER_NOT_FOUND: "Pedido no encontrado",
  CUSTOMER_NOT_FOUND: "Cliente no encontrado",
  INVALID_INPUT: "Datos inválidos",
};

// Turns the result of a request into its data, or throws with a message to show.
export async function readData(pending) {
  const { status, body } = await pending;
  const data = body ? JSON.parse(body) : null;
  if (status >= 400 || !data) {
    throw new Error(ERROR_MESSAGES[data?.code] ?? `Respuesta inesperada (estado ${status})`);
  }
  return data;
}
