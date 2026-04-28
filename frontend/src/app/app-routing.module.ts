import { NgModule } from '@angular/core';
import { RouterModule, Routes } from '@angular/router';
import { AuthGuard } from './guards/auth.guard';
import { HostGuard } from './guards/host.guard';

import { HomeComponent } from './components/home/home.component';
import { LoginComponent } from './components/login/login.component';
import { RegisterComponent } from './components/register/register.component';
import { RoomListComponent } from './components/room-list/room-list.component';
import { RoomDetailComponent } from './components/room-detail/room-detail.component';
import { BookingComponent } from './components/booking/booking.component';
import { OrdersComponent } from './components/orders/orders.component';
import { HostDashboardComponent } from './components/host-dashboard/host-dashboard.component';
import { RoomManageComponent } from './components/room-manage/room-manage.component';
import { OrderManageComponent } from './components/order-manage/order-manage.component';
import { CalendarManageComponent } from './components/calendar-manage/calendar-manage.component';

const routes: Routes = [
  { path: '', component: HomeComponent },
  { path: 'login', component: LoginComponent },
  { path: 'register', component: RegisterComponent },
  { path: 'rooms', component: RoomListComponent },
  { path: 'rooms/:id', component: RoomDetailComponent },
  { path: 'booking', component: BookingComponent, canActivate: [AuthGuard] },
  { path: 'orders', component: OrdersComponent, canActivate: [AuthGuard] },
  { 
    path: 'host/dashboard', 
    component: HostDashboardComponent, 
    canActivate: [AuthGuard, HostGuard] 
  },
  { 
    path: 'host/rooms', 
    component: RoomManageComponent, 
    canActivate: [AuthGuard, HostGuard] 
  },
  { 
    path: 'host/orders', 
    component: OrderManageComponent, 
    canActivate: [AuthGuard, HostGuard] 
  },
  { 
    path: 'host/calendar', 
    component: CalendarManageComponent, 
    canActivate: [AuthGuard, HostGuard] 
  },
  { path: '**', redirectTo: '' }
];

@NgModule({
  imports: [RouterModule.forRoot(routes)],
  exports: [RouterModule]
})
export class AppRoutingModule { }
