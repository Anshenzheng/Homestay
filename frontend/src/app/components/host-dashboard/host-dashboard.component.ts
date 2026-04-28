import { Component, OnInit } from '@angular/core';
import { Router } from '@angular/router';

@Component({
  selector: 'app-host-dashboard',
  template: `
    <div class="dashboard-container">
      <div class="container">
        <div class="dashboard-header">
          <h1 class="page-title">运营后台</h1>
          <p class="page-subtitle">管理您的民宿房源和订单</p>
        </div>

        <div class="dashboard-grid">
          <div class="dashboard-card" routerLink="/host/rooms">
            <div class="card-icon">🏠</div>
            <h3 class="card-title">房型管理</h3>
            <p class="card-desc">发布、编辑、下架您的房源</p>
            <span class="card-action">查看详情 →</span>
          </div>

          <div class="dashboard-card" routerLink="/host/orders">
            <div class="card-icon">📋</div>
            <h3 class="card-title">订单管理</h3>
            <p class="card-desc">查看和处理预订订单</p>
            <span class="card-action">查看详情 →</span>
          </div>

          <div class="dashboard-card" routerLink="/rooms">
            <div class="card-icon">👀</div>
            <h3 class="card-title">浏览房源</h3>
            <p class="card-desc">查看所有可预订的房源</p>
            <span class="card-action">查看详情 →</span>
          </div>
        </div>
      </div>
    </div>
  `,
  styles: [`
    .dashboard-container {
      min-height: calc(100vh - 60px);
      background: #FAFAFA;
      padding: 40px 0;
    }

    .container {
      max-width: 1200px;
      margin: 0 auto;
      padding: 0 20px;
    }

    .dashboard-header {
      text-align: center;
      margin-bottom: 50px;
    }

    .page-title {
      font-size: 36px;
      font-weight: 700;
      color: #8B4513;
      margin-bottom: 12px;
    }

    .page-subtitle {
      font-size: 18px;
      color: #A0522D;
    }

    .dashboard-grid {
      display: grid;
      grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
      gap: 30px;
    }

    .dashboard-card {
      background: #FFF;
      border-radius: 20px;
      padding: 40px;
      text-align: center;
      cursor: pointer;
      transition: all 0.3s ease;
      box-shadow: 0 2px 10px rgba(139, 69, 19, 0.08);
    }

    .dashboard-card:hover {
      transform: translateY(-5px);
      box-shadow: 0 10px 30px rgba(139, 69, 19, 0.15);
    }

    .card-icon {
      font-size: 64px;
      margin-bottom: 20px;
    }

    .card-title {
      font-size: 22px;
      font-weight: 600;
      color: #8B4513;
      margin-bottom: 12px;
    }

    .card-desc {
      color: #A0522D;
      margin-bottom: 20px;
      line-height: 1.6;
    }

    .card-action {
      color: #CD853F;
      font-weight: 500;
      font-size: 14px;
    }
  `]
})
export class HostDashboardComponent implements OnInit {
  constructor(private router: Router) {}
  ngOnInit(): void {}
}
