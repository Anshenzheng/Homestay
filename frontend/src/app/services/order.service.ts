import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Order, BookingRequest, ApiResponse, PageResult } from '../models';

const API_URL = 'http://localhost:8080/api/orders';

@Injectable({
  providedIn: 'root'
})
export class OrderService {

  constructor(private http: HttpClient) { }

  getUserOrders(status?: string, page: number = 0, size: number = 10): Observable<ApiResponse<PageResult<Order>>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    if (status) {
      params = params.set('status', status);
    }
    
    return this.http.get<ApiResponse<PageResult<Order>>>(`${API_URL}/my`, { params });
  }

  getHostOrders(status?: string, page: number = 0, size: number = 10): Observable<ApiResponse<PageResult<Order>>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    if (status) {
      params = params.set('status', status);
    }
    
    return this.http.get<ApiResponse<PageResult<Order>>>(`${API_URL}/host`, { params });
  }

  getOrderById(id: number): Observable<ApiResponse<Order>> {
    return this.http.get<ApiResponse<Order>>(`${API_URL}/${id}`);
  }

  createOrder(request: BookingRequest): Observable<ApiResponse<Order>> {
    return this.http.post<ApiResponse<Order>>(API_URL, request);
  }

  confirmOrder(id: number): Observable<ApiResponse<Order>> {
    return this.http.put<ApiResponse<Order>>(`${API_URL}/${id}/confirm`, {});
  }

  checkInOrder(id: number): Observable<ApiResponse<Order>> {
    return this.http.put<ApiResponse<Order>>(`${API_URL}/${id}/check-in`, {});
  }

  completeOrder(id: number): Observable<ApiResponse<Order>> {
    return this.http.put<ApiResponse<Order>>(`${API_URL}/${id}/complete`, {});
  }

  cancelOrder(id: number, reason?: string): Observable<ApiResponse<Order>> {
    const body = reason ? { reason } : {};
    return this.http.put<ApiResponse<Order>>(`${API_URL}/${id}/cancel`, body);
  }
}
