import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';
import { FormBuilder, FormGroup } from '@angular/forms';
import { RoomService } from '../../services/room.service';
import { Room, PageResult } from '../../models';
import { debounceTime, distinctUntilChanged } from 'rxjs/operators';

@Component({
  selector: 'app-room-list',
  templateUrl: './room-list.component.html',
  styleUrls: ['./room-list.component.css']
})
export class RoomListComponent implements OnInit {
  rooms: Room[] = [];
  loading = false;
  page = 0;
  size = 9;
  totalElements = 0;
  totalPages = 0;
  searchForm: FormGroup;

  constructor(
    private roomService: RoomService,
    private router: Router,
    private formBuilder: FormBuilder
  ) {
    this.searchForm = this.formBuilder.group({
      city: ['']
    });
  }

  ngOnInit(): void {
    this.loadRooms();
    
    this.searchForm.get('city')?.valueChanges.pipe(
      debounceTime(300),
      distinctUntilChanged()
    ).subscribe(() => {
      this.page = 0;
      this.loadRooms();
    });
  }

  loadRooms(): void {
    this.loading = true;
    const city = this.searchForm.get('city')?.value;
    
    this.roomService.getPublicRooms(city || undefined, this.page, this.size).subscribe({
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

  viewRoom(roomId: number): void {
    this.router.navigate(['/rooms', roomId]);
  }

  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.page = page;
      this.loadRooms();
    }
  }

  nextPage(): void {
    if (this.page < this.totalPages - 1) {
      this.page++;
      this.loadRooms();
    }
  }

  prevPage(): void {
    if (this.page > 0) {
      this.page--;
      this.loadRooms();
    }
  }
}
