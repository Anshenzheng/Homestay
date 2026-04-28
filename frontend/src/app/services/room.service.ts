import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { Room, RoomRequest, ApiResponse, PageResult } from '../models';

const API_URL = 'http://localhost:8080/api/rooms';

@Injectable({
  providedIn: 'root'
})
export class RoomService {

  constructor(private http: HttpClient) { }

  getPublicRooms(city?: string, page: number = 0, size: number = 10): Observable<ApiResponse<PageResult<Room>>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    if (city) {
      params = params.set('city', city);
    }
    
    return this.http.get<ApiResponse<PageResult<Room>>>(API_URL, { params });
  }

  getRoomById(id: number): Observable<ApiResponse<Room>> {
    return this.http.get<ApiResponse<Room>>(`${API_URL}/${id}`);
  }

  getMyRooms(page: number = 0, size: number = 10): Observable<ApiResponse<PageResult<Room>>> {
    let params = new HttpParams()
      .set('page', page.toString())
      .set('size', size.toString());
    
    return this.http.get<ApiResponse<PageResult<Room>>>(`${API_URL}/my`, { params });
  }

  createRoom(request: RoomRequest): Observable<ApiResponse<Room>> {
    return this.http.post<ApiResponse<Room>>(API_URL, request);
  }

  updateRoom(id: number, request: RoomRequest): Observable<ApiResponse<Room>> {
    return this.http.put<ApiResponse<Room>>(`${API_URL}/${id}`, request);
  }

  toggleRoomStatus(id: number): Observable<ApiResponse<void>> {
    return this.http.put<ApiResponse<void>>(`${API_URL}/${id}/toggle-status`, {});
  }
}
