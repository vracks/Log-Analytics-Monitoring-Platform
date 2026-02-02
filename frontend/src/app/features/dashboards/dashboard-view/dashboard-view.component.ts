import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { ActivatedRoute, Router } from '@angular/router';
import { FormsModule } from '@angular/forms';
import { ButtonModule } from 'primeng/button';
import { CardModule } from 'primeng/card';
import { DialogModule } from 'primeng/dialog';
import { DropdownModule } from 'primeng/dropdown';
import { InputTextModule } from 'primeng/inputtext';
import { InputTextareaModule } from 'primeng/inputtextarea';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { ToastModule } from 'primeng/toast';
import { ConfirmDialogModule } from 'primeng/confirmdialog';
import { ChartModule } from 'primeng/chart';
import { TableModule } from 'primeng/table';
import { TooltipModule } from 'primeng/tooltip';
import { MessageService, ConfirmationService } from 'primeng/api';
import { Subject, takeUntil } from 'rxjs';

import { DashboardService } from '../../../core/services/dashboard.service';
import { MetricsService } from '../../../core/services/metrics.service';
import { Dashboard, Widget, WidgetCreateRequest, WidgetUpdateRequest } from '../../../core/models/dashboard.model';

@Component({
  selector: 'app-dashboard-view',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    ButtonModule,
    CardModule,
    DialogModule,
    DropdownModule,
    InputTextModule,
    InputTextareaModule,
    ProgressSpinnerModule,
    ToastModule,
    ConfirmDialogModule,
    ChartModule,
    TableModule,
    TooltipModule
  ],
  providers: [MessageService, ConfirmationService],
  template: `
    <div class="dashboard-view">
      <p-toast></p-toast>
      <p-confirmDialog></p-confirmDialog>

      @if (loading) {
        <div class="loading-container">
          <p-progressSpinner strokeWidth="4"></p-progressSpinner>
          <p>Loading dashboard...</p>
        </div>
      } @else if (!dashboard) {
        <div class="not-found">
          <i class="pi pi-exclamation-circle"></i>
          <h2>Dashboard Not Found</h2>
          <p>The dashboard you're looking for doesn't exist or has been deleted.</p>
          <button pButton label="Back to Dashboards" icon="pi pi-arrow-left" (click)="goBack()"></button>
        </div>
      } @else {
        <!-- Header -->
        <div class="dashboard-header">
          <div class="header-left">
            <button pButton icon="pi pi-arrow-left" class="p-button-text" (click)="goBack()" pTooltip="Back"></button>
            <div class="dashboard-title">
              <h1>{{ dashboard.name }}</h1>
              @if (dashboard.description) {
                <p>{{ dashboard.description }}</p>
              }
            </div>
          </div>
          <div class="header-actions">
            <p-dropdown
              [options]="timeRanges"
              [(ngModel)]="selectedTimeRange"
              optionLabel="label"
              optionValue="value"
              (onChange)="onTimeRangeChange()"
              [style]="{'width': '180px'}"
            ></p-dropdown>
            <button pButton icon="pi pi-refresh" label="Refresh" (click)="refreshWidgets()" [loading]="refreshing"></button>
            <button pButton icon="pi pi-plus" label="Add Widget" (click)="showAddWidgetDialog()"></button>
          </div>
        </div>

        <!-- Widgets Grid -->
        @if (widgets.length === 0) {
          <div class="empty-widgets">
            <i class="pi pi-th-large"></i>
            <h3>No Widgets Yet</h3>
            <p>Add widgets to visualize your data</p>
            <button pButton icon="pi pi-plus" label="Add Your First Widget" (click)="showAddWidgetDialog()"></button>
          </div>
        } @else {
          <div class="widgets-grid">
            @for (widget of widgets; track widget.id) {
              <div class="widget-container" [ngClass]="'widget-' + getWidgetSize(widget)">
                <p-card styleClass="widget-card">
                  <ng-template pTemplate="header">
                    <div class="widget-header">
                      <span class="widget-title">{{ widget.title || 'Untitled Widget' }}</span>
                      <div class="widget-actions">
                        <button pButton icon="pi pi-refresh" class="p-button-text p-button-sm"
                          (click)="refreshWidgetData(widget)" [loading]="widgetLoading[widget.id]" pTooltip="Refresh"></button>
                        <button pButton icon="pi pi-pencil" class="p-button-text p-button-sm"
                          (click)="editWidget(widget)" pTooltip="Edit"></button>
                        <button pButton icon="pi pi-trash" class="p-button-text p-button-sm p-button-danger"
                          (click)="confirmDeleteWidget(widget)" pTooltip="Delete"></button>
                      </div>
                    </div>
                  </ng-template>

                  <div class="widget-content">
                    @switch (widget.type) {
                      @case ('line-chart') {
                        <p-chart type="line" [data]="widgetData[widget.id]?.chartData" [options]="chartOptions" [style]="{'height': '250px'}"></p-chart>
                      }
                      @case ('bar-chart') {
                        <p-chart type="bar" [data]="widgetData[widget.id]?.chartData" [options]="chartOptions" [style]="{'height': '250px'}"></p-chart>
                      }
                      @case ('pie-chart') {
                        <p-chart type="pie" [data]="widgetData[widget.id]?.chartData" [options]="pieChartOptions" [style]="{'height': '250px'}"></p-chart>
                      }
                      @case ('stat') {
                        <div class="stat-widget">
                          <div class="stat-value">{{ widgetData[widget.id]?.value || '—' }}</div>
                          <div class="stat-label">{{ widget.config?.['label'] || widget.title }}</div>
                        </div>
                      }
                      @case ('table') {
                        <p-table [value]="widgetData[widget.id]?.tableData || []" styleClass="p-datatable-sm" [scrollable]="true" scrollHeight="250px">
                          <ng-template pTemplate="header">
                            <tr>
                              @for (col of getTableColumns(widget); track col) {
                                <th>{{ col }}</th>
                              }
                            </tr>
                          </ng-template>
                          <ng-template pTemplate="body" let-row>
                            <tr>
                              @for (col of getTableColumns(widget); track col) {
                                <td>{{ row[col] }}</td>
                              }
                            </tr>
                          </ng-template>
                        </p-table>
                      }
                      @default {
                        <div class="widget-placeholder">
                          <i class="pi pi-chart-line"></i>
                          <p>{{ widget.type }}</p>
                        </div>
                      }
                    }
                  </div>

                  @if (widget.query) {
                    <ng-template pTemplate="footer">
                      <div class="widget-footer">
                        <code>{{ widget.query }}</code>
                      </div>
                    </ng-template>
                  }
                </p-card>
              </div>
            }
          </div>
        }
      }

      <!-- Add/Edit Widget Dialog -->
      <p-dialog
        [(visible)]="showWidgetDialog"
        [header]="editingWidget ? 'Edit Widget' : 'Add Widget'"
        [modal]="true"
        [style]="{width: '600px'}"
        [draggable]="false"
        [resizable]="false"
      >
        <div class="widget-dialog-content">
          <div class="field mb-4">
            <label class="block mb-2">Widget Type *</label>
            <p-dropdown
              [options]="widgetTypes"
              [(ngModel)]="widgetForm.type"
              optionLabel="label"
              optionValue="value"
              placeholder="Select widget type"
              class="w-full"
            ></p-dropdown>
          </div>

          <div class="field mb-4">
            <label class="block mb-2">Title *</label>
            <input type="text" pInputText [(ngModel)]="widgetForm.title" class="w-full" placeholder="Widget title" />
          </div>

          <div class="field mb-4">
            <label class="block mb-2">Description</label>
            <textarea pInputTextarea [(ngModel)]="widgetForm.description" class="w-full" rows="2" placeholder="Optional description"></textarea>
          </div>

          <div class="field mb-4">
            <label class="block mb-2">Data Source *</label>
            <p-dropdown
              [options]="dataSources"
              [(ngModel)]="widgetForm.dataSource"
              optionLabel="label"
              optionValue="value"
              placeholder="Select data source"
              class="w-full"
            ></p-dropdown>
          </div>

          <div class="field mb-4">
            <label class="block mb-2">Query</label>
            <textarea pInputTextarea [(ngModel)]="widgetForm.query" class="w-full" rows="3"
              placeholder="e.g., rate(http_requests_total[5m])"></textarea>
            <small class="text-muted">PromQL query for metrics, or search query for logs</small>
          </div>

          <div class="field mb-4">
            <label class="block mb-2">Size</label>
            <p-dropdown
              [options]="widgetSizes"
              [(ngModel)]="widgetForm.size"
              optionLabel="label"
              optionValue="value"
              placeholder="Select size"
              class="w-full"
            ></p-dropdown>
          </div>
        </div>

        <ng-template pTemplate="footer">
          <button pButton label="Cancel" class="p-button-text" (click)="closeWidgetDialog()"></button>
          <button pButton [label]="editingWidget ? 'Update' : 'Add'" (click)="saveWidget()"
            [disabled]="!widgetForm.type || !widgetForm.title || !widgetForm.dataSource" [loading]="savingWidget"></button>
        </ng-template>
      </p-dialog>
    </div>
  `,
  styles: [`
    .dashboard-view {
      height: 100%;
    }

    .loading-container, .not-found {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 4rem;
      text-align: center;
      color: #64748b;

      i {
        font-size: 4rem;
        margin-bottom: 1rem;
        opacity: 0.5;
      }

      h2 {
        margin: 0 0 0.5rem 0;
        color: #1e293b;
      }

      p {
        margin: 0 0 1.5rem 0;
      }
    }

    .dashboard-header {
      display: flex;
      justify-content: space-between;
      align-items: flex-start;
      margin-bottom: 1.5rem;
      flex-wrap: wrap;
      gap: 1rem;

      .header-left {
        display: flex;
        align-items: flex-start;
        gap: 0.5rem;

        .dashboard-title {
          h1 {
            margin: 0;
            font-size: 1.5rem;
          }

          p {
            margin: 0.25rem 0 0 0;
            color: #64748b;
            font-size: 0.875rem;
          }
        }
      }

      .header-actions {
        display: flex;
        gap: 0.5rem;
        align-items: center;
      }
    }

    .empty-widgets {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 4rem;
      text-align: center;
      background: #f8fafc;
      border-radius: 8px;
      border: 2px dashed #e2e8f0;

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

    .widgets-grid {
      display: grid;
      grid-template-columns: repeat(12, 1fr);
      gap: 1rem;

      .widget-container {
        &.widget-small {
          grid-column: span 4;
        }
        &.widget-medium {
          grid-column: span 6;
        }
        &.widget-large {
          grid-column: span 12;
        }

        @media (max-width: 1200px) {
          &.widget-small {
            grid-column: span 6;
          }
        }

        @media (max-width: 768px) {
          &.widget-small, &.widget-medium {
            grid-column: span 12;
          }
        }
      }
    }

    :host ::ng-deep .widget-card {
      height: 100%;

      .p-card-header {
        padding: 0.75rem 1rem;
        border-bottom: 1px solid #e2e8f0;
      }

      .p-card-body {
        padding: 0;
      }

      .p-card-content {
        padding: 1rem;
      }

      .p-card-footer {
        padding: 0.5rem 1rem;
        border-top: 1px solid #e2e8f0;
        background: #f8fafc;
      }
    }

    .widget-header {
      display: flex;
      justify-content: space-between;
      align-items: center;

      .widget-title {
        font-weight: 600;
        font-size: 0.95rem;
      }

      .widget-actions {
        display: flex;
        gap: 0.25rem;
      }
    }

    .widget-content {
      min-height: 250px;
      display: flex;
      align-items: center;
      justify-content: center;
    }

    .widget-placeholder {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      color: #94a3b8;

      i {
        font-size: 3rem;
        margin-bottom: 0.5rem;
      }
    }

    .widget-footer {
      code {
        font-size: 0.75rem;
        color: #64748b;
        word-break: break-all;
      }
    }

    .stat-widget {
      text-align: center;
      padding: 1rem;

      .stat-value {
        font-size: 3rem;
        font-weight: 700;
        color: #1e293b;
        line-height: 1;
      }

      .stat-label {
        font-size: 0.875rem;
        color: #64748b;
        margin-top: 0.5rem;
      }
    }

    .widget-dialog-content {
      padding: 1rem 0;
    }

    .field label {
      font-weight: 500;
      color: #374151;
    }

    .text-muted {
      color: #64748b;
    }
  `]
})
export class DashboardViewComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();
  private dashboardId: string = '';

  dashboard: Dashboard | null = null;
  widgets: Widget[] = [];
  loading = false;
  refreshing = false;
  savingWidget = false;

  // Widget data cache
  widgetData: Record<string, any> = {};
  widgetLoading: Record<string, boolean> = {};

  // Time range
  selectedTimeRange = '1h';
  timeRanges = [
    { label: 'Last 15 minutes', value: '15m' },
    { label: 'Last 1 hour', value: '1h' },
    { label: 'Last 6 hours', value: '6h' },
    { label: 'Last 24 hours', value: '24h' },
    { label: 'Last 7 days', value: '7d' }
  ];

  // Widget dialog
  showWidgetDialog = false;
  editingWidget: Widget | null = null;
  widgetForm = {
    type: '',
    title: '',
    description: '',
    dataSource: 'metrics' as 'logs' | 'metrics' | 'traces' | 'static',
    query: '',
    size: 'medium'
  };

  widgetTypes = [
    { label: 'Line Chart', value: 'line-chart' },
    { label: 'Bar Chart', value: 'bar-chart' },
    { label: 'Pie Chart', value: 'pie-chart' },
    { label: 'Stat/Number', value: 'stat' },
    { label: 'Table', value: 'table' }
  ];

  dataSources = [
    { label: 'Metrics (Prometheus)', value: 'metrics' },
    { label: 'Logs (OpenSearch)', value: 'logs' },
    { label: 'Traces (Jaeger)', value: 'traces' },
    { label: 'Static', value: 'static' }
  ];

  widgetSizes = [
    { label: 'Small (1/3 width)', value: 'small' },
    { label: 'Medium (1/2 width)', value: 'medium' },
    { label: 'Large (Full width)', value: 'large' }
  ];

  // Chart options
  chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { position: 'top' as const }
    },
    scales: {
      y: { beginAtZero: true }
    }
  };

  pieChartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { position: 'right' as const }
    }
  };

  private chartColors = [
    '#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6',
    '#ec4899', '#06b6d4', '#84cc16', '#f97316', '#6366f1'
  ];

  constructor(
    private route: ActivatedRoute,
    private router: Router,
    private dashboardService: DashboardService,
    private metricsService: MetricsService,
    private messageService: MessageService,
    private confirmationService: ConfirmationService
  ) {}

  ngOnInit(): void {
    this.route.paramMap.pipe(takeUntil(this.destroy$)).subscribe(params => {
      this.dashboardId = params.get('id') || '';
      if (this.dashboardId) {
        this.loadDashboard();
      }
    });
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadDashboard(): void {
    this.loading = true;
    this.dashboardService.getDashboardById(this.dashboardId)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (dashboard) => {
          this.loading = false;
          this.dashboard = dashboard;
          if (dashboard) {
            this.widgets = dashboard.widgets || [];
            this.loadAllWidgetData();
          }
        },
        error: () => {
          this.loading = false;
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to load dashboard'
          });
        }
      });
  }

  loadAllWidgetData(): void {
    this.widgets.forEach(widget => {
      this.loadWidgetData(widget);
    });
  }

  loadWidgetData(widget: Widget): void {
    if (widget.dataSource !== 'metrics' || !widget.query) {
      // For non-metrics or no query, show placeholder
      this.widgetData[widget.id] = this.getPlaceholderData(widget);
      return;
    }

    this.widgetLoading[widget.id] = true;
    const { start, end, step } = this.metricsService.getTimeRange(this.selectedTimeRange);

    this.metricsService.rangeQuery(widget.query, start, end, step)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response) => {
          this.widgetLoading[widget.id] = false;
          if (response.status === 'success' && response.result) {
            this.widgetData[widget.id] = this.transformMetricsData(widget, response);
          } else {
            this.widgetData[widget.id] = this.getPlaceholderData(widget);
          }
        },
        error: () => {
          this.widgetLoading[widget.id] = false;
          this.widgetData[widget.id] = this.getPlaceholderData(widget);
        }
      });
  }

  transformMetricsData(widget: Widget, response: any): any {
    const result = response.result || [];

    if (widget.type === 'stat') {
      // Get the latest value from the first series
      if (result.length > 0) {
        const values = result[0].values || [];
        const lastValue = values.length > 0 ? values[values.length - 1] : result[0].value;
        if (lastValue) {
          const numValue = parseFloat(lastValue[1]);
          return { value: this.formatStatValue(numValue, widget.config) };
        }
      }
      return { value: '—' };
    }

    if (widget.type === 'table') {
      return {
        tableData: result.map((r: any) => ({
          ...r.metric,
          value: r.value ? r.value[1] : r.values?.[r.values.length - 1]?.[1] || '—'
        }))
      };
    }

    // Chart types
    if (result.length === 0) {
      return { chartData: { labels: [], datasets: [] } };
    }

    const timestamps = result[0].values?.map((v: any) => {
      const date = new Date(v[0] * 1000);
      return date.toLocaleTimeString();
    }) || [];

    const datasets = result.map((r: any, index: number) => {
      const labelParts = Object.entries(r.metric || {})
        .filter(([key]) => key !== '__name__')
        .map(([key, value]) => `${value}`)
        .join(', ');

      return {
        label: labelParts || `Series ${index + 1}`,
        data: r.values?.map((v: any) => parseFloat(v[1])) || [],
        borderColor: this.chartColors[index % this.chartColors.length],
        backgroundColor: widget.type === 'bar-chart'
          ? this.chartColors[index % this.chartColors.length] + '80'
          : this.chartColors[index % this.chartColors.length] + '20',
        fill: widget.type !== 'line-chart',
        tension: 0.4
      };
    });

    return { chartData: { labels: timestamps, datasets } };
  }

  formatStatValue(value: number, config?: Record<string, any>): string {
    const unit = config?.['unit'] || '';
    const decimals = config?.['decimals'] ?? 2;

    if (value >= 1000000) {
      return (value / 1000000).toFixed(decimals) + 'M' + unit;
    }
    if (value >= 1000) {
      return (value / 1000).toFixed(decimals) + 'K' + unit;
    }
    return value.toFixed(decimals) + unit;
  }

  getPlaceholderData(widget: Widget): any {
    if (widget.type === 'stat') {
      return { value: '—' };
    }
    if (widget.type === 'table') {
      return { tableData: [] };
    }
    return {
      chartData: {
        labels: ['No Data'],
        datasets: [{
          label: 'No Data',
          data: [0],
          borderColor: '#cbd5e1',
          backgroundColor: '#f1f5f9'
        }]
      }
    };
  }

  getWidgetSize(widget: Widget): string {
    return widget.position?.['size'] || widget.config?.['size'] || 'medium';
  }

  getTableColumns(widget: Widget): string[] {
    const data = this.widgetData[widget.id]?.tableData || [];
    if (data.length === 0) return [];
    return Object.keys(data[0]);
  }

  refreshWidgets(): void {
    this.refreshing = true;
    this.loadAllWidgetData();
    setTimeout(() => {
      this.refreshing = false;
      this.messageService.add({
        severity: 'success',
        summary: 'Refreshed',
        detail: 'All widgets have been refreshed'
      });
    }, 1000);
  }

  refreshWidgetData(widget: Widget): void {
    this.loadWidgetData(widget);
  }

  onTimeRangeChange(): void {
    this.loadAllWidgetData();
  }

  showAddWidgetDialog(): void {
    this.editingWidget = null;
    this.widgetForm = {
      type: '',
      title: '',
      description: '',
      dataSource: 'metrics',
      query: '',
      size: 'medium'
    };
    this.showWidgetDialog = true;
  }

  editWidget(widget: Widget): void {
    this.editingWidget = widget;
    this.widgetForm = {
      type: widget.type,
      title: widget.title || '',
      description: widget.description || '',
      dataSource: widget.dataSource,
      query: widget.query || '',
      size: widget.position?.['size'] || widget.config?.['size'] || 'medium'
    };
    this.showWidgetDialog = true;
  }

  closeWidgetDialog(): void {
    this.showWidgetDialog = false;
    this.editingWidget = null;
  }

  saveWidget(): void {
    if (!this.widgetForm.type || !this.widgetForm.title || !this.widgetForm.dataSource) return;

    this.savingWidget = true;

    const position = {
      x: 0,
      y: this.widgets.length,
      w: this.widgetForm.size === 'small' ? 4 : this.widgetForm.size === 'large' ? 12 : 6,
      h: 4,
      size: this.widgetForm.size
    };

    if (this.editingWidget) {
      const request: WidgetUpdateRequest = {
        type: this.widgetForm.type,
        title: this.widgetForm.title,
        description: this.widgetForm.description,
        dataSource: this.widgetForm.dataSource,
        query: this.widgetForm.query,
        position: { ...this.editingWidget.position, size: this.widgetForm.size }
      };

      this.dashboardService.updateWidget(this.editingWidget.id, request)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (updated) => {
            this.savingWidget = false;
            if (updated) {
              const index = this.widgets.findIndex(w => w.id === this.editingWidget!.id);
              if (index !== -1) {
                this.widgets[index] = updated;
                this.loadWidgetData(updated);
              }
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'Widget updated successfully'
              });
              this.closeWidgetDialog();
            }
          },
          error: () => {
            this.savingWidget = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to update widget'
            });
          }
        });
    } else {
      const request: WidgetCreateRequest = {
        dashboardId: this.dashboardId,
        type: this.widgetForm.type,
        title: this.widgetForm.title,
        description: this.widgetForm.description,
        dataSource: this.widgetForm.dataSource,
        query: this.widgetForm.query,
        config: { size: this.widgetForm.size },
        position
      };

      this.dashboardService.createWidget(request)
        .pipe(takeUntil(this.destroy$))
        .subscribe({
          next: (created) => {
            this.savingWidget = false;
            if (created) {
              this.widgets.push(created);
              this.loadWidgetData(created);
              this.messageService.add({
                severity: 'success',
                summary: 'Success',
                detail: 'Widget added successfully'
              });
              this.closeWidgetDialog();
            }
          },
          error: () => {
            this.savingWidget = false;
            this.messageService.add({
              severity: 'error',
              summary: 'Error',
              detail: 'Failed to add widget'
            });
          }
        });
    }
  }

  confirmDeleteWidget(widget: Widget): void {
    this.confirmationService.confirm({
      message: `Are you sure you want to delete "${widget.title || 'this widget'}"?`,
      header: 'Delete Widget',
      icon: 'pi pi-exclamation-triangle',
      acceptButtonStyleClass: 'p-button-danger',
      accept: () => {
        this.deleteWidget(widget);
      }
    });
  }

  deleteWidget(widget: Widget): void {
    this.dashboardService.deleteWidget(widget.id)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (success) => {
          if (success) {
            this.widgets = this.widgets.filter(w => w.id !== widget.id);
            delete this.widgetData[widget.id];
            this.messageService.add({
              severity: 'success',
              summary: 'Success',
              detail: 'Widget deleted successfully'
            });
          }
        }
      });
  }

  goBack(): void {
    this.router.navigate(['/dashboards']);
  }
}
