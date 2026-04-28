import { Component, OnInit } from '@angular/core';
import { OrderService } from '../../services/order.service';
import { Order, PageResult } from '../../models';

@Component({
  selector: 'app-order-manage',
  templateUrl: './order-manage.component.html',
  styleUrls: ['./order-manage.component.css']
})
export class OrderManageComponent implements OnInit {
  orders: Order[] = [];
  loading = true;
  page = 0;
  size = 10;
  totalElements = 0;
  totalPages = 0;
  selectedStatus = '';
  statusOptions = [
    { value: '', label: '全部订单' },
    { value: 'PENDING', label: '待确认' },
    { value: 'CONFIRMED', label: '已确认' },
    { value: 'CHECKED_IN', label: '已入住' },
    { value: 'COMPLETED', label: '已完成' },
    { value: 'CANCELLED', label: '已取消' }
  ];

  constructor(private orderService: OrderService) {}

  ngOnInit(): void {
    this.loadOrders();
  }

  loadOrders(): void {
    this.loading = true;
    this.orderService.getHostOrders(
      this.selectedStatus || undefined,
      this.page,
      this.size
    ).subscribe({
      next: (response) => {
        if (response.success) {
          this.orders = response.data.content;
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

  onStatusChange(): void {
    this.page = 0;
    this.loadOrders();
  }

  getStatusText(status: string): string {
    const map: Record<string, string> = {
      'PENDING': '待确认',
      'CONFIRMED': '已确认',
      'CHECKED_IN': '已入住',
      'COMPLETED': '已完成',
      'CANCELLED': '已取消'
    };
    return map[status] || status;
  }

  getStatusClass(status: string): string {
    const map: Record<string, string> = {
      'PENDING': 'status-pending',
      'CONFIRMED': 'status-confirmed',
      'CHECKED_IN': 'status-checked-in',
      'COMPLETED': 'status-completed',
      'CANCELLED': 'status-cancelled'
    };
    return map[status] || '';
  }

  canConfirm(order: Order): boolean {
    return order.status === 'PENDING';
  }

  canCheckIn(order: Order): boolean {
    return order.status === 'CONFIRMED';
  }

  canComplete(order: Order): boolean {
    return order.status === 'CHECKED_IN';
  }

  confirmOrder(order: Order): void {
    if (confirm('确定要确认此订单吗？')) {
      this.orderService.confirmOrder(order.id).subscribe({
        next: (response) => {
          if (response.success) {
            this.loadOrders();
          }
        }
      });
    }
  }

  checkInOrder(order: Order): void {
    if (confirm('确定要标记入住吗？')) {
      this.orderService.checkInOrder(order.id).subscribe({
        next: (response) => {
          if (response.success) {
            this.loadOrders();
          }
        }
      });
    }
  }

  completeOrder(order: Order): void {
    if (confirm('确定要标记完成吗？')) {
      this.orderService.completeOrder(order.id).subscribe({
        next: (response) => {
          if (response.success) {
            this.loadOrders();
          }
        }
      });
    }
  }

  cancelOrder(order: Order): void {
    if (confirm('确定要取消此订单吗？')) {
      this.orderService.cancelOrder(order.id, '房东取消').subscribe({
        next: (response) => {
          if (response.success) {
            this.loadOrders();
          }
        }
      });
    }
  }

  goToPage(page: number): void {
    if (page >= 0 && page < this.totalPages) {
      this.page = page;
      this.loadOrders();
    }
  }
}
