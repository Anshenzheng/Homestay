import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { CalendarDay, ApiResponse } from '../models';

const API_URL = 'http://localhost:8080/api/calendar';

@Injectable({
  providedIn: 'root'
})
export class CalendarService {

  constructor(private http: HttpClient) { }

  getCalendar(roomId: number, startDate?: string, endDate?: string): Observable<ApiResponse<CalendarDay[]>> {
    let params = new HttpParams();
    if (startDate) {
      params = params.set('startDate', startDate);
    }
    if (endDate) {
      params = params.set('endDate', endDate);
    }
    
    return this.http.get<ApiResponse<CalendarDay[]>>(`${API_URL}/${roomId}`, { params });
  }

  calculatePrice(roomId: number, checkInDate: string, checkOutDate: string): Observable<ApiResponse<number>> {
    let params = new HttpParams()
      .set('checkInDate', checkInDate)
      .set('checkOutDate', checkOutDate);
    
    return this.http.get<ApiResponse<number>>(`${API_URL}/${roomId}/calculate-price`, { params });
  }

  updateCalendarDay(roomId: number, date: string, available?: boolean, price?: number): Observable<ApiResponse<CalendarDay>> {
    let params = new HttpParams().set('date', date);
    if (available !== undefined) {
      params = params.set('available', available.toString());
    }
    if (price !== undefined) {
      params = params.set('price', price.toString());
    }
    
    return this.http.put<ApiResponse<CalendarDay>>(`${API_URL}/${roomId}/day`, {}, { params });
  }

  batchUpdateCalendar(roomId: number, startDate: string, endDate: string, available?: boolean, price?: number): Observable<ApiResponse<void>> {
    let params = new HttpParams()
      .set('startDate', startDate)
      .set('endDate', endDate);
    
    if (available !== undefined) {
      params = params.set('available', available.toString());
    }
    if (price !== undefined) {
      params = params.set('price', price.toString());
    }
    
    return this.http.put<ApiResponse<void>>(`${API_URL}/${roomId}/batch`, {}, { params });
  }
}
