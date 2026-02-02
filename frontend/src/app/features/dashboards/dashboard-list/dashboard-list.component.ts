import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { DialogModule } from 'primeng/dialog';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { MessageService, ConfirmationService } from 'primeng/api';
import { Subject, takeUntil, debounceTime, distinctUntilChanged } from 'rxjs';

import { DashboardService } from '../../../core/services/dashboard.service';
import { Dashboard, DashboardCreateRequest } from '../../../core/models/dashboard.model';

@Component({
  selector: 'app-dashboard-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    CardModule,
    InputTextModule,
    DialogModule,
    InputTextareaModule,
    ProgressSpinnerModule,
    ToastModule,
    ConfirmDialogModule
  ],
  providers: [MessageService, ConfirmationService],
  template: `
    <div class="dashboards-page">
      <p-toast></p-toast>
      <p-confirmDialog></p-confirmDialog>

      <div class="page-header">
        <h1>Dashboards</h1>
        <button pButton icon="pi pi-plus" label="New Dashboard" (click)="showCreateDialog()"></button>
      </div>

      <div class="search-bar mb-4">
        <span class="p-input-icon-left w-full" style="max-width: 400px;">
          <i class="pi pi-search"></i>
          <input
            type="text"
            pInputText
            [(ngModel)]="searchQuery"
            (ngModelChange)="onSearchChange($event)"
            placeholder="Search dashboards..."
            class="w-full"
          />
        </span>
      </div>

      @if (loading) {
        <div class="loading-container">
          <p-progressSpinner strokeWidth="4"></p-progressSpinner>
          <p>Loading dashboards...</p>
        </div>
      } @else if (dashboards.length === 0) {
        <div class="empty-state">
          <i class="pi pi-th-large"></i>
          <h3>No Dashboards Found</h3>
          <p>{{ searchQuery ? 'No dashboards match your search.' : 'Create your first dashboard to get started.' }}</p>
          @if (!searchQuery) {
            <button pButton icon="pi pi-plus" label="Create Dashboard" (click)="showCreateDialog()"></button>
          }
        </div>
      } @else {
        <div class="grid">
          @for (dashboard of dashboards; track dashboard.id) {
            <div class="col-12 md:col-6 lg:col-4">
              <p-card styleClass="dashboard-card cursor-pointer" (click)="openDashboard(dashboard)">
                <ng-template pTemplate="header">
                  <div class="dashboard-preview" [style.background]="getGradient(dashboard.id)">
                    <i class="pi pi-th-large"></i>
                    @if (dashboard.isStarred) {
                      <i class="pi pi-star-fill star-icon"></i>
                    }
                  </div>
                </ng-template>
                <div class="dashboard-info">
                  <h3>{{ dashboard.name }}</h3>
                  <p class="text-muted text-sm">{{ dashboard.description || 'No description' }}</p>
                  <div class="dashboard-meta">
                    <span><i class="pi pi-th-large"></i> {{ dashboard.widgetCount || 0 }} widgets</span>
                    <span><i class="pi pi-clock"></i> {{ formatDate(dashboard.updatedAt) }}</span>
                  </div>
                  <div class="dashboard-actions" (click)="$event.stopPropagation()">
                    <button
                      pButton
                      icon="pi pi-star{{ dashboard.isStarred ? '-fill' : '' }}"
                      class="p-button-text p-button-sm"
                      [class.starred]="dashboard.isStarred"
                      (click)="toggleStar(dashboard)"
                      pTooltip="Toggle Star"
                    ></button>
                    <button
                      pButton
                      icon="pi pi-pencil"
                      class="p-button-text p-button-sm"
                      (click)="editDashboard(dashboard)"
                      pTooltip="Edit"
                    ></button>
                    <button
                      pButton
                      icon="pi pi-trash"
                      class="p-button-text p-button-sm p-button-danger"
                      (click)="confirmDelete(dashboard)"
                      pTooltip="Delete"
                    ></button>
                  </div>
                </div>
              </p-card>
            </div>
          }
        </div>
      }

      <!-- Create/Edit Dialog -->
      <p-dialog
        [(visible)]="showDialog"
        [header]="editingDashboard ? 'Edit Dashboard' : 'Create Dashboard'"
        [modal]="true"
        [style]="{width: '500px'}"
        [draggable]="false"
        [resizable]="false"
      >
        <div class="dialog-content">
          <div class="field mb-4">
            <label for="name" class="block mb-2">Name *</label>
            <input
              id="name"
              type="text"
              pInputText
              [(ngModel)]="dialogData.name"
              class="w-full"
              placeholder="Dashboard name"
            />
          </div>
          <div class="field mb-4">
            <label for="description" class="block mb-2">Description</label>
            <textarea
              id="description"
              pInputTextarea
              [(ngModel)]="dialogData.description"
              class="w-full"
              rows="3"
              placeholder="Optional description"
            ></textarea>
          </div>
          <div class="field">
            <label class="block mb-2">
              <input type="checkbox" [(ngModel)]="dialogData.isPublic" class="mr-2" />
              Make this dashboard public
            </label>
          </div>
        </div>
        <ng-template pTemplate="footer">
          <button pButton label="Cancel" class="p-button-text" (click)="closeDialog()"></button>
          <button
            pButton
            [label]="editingDashboard ? 'Update' : 'Create'"
            (click)="saveDashboard()"
            [disabled]="!dialogData.name"
            [loading]="saving"
          ></button>
        </ng-template>
      </p-dialog>
    </div>
  `,
  styles: [`
    .page-header {
      display: flex;
      justify-content: space-between;
      align-items: center;
      margin-bottom: 1.5rem;

      h1 {
        margin: 0;
        font-size: 1.5rem;
      }
    }

    .loading-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 4rem;
      color: #64748b;
    }

    .empty-state {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 4rem;
      text-align: center;

      i {
        font-size: 4rem;
        color: #cbd5e1;
        margin-bottom: 1rem;
      }

      h3 {
        margin: 0 0 0.5rem 0;
        color: #1e293b;
      }

      p {
        margin: 0 0 1.5rem 0;
        color: #64748b;
      }
    }

    :host ::ng-deep .dashboard-card {
      transition: transform 0.2s, box-shadow 0.2s;
      height: 100%;

      &:hover {
        transform: translateY(-4px);
        box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
      }
    }

    .dashboard-preview {
      height: 120px;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;

      i {
        font-size: 3rem;
        color: rgba(255, 255, 255, 0.5);
      }

      .star-icon {
        position: absolute;
        top: 10px;
        right: 10px;
        font-size: 1.25rem;
        color: #fbbf24;
      }
    }

    .dashboard-info {
      h3 {
        margin: 0 0 0.5rem 0;
        font-size: 1.1rem;
      }

      p {
        margin: 0 0 1rem 0;
        min-height: 2.5rem;
      }
    }

    .dashboard-meta {
      display: flex;
      gap: 1rem;
      font-size: 0.8rem;
      color: #64748b;
      margin-bottom: 0.75rem;

      span {
        display: flex;
        align-items: center;
        gap: 0.25rem;
      }
    }

    .dashboard-actions {
      display: flex;
      gap: 0.25rem;
      padding-top: 0.5rem;
      border-top: 1px solid #e2e8f0;

      button.starred {
        color: #f59e0b;
      }
    }

    .dialog-content {
      padding: 1rem 0;
    }

    .field label {
      font-weight: 500;
      color: #374151;
    }
  `]
})
export class DashboardListComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();
  private searchSubject = new Subject<string>();

  searchQuery = '';
  dashboards: Dashboard[] = [];
  loading = false;
  saving = false;

  // Dialog
  showDialog = false;
  editingDashboard: Dashboard | null = null;
  dialogData: DashboardCreateRequest = {
    name: '',
    description: '',
    isPublic: false
  };

  // Gradient colors for dashboard previews
  private gradients = [
    'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
    'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
    'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
    'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)',
    'linear-gradient(135deg, #fa709a 0%, #fee140 100%)',
    'linear-gradient(135deg, #a8edea 0%, #fed6e3 100%)',
    'linear-gradient(135deg, #5ee7df 0%, #b490ca 100%)',
    'linear-gradient(135deg, #d299c2 0%, #fef9d7 100%)'
  ];

  constructor(
    private dashboardService: DashboardService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService,
    private router: Router
  ) {}

  ngOnInit(): void {
    this.loadDashboards();

    // Setup search debounce
    this.searchSubject.pipe(
      debounceTime(300),
      distinctUntilChanged(),
      takeUntil(this.destroy$)
    ).subscribe(query => {
      this.loadDashboards(query);
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadDashboards(search?: string): void {
    this.loading = true;
    this.dashboardService.getDashboards(search)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (dashboards) => {
          this.dashboards = dashboards;
          this.loading = false;
        },
        error: (err) => {
          this.loading = false;
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to load dashboards'
          });
        }
      });
  }

  onSearchChange(query: string): void {
    this.searchSubject.next(query);
  }

  openDashboard(dashboard: Dashboard): void {
    this.router.navigate(['/dashboards', dashboard.id]);
  }

  showCreateDialog(): void {
    this.editingDashboard = null;
    this.dialogData = {
      name: '',
      description: '',
      isPublic: false
    };
    this.showDialog = true;
  }

  editDashboard(dashboard: Dashboard): void {
    this.editingDashboard = dashboard;
    this.dialogData = {
      name: dashboard.name,
      description: dashboard.description || '',
      isPublic: dashboard.isPublic || false
    };
    this.showDialog = true;
  }

  closeDialog(): void {
    this.showDialog = false;
    this.editingDashboard = null;
  }

  saveDashboard(): void {
    if (!this.dialogData.name) return;

    this.saving = true;

    if (this.editingDashboard) {
      // Update existing dashboard
      this.dashboardService.updateDashboard(this.editingDashboard.id, this.dialogData)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (updated) => {
            this.saving = false;
            if (updated) {
              const index = this.dashboards.findIndex(d => d.id === this.editingDashboard!.id);
              if (index !== -1) {
                this.dashboards[index] = updated;
              }
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'Dashboard updated successfully'
              });
              this.closeDialog();
            } else {
              this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: 'Failed to update dashboard'
              });
            }
          },
          error: () => {
            this.saving = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update dashboard'
            });
          }
        });
    } else {
      // Create new dashboard
      this.dashboardService.createDashboard(this.dialogData)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (created) => {
            this.saving = false;
            if (created) {
              this.dashboards.unshift(created);
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'Dashboard created successfully'
              });
              this.closeDialog();
            } else {
              this.messageService.add({
                severity: 'error',
                summary: 'Error',
                detail: 'Failed to create dashboard'
              });
            }
          },
          error: () => {
            this.saving = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to create dashboard'
            });
          }
        });
    }
  }

  toggleStar(dashboard: Dashboard): void {
    this.dashboardService.toggleStar(dashboard.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (updated) => {
          if (updated) {
            const index = this.dashboards.findIndex(d => d.id === dashboard.id);
            if (index !== -1) {
              this.dashboards[index] = updated;
            }
          }
        }
      });
  }

  confirmDelete(dashboard: Dashboard): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${dashboard.name}"?`,
      header: 'Delete Dashboard',
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      accept: () => {
        this.deleteDashboard(dashboard);
      }
    });
  }

  deleteDashboard(dashboard: Dashboard): void {
    this.dashboardService.deleteDashboard(dashboard.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (success) => {
          if (success) {
            this.dashboards = this.dashboards.filter(d => d.id !== dashboard.id);
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Dashboard deleted successfully'
            });
          } else {
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to delete dashboard'
            });
          }
        }
      });
  }

  getGradient(id: string): string {
    // Use the ID to consistently pick a gradient
    const hash = id.split('').reduce((acc, char) => acc + char.charCodeAt(0), 0);
    return this.gradients[hash % this.gradients.length];
  }

  formatDate(dateString?: string): string {
    if (!dateString) return 'Never';

    const date = new Date(dateString);
    const now = new Date();
    const diffMs = now.getTime() - date.getTime();
    const diffMins = Math.floor(diffMs / 60000);
    const diffHours = Math.floor(diffMs / 3600000);
    const diffDays = Math.floor(diffMs / 86400000);

    if (diffMins < 1) return 'Just now';
    if (diffMins < 60) return `${diffMins} min ago`;
    if (diffHours < 24) return `${diffHours} hour${diffHours > 1 ? 's' : ''} ago`;
    if (diffDays < 7) return `${diffDays} day${diffDays > 1 ? 's' : ''} ago`;

    return date.toLocaleDateString();
  }
}
