export interface Product {
  id: string;
  name: string;
  price: number;
  quantity: number;
}

export interface Order {
  id: number;
  date: string;
  state: 'PENDING' | 'CONFIRMED';
  total: number;
  items: { product: { id: string; name: string }; price: number; quantity: number }[];
}

export const STATE_LABELS: Record<Order['state'], string> = {
  PENDING: 'En attente',
  CONFIRMED: 'Confirmée',
};
