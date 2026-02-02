import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { CardModule } from 'primeng/card';
import { ChartModule } from 'primeng/chart';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, CardModule, ChartModule, TableModule, TagModule],
  template: `
    <div class="dashboard">
      <h1>Dashboard</h1>
      <p class="text-muted mb-4">Welcome to the Log Analytics & Monitoring Platform</p>

      <!-- Stats Cards -->
      <div class="grid">
        <div class="col-12 md:col-6 lg:col-3">
          <div class="stat-card">
            <div class="stat-icon logs">
              <i class="pi pi-list"></i>
            </div>
            <div class="stat-content">
              <span class="stat-value">1.2M</span>
              <span class="stat-label">Total Logs (24h)</span>
            </div>
          </div>
        </div>

        <div class="col-12 md:col-6 lg:col-3">
          <div class="stat-card">
            <div class="stat-icon errors">
              <i class="pi pi-exclamation-triangle"></i>
            </div>
            <div class="stat-content">
              <span class="stat-value">234</span>
              <span class="stat-label">Errors (24h)</span>
            </div>
          </div>
        </div>

        <div class="col-12 md:col-6 lg:col-3">
          <div class="stat-card">
            <div class="stat-icon alerts">
              <i class="pi pi-bell"></i>
            </div>
            <div class="stat-content">
              <span class="stat-value">12</span>
              <span class="stat-label">Active Alerts</span>
            </div>
          </div>
        </div>

        <div class="col-12 md:col-6 lg:col-3">
          <div class="stat-card">
            <div class="stat-icon services">
              <i class="pi pi-server"></i>
            </div>
            <div class="stat-content">
              <span class="stat-value">8</span>
              <span class="stat-label">Services Monitored</span>
            </div>
          </div>
        </div>
      </div>

      <!-- Charts Row -->
      <div class="grid mt-4">
        <div class="col-12 lg:col-8">
          <p-card header="Log Volume">
            <p-chart type="line" [data]="logVolumeData" [options]="chartOptions"></p-chart>
          </p-card>
        </div>

        <div class="col-12 lg:col-4">
          <p-card header="Log Levels">
            <p-chart type="doughnut" [data]="logLevelData" [options]="pieOptions"></p-chart>
          </p-card>
        </div>
      </div>

      <!-- Recent Alerts -->
      <div class="mt-4">
        <p-card header="Recent Alerts">
          <p-table [value]="recentAlerts" [rows]="5" styleClass="p-datatable-sm">
            <ng-template pTemplate="header">
              <tr>
                <th>Severity</th>
                <th>Alert</th>
                <th>Service</th>
                <th>Time</th>
              </tr>
            </ng-template>
            <ng-template pTemplate="body" let-alert>
              <tr>
                <td>
                  <p-tag
                    [value]="alert.severity"
                    [severity]="getSeverityColor(alert.severity)"
                  ></p-tag>
                </td>
                <td>{{ alert.name }}</td>
                <td>{{ alert.service }}</td>
                <td>{{ alert.time }}</td>
              </tr>
            </ng-template>
            <ng-template pTemplate="emptymessage">
              <tr>
                <td colspan="4" class="text-center text-muted">No recent alerts</td>
              </tr>
            </ng-template>
          </p-table>
        </p-card>
      </div>
    </div>
  `,
  styles: [`
    .dashboard {
      h1 {
        margin: 0 0 0.25rem 0;
        font-size: 1.75rem;
      }
    }

    .stat-card {
      background: white;
      border-radius: 12px;
      padding: 1.5rem;
      display: flex;
      align-items: center;
      gap: 1rem;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    }

    .stat-icon {
      width: 56px;
      height: 56px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;

      i {
        font-size: 1.5rem;
        color: white;
      }

      &.logs { background: linear-gradient(135deg, #3b82f6, #1d4ed8); }
      &.errors { background: linear-gradient(135deg, #ef4444, #dc2626); }
      &.alerts { background: linear-gradient(135deg, #f59e0b, #d97706); }
      &.services { background: linear-gradient(135deg, #10b981, #059669); }
    }

    .stat-content {
      display: flex;
      flex-direction: column;
    }

    .stat-value {
      font-size: 1.75rem;
      font-weight: 700;
      color: #1e293b;
    }

    .stat-label {
      font-size: 0.875rem;
      color: #64748b;
    }
  `]
})
export class DashboardComponent {
  logVolumeData = {
    labels: ['00:00', '04:00', '08:00', '12:00', '16:00', '20:00'],
    datasets: [
      {
        label: 'Logs',
        data: [45000, 52000, 78000, 95000, 82000, 65000],
        fill: true,
        borderColor: '#3b82f6',
        backgroundColor: 'rgba(59, 130, 246, 0.1)',
        tension: 0.4
      }
    ]
  };

  logLevelData = {
    labels: ['Info', 'Warning', 'Error', 'Debug'],
    datasets: [
      {
        data: [65, 20, 10, 5],
        backgroundColor: ['#3b82f6', '#f59e0b', '#ef4444', '#6b7280']
      }
    ]
  };

  chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { display: false }
    },
    scales: {
      y: { beginAtZero: true }
    }
  };

  pieOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { position: 'bottom' }
    }
  };

  recentAlerts = [
    { severity: 'critical', name: 'High Error Rate', service: 'api-gateway', time: '5 min ago' },
    { severity: 'warning', name: 'Memory Usage High', service: 'auth-service', time: '15 min ago' },
    { severity: 'info', name: 'New Deployment', service: 'log-service', time: '1 hour ago' }
  ];

  getSeverityColor(severity: string): 'success' | 'info' | 'warning' | 'danger' {
    switch (severity) {
      case 'critical': return 'danger';
      case 'warning': return 'warning';
      case 'info': return 'info';
      default: return 'success';
    }
  }
}
