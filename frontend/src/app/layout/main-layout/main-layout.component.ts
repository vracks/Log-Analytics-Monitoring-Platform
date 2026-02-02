import { Component, signal } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterOutlet, RouterLink, RouterLinkActive } from '@angular/router';
import { ButtonModule } from 'primeng/button';
import { AvatarModule } from 'primeng/avatar';
import { MenuModule } from 'primeng/menu';
import { TooltipModule } from 'primeng/tooltip';
import { MenuItem } from 'primeng/api';
import { AuthService } from '@core/services/auth.service';

@Component({
  selector: 'app-main-layout',
  standalone: true,
  imports: [
    CommonModule,
    RouterOutlet,
    RouterLink,
    RouterLinkActive,
    ButtonModule,
    AvatarModule,
    MenuModule,
    TooltipModule
  ],
  template: `
    <div class="layout-wrapper" [class.sidebar-collapsed]="sidebarCollapsed()">
      <!-- Sidebar -->
      <aside class="sidebar">
        <div class="sidebar-header">
          <div class="logo" [class.collapsed]="sidebarCollapsed()">
            <i class="pi pi-chart-line"></i>
            @if (!sidebarCollapsed()) {
              <span>LAMP</span>
            }
          </div>
          <button
            pButton
            [icon]="sidebarCollapsed() ? 'pi pi-angle-right' : 'pi pi-angle-left'"
            class="p-button-text p-button-sm toggle-btn"
            (click)="toggleSidebar()"
          ></button>
        </div>

        <nav class="sidebar-nav">
          @for (item of menuItems; track item.label) {
            <a
              [routerLink]="item.routerLink"
              routerLinkActive="active"
              [routerLinkActiveOptions]="{ exact: item.exact || false }"
              class="nav-item"
              [pTooltip]="sidebarCollapsed() ? item.label : ''"
              tooltipPosition="right"
            >
              <i [class]="item.icon"></i>
              @if (!sidebarCollapsed()) {
                <span>{{ item.label }}</span>
              }
            </a>
          }
        </nav>

        <div class="sidebar-footer">
          @if (!sidebarCollapsed()) {
            <div class="user-info">
              <p-avatar
                [label]="userInitials"
                shape="circle"
                size="normal"
              ></p-avatar>
              <div class="user-details">
                <span class="user-name">{{ authService.userFullName() }}</span>
                <span class="user-email">{{ authService.currentUser()?.email }}</span>
              </div>
            </div>
          }
          <button
            pButton
            icon="pi pi-sign-out"
            [label]="sidebarCollapsed() ? '' : 'Logout'"
            class="p-button-text p-button-danger logout-btn"
            (click)="logout()"
            [pTooltip]="sidebarCollapsed() ? 'Logout' : ''"
            tooltipPosition="right"
          ></button>
        </div>
      </aside>

      <!-- Main Content -->
      <main class="main-content">
        <header class="topbar">
          <div class="topbar-left">
            <!-- Breadcrumb or page title can go here -->
          </div>
          <div class="topbar-right">
            <button
              pButton
              icon="pi pi-bell"
              class="p-button-text p-button-rounded"
              pTooltip="Notifications"
            ></button>
            <button
              pButton
              icon="pi pi-cog"
              class="p-button-text p-button-rounded"
              pTooltip="Settings"
              routerLink="/admin/settings"
            ></button>
          </div>
        </header>

        <div class="content-area">
          <router-outlet></router-outlet>
        </div>
      </main>
    </div>
  `,
  styles: [`
    .layout-wrapper {
      display: flex;
      min-height: 100vh;
    }

    .sidebar {
      width: 260px;
      background: #1e293b;
      color: white;
      display: flex;
      flex-direction: column;
      transition: width 0.2s ease;
      position: fixed;
      height: 100vh;
      z-index: 100;
    }

    .layout-wrapper.sidebar-collapsed .sidebar {
      width: 70px;
    }

    .sidebar-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 1rem;
      border-bottom: 1px solid #334155;
    }

    .logo {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      font-size: 1.25rem;
      font-weight: 700;

      i {
        font-size: 1.5rem;
        color: #60a5fa;
      }

      &.collapsed {
        justify-content: center;
      }
    }

    .toggle-btn {
      color: #94a3b8 !important;

      &:hover {
        color: white !important;
        background: #334155 !important;
      }
    }

    .sidebar-nav {
      flex: 1;
      padding: 1rem 0.5rem;
      overflow-y: auto;
    }

    .nav-item {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      padding: 0.75rem 1rem;
      margin-bottom: 0.25rem;
      color: #94a3b8;
      text-decoration: none;
      border-radius: 8px;
      transition: all 0.15s ease;

      i {
        font-size: 1.1rem;
        width: 20px;
        text-align: center;
      }

      &:hover {
        background: #334155;
        color: white;
      }

      &.active {
        background: #3b82f6;
        color: white;
      }
    }

    .sidebar-collapsed .nav-item {
      justify-content: center;
      padding: 0.75rem;

      span {
        display: none;
      }
    }

    .sidebar-footer {
      padding: 1rem;
      border-top: 1px solid #334155;
    }

    .user-info {
      display: flex;
      align-items: center;
      gap: 0.75rem;
      margin-bottom: 0.75rem;
    }

    .user-details {
      display: flex;
      flex-direction: column;
      overflow: hidden;
    }

    .user-name {
      font-weight: 500;
      font-size: 0.9rem;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .user-email {
      font-size: 0.75rem;
      color: #94a3b8;
      white-space: nowrap;
      overflow: hidden;
      text-overflow: ellipsis;
    }

    .logout-btn {
      width: 100%;
      justify-content: flex-start;
    }

    .sidebar-collapsed .logout-btn {
      justify-content: center;
    }

    .main-content {
      flex: 1;
      margin-left: 260px;
      display: flex;
      flex-direction: column;
      transition: margin-left 0.2s ease;
    }

    .layout-wrapper.sidebar-collapsed .main-content {
      margin-left: 70px;
    }

    .topbar {
      height: 60px;
      background: white;
      border-bottom: 1px solid #e2e8f0;
      display: flex;
      align-items: center;
      justify-content: space-between;
      padding: 0 1.5rem;
      position: sticky;
      top: 0;
      z-index: 50;
    }

    .topbar-right {
      display: flex;
      align-items: center;
      gap: 0.5rem;
    }

    .content-area {
      flex: 1;
      padding: 1.5rem;
      background: #f8fafc;
      overflow-y: auto;
    }
  `]
})
export class MainLayoutComponent {
  sidebarCollapsed = signal(false);

  menuItems = [
    { label: 'Dashboard', icon: 'pi pi-home', routerLink: '/dashboard', exact: true },
    { label: 'Logs', icon: 'pi pi-list', routerLink: '/logs' },
    { label: 'Metrics', icon: 'pi pi-chart-bar', routerLink: '/metrics' },
    { label: 'Alerts', icon: 'pi pi-bell', routerLink: '/alerts' },
    { label: 'Traces', icon: 'pi pi-sitemap', routerLink: '/traces' },
    { label: 'Dashboards', icon: 'pi pi-th-large', routerLink: '/dashboards' },
    { label: 'Admin', icon: 'pi pi-cog', routerLink: '/admin' }
  ];

  get userInitials(): string {
    const user = this.authService.currentUser();
    if (user?.firstName && user?.lastName) {
      return `${user.firstName[0]}${user.lastName[0]}`.toUpperCase();
    }
    return user?.email?.[0]?.toUpperCase() || 'U';
  }

  constructor(public authService: AuthService) {}

  toggleSidebar(): void {
    this.sidebarCollapsed.update(v => !v);
  }

  logout(): void {
    this.authService.logout();
  }
}
