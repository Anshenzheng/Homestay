import { Component, OnInit } from '@angular/core';

@Component({
  selector: 'app-booking',
  template: `
    <div class="booking-container">
      <div class="container">
        <h2>预订功能</h2>
        <p>预订功能已集成到房型详情页面，请在房型详情页选择日期进行预订。</p>
        <button class="btn-primary" routerLink="/rooms">
          浏览房型
        </button>
      </div>
    </div>
  `,
  styles: [`
    .booking-container {
      min-height: calc(100vh - 60px);
      display: flex;
      align-items: center;
      justify-content: center;
      background: #FAFAFA;
    }

    .container {
      text-align: center;
      padding: 40px;
    }

    h2 {
      color: #8B4513;
      margin-bottom: 16px;
    }

    p {
      color: #A0522D;
      margin-bottom: 24px;
    }

    .btn-primary {
      background: linear-gradient(135deg, #8B4513 0%, #A0522D 100%);
      color: #FFF8DC;
      border: none;
      padding: 12px 32px;
      border-radius: 25px;
      font-size: 16px;
      font-weight: 600;
      cursor: pointer;
      text-decoration: none;
    }
  `]
})
export class BookingComponent implements OnInit {
  constructor() {}
  ngOnInit(): void {}
}
