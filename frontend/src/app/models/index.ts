export interface User {
  id: number;
  username: string;
  realName: string;
  phone: string;
  email: string;
  role: 'USER' | 'HOST';
  avatar: string;
}

export interface LoginRequest {
  username: string;
  password: string;
}

export interface RegisterRequest {
  username: string;
  password: string;
  realName: string;
  phone: string;
  email?: string;
  role: string;
}

export interface JwtResponse {
  token: string;
  id: number;
  username: string;
  realName: string;
  phone: string;
  role: string;
}

export interface ApiResponse<T> {
  success: boolean;
  message: string;
  data: T;
}

export interface PageResult<T> {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
  first: boolean;
  last: boolean;
}

export interface Room {
  id: number;
  hostId: number;
  hostName: string;
  name: string;
  description: string;
  price: number;
  originalPrice: number;
  maxGuests: number;
  bedCount: number;
  bathroomCount: number;
  area: number;
  floor: string;
  address: string;
  city: string;
  amenities: string[];
  images: string[];
  mainImage: string;
  status: 'ACTIVE' | 'INACTIVE' | 'SOLD_OUT';
  checkInTime: string;
  checkOutTime: string;
  cancellationPolicy: string;
}

export interface RoomRequest {
  id?: number;
  name: string;
  description: string;
  price: number;
  originalPrice?: number;
  maxGuests: number;
  bedCount?: number;
  bathroomCount?: number;
  area?: number;
  floor?: string;
  address: string;
  city: string;
  amenities?: string[];
  images?: string[];
  mainImage?: string;
  checkInTime?: string;
  checkOutTime?: string;
  cancellationPolicy?: string;
}

export interface Order {
  id: number;
  orderNo: string;
  userId: number;
  userName: string;
  hostId: number;
  roomId: number;
  roomName: string;
  roomImage: string;
  checkInDate: string;
  checkOutDate: string;
  guestCount: number;
  nights: number;
  totalPrice: number;
  dailyPrice: number;
  guestName: string;
  guestPhone: string;
  specialRequests: string;
  status: 'PENDING' | 'CONFIRMED' | 'CHECKED_IN' | 'COMPLETED' | 'CANCELLED';
  cancelReason: string;
  cancelledBy: 'USER' | 'HOST';
  cancelledAt: string;
  confirmedAt: string;
  checkedInAt: string;
  completedAt: string;
  createdAt: string;
}

export interface BookingRequest {
  roomId: number;
  checkInDate: string;
  checkOutDate: string;
  guestCount: number;
  guestName: string;
  guestPhone: string;
  specialRequests?: string;
}

export interface CalendarDay {
  date: string;
  price: number;
  available: boolean;
  booked: boolean;
}
