import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { RoomService } from '../../services/room.service';
import { Room, PageResult } from '../../models';

@Component({
  selector: 'app-room-manage',
  templateUrl: './room-manage.component.html',
  styleUrls: ['./room-manage.component.css']
})
export class RoomManageComponent implements OnInit {
  rooms: Room[] = [];
  loading = true;
  page = 0;
  size = 10;
  totalElements = 0;
  totalPages = 0;
  showForm = false;
  isEdit = false;
  roomForm: FormGroup;
  selectedRoomId: number | null = null;

  constructor(
    private roomService: RoomService,
    private router: Router,
    private formBuilder: FormBuilder
  ) {
    this.roomForm = this.formBuilder.group({
      name: ['', Validators.required],
      description: [''],
      price: [0, [Validators.required, Validators.min(0)]],
      originalPrice: [0],
      maxGuests: [2, [Validators.required, Validators.min(1)]],
      bedCount: [1],
      bathroomCount: [1],
      area: [0],
      floor: [''],
      address: ['', Validators.required],
      city: ['', Validators.required],
      mainImage: [''],
      checkInTime: ['14:00'],
      checkOutTime: ['12:00'],
      cancellationPolicy: ['']
    });
  }

  ngOnInit(): void {
    this.loadRooms();
  }

  loadRooms(): void {
    this.loading = true;
    this.roomService.getMyRooms(this.page, this.size).subscribe({
      next: (response) => {
        if (response.success) {
          this.rooms = response.data.content;
          this.totalElements = response.data.totalElements;
          this.totalPages = response.data.totalPages;
        }
        this.loading = false;
      },
      error: () => {
        this.loading = false;
      }
    });
  }

  get f() { return this.roomForm.controls; }

  addRoom(): void {
    this.showForm = true;
    this.isEdit = false;
    this.selectedRoomId = null;
    this.roomForm.reset({
      name: '',
      description: '',
      price: 0,
      originalPrice: 0,
      maxGuests: 2,
      bedCount: 1,
      bathroomCount: 1,
      area: 0,
      floor: '',
      address: '',
      city: '',
      mainImage: '',
      checkInTime: '14:00',
      checkOutTime: '12:00',
      cancellationPolicy: ''
    });
  }

  editRoom(room: Room): void {
    this.showForm = true;
    this.isEdit = true;
    this.selectedRoomId = room.id;
    this.roomForm.patchValue({
      name: room.name,
      description: room.description,
      price: room.price,
      originalPrice: room.originalPrice,
      maxGuests: room.maxGuests,
      bedCount: room.bedCount,
      bathroomCount: room.bathroomCount,
      area: room.area,
      floor: room.floor,
      address: room.address,
      city: room.city,
      mainImage: room.mainImage,
      checkInTime: room.checkInTime || '14:00',
      checkOutTime: room.checkOutTime || '12:00',
      cancellationPolicy: room.cancellationPolicy
    });
  }

  cancelForm(): void {
    this.showForm = false;
    this.isEdit = false;
    this.selectedRoomId = null;
  }

  onSubmit(): void {
    if (this.roomForm.invalid) {
      return;
    }

    const request = {
      ...this.roomForm.value,
      id: this.selectedRoomId || undefined
    };

    if (this.isEdit && this.selectedRoomId) {
      this.roomService.updateRoom(this.selectedRoomId, request).subscribe({
        next: (response) => {
          if (response.success) {
            this.showForm = false;
            this.loadRooms();
          }
        }
      });
    } else {
      this.roomService.createRoom(request).subscribe({
        next: (response) => {
          if (response.success) {
            this.showForm = false;
            this.loadRooms();
          }
        }
      });
    }
  }

  toggleStatus(room: Room): void {
    const action = room.status === 'ACTIVE' ? '下架' : '上架';
    if (confirm(`确定要${action}此房型吗？`)) {
      this.roomService.toggleRoomStatus(room.id).subscribe({
        next: (response) => {
          if (response.success) {
            this.loadRooms();
          }
        }
      });
    }
  }

  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.page = page;
      this.loadRooms();
    }
  }

  getStatusText(status: string): string {
    const map: Record<string, string> = {
      'ACTIVE': '上架中',
      'INACTIVE': '已下架',
      'SOLD_OUT': '已满房'
    };
    return map[status] || status;
  }

  getStatusClass(status: string): string {
    const map: Record<string, string> = {
      'ACTIVE': 'status-active',
      'INACTIVE': 'status-inactive',
      'SOLD_OUT': 'status-sold-out'
    };
    return map[status] || '';
  }
}
