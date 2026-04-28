import { Component, OnInit } from '@angular/core';
import { ActivatedRoute, Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { RoomService } from '../../services/room.service';
import { CalendarService } from '../../services/calendar.service';
import { OrderService } from '../../services/order.service';
import { AuthService } from '../../services/auth.service';
import { Room, CalendarDay } from '../../models';

@Component({
  selector: 'app-room-detail',
  templateUrl: './room-detail.component.html',
  styleUrls: ['./room-detail.component.css']
})
export class RoomDetailComponent implements OnInit {
  roomId!: number;
  room: Room | null = null;
  loading = true;
  error = '';
  calendar: CalendarDay[] = [];
  selectedStart: string | null = null;
  selectedEnd: string | null = null;
  totalPrice = 0;
  nights = 0;
  bookingForm: FormGroup;
  bookingLoading = false;
  bookingSuccess = false;

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private roomService: RoomService,
    private calendarService: CalendarService,
    private orderService: OrderService,
    private authService: AuthService,
    private formBuilder: FormBuilder
  ) {
    this.bookingForm = this.formBuilder.group({
      guestCount: [1, [Validators.required, Validators.min(1)]],
      guestName: ['', Validators.required],
      guestPhone: ['', [Validators.required, Validators.pattern('^1[3-9]\\d{9}$')]],
      specialRequests: ['']
    });
  }

  ngOnInit(): void {
    this.roomId = Number(this.route.snapshot.paramMap.get('id'));
    if (this.roomId) {
      this.loadRoom();
      this.loadCalendar();
    }
  }

  loadRoom(): void {
    this.loading = true;
    this.roomService.getRoomById(this.roomId).subscribe({
      next: (response) => {
        if (response.success) {
          this.room = response.data;
          this.f['guestCount'].setValidators([
            Validators.required,
            Validators.min(1),
            Validators.max(this.room.maxGuests)
          ]);
        } else {
          this.error = response.message;
        }
        this.loading = false;
      },
      error: () => {
        this.error = '加载失败，请稍后重试';
        this.loading = false;
      }
    });
  }

  loadCalendar(): void {
    const today = new Date().toISOString().split('T')[0];
    this.calendarService.getCalendar(this.roomId, today, undefined).subscribe({
      next: (response) => {
        if (response.success) {
          this.calendar = response.data;
        }
      }
    });
  }

  get f() { return this.bookingForm.controls; }

  isLoggedIn(): boolean {
    return this.authService.isAuthenticated();
  }

  selectDate(date: string): void {
    const day = this.calendar.find(d => d.date === date);
    if (!day || !day.available || day.booked) {
      return;
    }

    if (!this.selectedStart || (this.selectedStart && this.selectedEnd)) {
      this.selectedStart = date;
      this.selectedEnd = null;
      this.totalPrice = 0;
      this.nights = 0;
    } else {
      if (date < this.selectedStart) {
        this.selectedStart = date;
      } else {
        this.selectedEnd = date;
        this.calculateTotal();
      }
    }
  }

  calculateTotal(): void {
    if (!this.selectedStart || !this.selectedEnd || !this.room) {
      return;
    }

    const start = new Date(this.selectedStart);
    const end = new Date(this.selectedEnd);
    this.nights = Math.ceil((end.getTime() - start.getTime()) / (1000 * 60 * 60 * 24));

    this.calendarService.calculatePrice(
      this.roomId,
      this.selectedStart,
      this.selectedEnd
    ).subscribe({
      next: (response) => {
        if (response.success) {
          this.totalPrice = response.data;
        }
      }
    });
  }

  isDateSelectable(date: string): boolean {
    const day = this.calendar.find(d => d.date === date);
    return day?.available && !day?.booked || false;
  }

  isDateSelected(date: string): boolean {
    return date === this.selectedStart || date === this.selectedEnd;
  }

  isDateInRange(date: string): boolean {
    if (!this.selectedStart || !this.selectedEnd) {
      return false;
    }
    return date > this.selectedStart && date < this.selectedEnd;
  }

  goToLogin(): void {
    this.router.navigate(['/login'], { queryParams: { returnUrl: this.router.url } });
  }

  onSubmit(): void {
    if (this.bookingForm.invalid || !this.selectedStart || !this.selectedEnd) {
      return;
    }

    this.bookingLoading = true;
    this.orderService.createOrder({
      roomId: this.roomId,
      checkInDate: this.selectedStart,
      checkOutDate: this.selectedEnd,
      guestCount: this.f['guestCount'].value,
      guestName: this.f['guestName'].value,
      guestPhone: this.f['guestPhone'].value,
      specialRequests: this.f['specialRequests'].value
    }).subscribe({
      next: (response) => {
        if (response.success) {
          this.bookingSuccess = true;
          setTimeout(() => {
            this.router.navigate(['/orders']);
          }, 2000);
        } else {
          this.error = response.message;
        }
        this.bookingLoading = false;
      },
      error: (err) => {
        this.error = err.error?.message || '预订失败，请稍后重试';
        this.bookingLoading = false;
      }
    });
  }
}
