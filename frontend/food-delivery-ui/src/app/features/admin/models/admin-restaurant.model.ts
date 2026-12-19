/**
 * Represents the restaurant and owner details submitted
 * when an admin creates a restaurant.
 */
export interface AdminRestaurantCreateRequest {
  name: string;
  description: string;
  address: string;
  imageUrl: string;
  imageAlt: string;
  cuisine: string;
  rating: number | null;
  deliveryTime: string;
  distance: string;
  priceForOne: number | null;
  badge: string;
  discount: string;

  ownerFirstName: string;
  ownerLastName: string;
  ownerEmail: string;
}

/**
 * Represents the restaurant details returned by the backend.
 */
export interface RestaurantResponse {
  id: number;
  name: string;
  description: string;
  address: string;
  imageUrl: string;
  imageAlt: string;
  cuisine: string;
  rating: number | null;
  deliveryTime: string;
  distance: string;
  priceForOne: number | null;
  badge: string;
  discount: string;
  isActive: boolean;
}

/**
 * Represents the response returned after successfully
 * creating a restaurant and its owner account.
 */
export interface AdminRestaurantCreateResponse {
  restaurant: RestaurantResponse;
  ownerEmail: string;
  temporaryPassword: string;
  message: string;
}