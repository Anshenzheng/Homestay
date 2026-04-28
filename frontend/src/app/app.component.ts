import { NgModule } from '@angular/core';
import { BrowserModule } from '@angular/platform-browser';
import { BrowserAnimationsModule } from '@angular/platform-browser/animations';
import { HttpClientModule, HTTP_INTERCEPTORS } from '@angular/common/http';
import { ReactiveFormsModule, FormsModule } from '@angular/forms';
import { RouterModule } from '@angular/router';

import { AppComponent } from './app.component';
import { NavbarComponent } from './components/navbar/navbar.component';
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

import { AuthInterceptor } from './interceptors/auth.interceptor';
import { AuthGuard } from './guards/auth.guard';
import { HostGuard } from './guards/host.guard';

import { AppRoutingModule } from './app-routing.module';

@NgModule({
  declarations: [
    AppComponent,
    NavbarComponent,
    HomeComponent,
    LoginComponent,
    RegisterComponent,
    RoomListComponent,
    RoomDetailComponent,
    BookingComponent,
    OrdersComponent,
    HostDashboardComponent,
    RoomManageComponent,
    OrderManageComponent,
    CalendarManageComponent
  ],
  imports: [
    BrowserModule,
    BrowserAnimationsModule,
    HttpClientModule,
    ReactiveFormsModule,
    FormsModule,
    AppRoutingModule
  ],
  providers: [
    {
      provide: HTTP_INTERCEPTORS,
      useClass: AuthInterceptor,
      multi: true
    },
    AuthGuard,
    HostGuard
  ],
  bootstrap: [AppComponent]
})
export class AppModule { }
