import { Component } from '@angular/core';
import { CommonModule } from '@angular/common';
import { RouterLink } from '@angular/router';
import { CardModule } from 'primeng/card';

@Component({
  selector: 'app-admin-home',
  standalone: true,
  imports: [CommonModule, RouterLink, CardModule],
  template: `
    <div class="admin-page">
      <div class="page-header">
        <h1>Administration</h1>
      </div>

      <div class="grid">
        @for (item of adminItems; track item.title) {
          <div class="col-12 md:col-6 lg:col-4">
            <p-card styleClass="admin-card cursor-pointer">
              <div class="flex align-items-center gap-3">
                <div class="icon-wrapper" [style.background]="item.color">
                  <i [class]="item.icon"></i>
                </div>
                <div>
                  <h3>{{ item.title }}</h3>
                  <p class="text-muted text-sm m-0">{{ item.description }}</p>
                </div>
              </div>
            </p-card>
          </div>
        }
      </div>
    </div>
  `,
  styles: [`
    .page-header {
      margin-bottom: 1.5rem;

      h1 {
        margin: 0;
        font-size: 1.5rem;
      }
    }

    :host ::ng-deep .admin-card {
      transition: transform 0.2s;

      &:hover {
        transform: translateY(-2px);
      }
    }

    .icon-wrapper {
      width: 48px;
      height: 48px;
      border-radius: 12px;
      display: flex;
      align-items: center;
      justify-content: center;

      i {
        font-size: 1.25rem;
        color: white;
      }
    }

    h3 {
      margin: 0 0 0.25rem 0;
      font-size: 1rem;
    }
  `]
})
export class AdminHomeComponent {
  adminItems = [
    { title: 'Users', description: 'Manage user accounts and permissions', icon: 'pi pi-users', color: '#3b82f6' },
    { title: 'Roles', description: 'Configure roles and access control', icon: 'pi pi-shield', color: '#8b5cf6' },
    { title: 'API Keys', description: 'Generate and manage API keys', icon: 'pi pi-key', color: '#10b981' },
    { title: 'Data Sources', description: 'Configure data source connections', icon: 'pi pi-database', color: '#f59e0b' },
    { title: 'Retention', description: 'Data retention policies', icon: 'pi pi-clock', color: '#ef4444' },
    { title: 'Settings', description: 'System configuration', icon: 'pi pi-cog', color: '#6b7280' }
  ];
}
