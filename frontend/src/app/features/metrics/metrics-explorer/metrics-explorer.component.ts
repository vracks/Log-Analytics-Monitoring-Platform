import { Component, OnInit, OnDestroy } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { CardModule } from 'primeng/card';
import { InputTextModule } from 'primeng/inputtext';
import { ButtonModule } from 'primeng/button';
import { DropdownModule } from 'primeng/dropdown';
import { ChartModule } from 'primeng/chart';
import { TableModule } from 'primeng/table';
import { TagModule } from 'primeng/tag';
import { ProgressSpinnerModule } from 'primeng/progressspinner';
import { ToastModule } from 'primeng/toast';
import { MessageService } from 'primeng/api';
import { Subject, takeUntil } from 'rxjs';

import { MetricsService } from '../../../core/services/metrics.service';
import { MetricsQueryResponse, MetricResult, ActiveTarget } from '../../../core/models/metrics.model';

@Component({
  selector: 'app-metrics-explorer',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    CardModule,
    InputTextModule,
    ButtonModule,
    DropdownModule,
    ChartModule,
    TableModule,
    TagModule,
    ProgressSpinnerModule,
    ToastModule
  ],
  providers: [MessageService],
  template: `
    <div class="metrics-explorer">
      <p-toast></p-toast>

      <div class="page-header">
        <h1>Metrics Explorer</h1>
        <div class="header-actions">
          <button pButton icon="pi pi-refresh" label="Refresh" (click)="loadMetricNames()" [loading]="loadingLabels"></button>
        </div>
      </div>

      <!-- Query Builder -->
      <p-card class="mb-4">
        <ng-template pTemplate="header">
          <div class="p-3 pb-0">
            <h3 class="m-0">Query Builder</h3>
          </div>
        </ng-template>
        <div class="query-builder">
          <div class="flex gap-3 mb-3 flex-wrap">
            <p-dropdown
              [options]="metricNames"
              [(ngModel)]="selectedMetric"
              placeholder="Select Metric"
              [filter]="true"
              filterPlaceholder="Search metrics..."
              [showClear]="true"
              class="flex-1"
              [style]="{'min-width': '200px'}"
              (onChange)="buildQuery()"
            ></p-dropdown>
            <p-dropdown
              [options]="aggregations"
              [(ngModel)]="selectedAggregation"
              placeholder="Aggregation"
              [style]="{'width': '150px'}"
              (onChange)="buildQuery()"
            ></p-dropdown>
            <p-dropdown
              [options]="timeRanges"
              [(ngModel)]="selectedTimeRange"
              optionLabel="label"
              optionValue="value"
              placeholder="Time Range"
              [style]="{'width': '180px'}"
            ></p-dropdown>
            <button
              pButton
              icon="pi pi-play"
              label="Run Query"
              (click)="runQuery()"
              [loading]="loading"
              [disabled]="!promqlQuery"
            ></button>
          </div>
          <input
            type="text"
            pInputText
            [(ngModel)]="promqlQuery"
            placeholder="PromQL query (e.g., rate(http_requests_total[5m]))"
            class="w-full"
            (keyup.enter)="runQuery()"
          />
        </div>
      </p-card>

      <!-- Loading State -->
      @if (loading) {
        <div class="loading-container">
          <p-progressSpinner strokeWidth="4"></p-progressSpinner>
          <p>Executing query...</p>
        </div>
      }

      <!-- Error State -->
      @if (error) {
        <p-card class="mb-4 error-card">
          <div class="error-content">
            <i class="pi pi-exclamation-triangle"></i>
            <div>
              <h4>Query Error</h4>
              <p>{{ error }}</p>
            </div>
          </div>
        </p-card>
      }

      <!-- Chart -->
      @if (!loading && queryResponse && queryResponse.status === 'success') {
        <p-card class="mb-4">
          <ng-template pTemplate="header">
            <div class="p-3 pb-0 flex justify-content-between align-items-center">
              <h3 class="m-0">{{ promqlQuery || 'Query Results' }}</h3>
              <p-tag [value]="queryResponse.resultType || 'unknown'" severity="info"></p-tag>
            </div>
          </ng-template>
          @if (chartData.datasets.length > 0) {
            <div style="height: 400px;">
              <p-chart type="line" [data]="chartData" [options]="chartOptions"></p-chart>
            </div>
          } @else {
            <div class="no-data">
              <i class="pi pi-chart-line"></i>
              <p>No data available for the selected query and time range</p>
            </div>
          }
        </p-card>

        <!-- Results Table -->
        @if (queryResponse.result && queryResponse.result.length > 0) {
          <p-card class="mb-4">
            <ng-template pTemplate="header">
              <div class="p-3 pb-0">
                <h3 class="m-0">Results ({{ queryResponse.result.length }} series)</h3>
              </div>
            </ng-template>
            <p-table [value]="queryResponse.result" [paginator]="true" [rows]="10" styleClass="p-datatable-sm">
              <ng-template pTemplate="header">
                <tr>
                  <th>Metric Labels</th>
                  <th>Latest Value</th>
                </tr>
              </ng-template>
              <ng-template pTemplate="body" let-result>
                <tr>
                  <td>
                    <div class="metric-labels">
                      @for (label of getMetricLabels(result); track label.key) {
                        <p-tag [value]="label.key + '=' + label.value" severity="secondary" class="mr-1 mb-1"></p-tag>
                      }
                    </div>
                  </td>
                  <td>
                    <strong>{{ getLatestValue(result) }}</strong>
                  </td>
                </tr>
              </ng-template>
            </p-table>
          </p-card>
        }
      }

      <!-- Targets Section -->
      <p-card class="mb-4">
        <ng-template pTemplate="header">
          <div class="p-3 pb-0 flex justify-content-between align-items-center">
            <h3 class="m-0">Scrape Targets</h3>
            <button pButton icon="pi pi-refresh" class="p-button-text" (click)="loadTargets()" [loading]="loadingTargets"></button>
          </div>
        </ng-template>
        @if (targets.length > 0) {
          <p-table [value]="targets" styleClass="p-datatable-sm">
            <ng-template pTemplate="header">
              <tr>
                <th>Target</th>
                <th>Health</th>
                <th>Labels</th>
                <th>Last Scrape</th>
                <th>Error</th>
              </tr>
            </ng-template>
            <ng-template pTemplate="body" let-target>
              <tr>
                <td>
                  <a [href]="target.scrapeUrl" target="_blank" class="target-url">{{ target.scrapeUrl }}</a>
                </td>
                <td>
                  <p-tag
                    [value]="target.health"
                    [severity]="target.health === 'up' ? 'success' : 'danger'"
                  ></p-tag>
                </td>
                <td>
                  <div class="target-labels">
                    @for (label of getTargetLabels(target); track label.key) {
                      <p-tag [value]="label.key + '=' + label.value" severity="secondary" class="mr-1 mb-1" [style]="{'font-size': '0.75rem'}"></p-tag>
                    }
                  </div>
                </td>
                <td>{{ formatLastScrape(target.lastScrape) }}</td>
                <td class="error-cell">{{ target.lastError || '-' }}</td>
              </tr>
            </ng-template>
          </p-table>
        } @else if (!loadingTargets) {
          <div class="no-data">
            <i class="pi pi-server"></i>
            <p>No scrape targets found. Make sure Prometheus is running and configured.</p>
          </div>
        }
      </p-card>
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

    .query-builder {
      padding: 0.5rem 0;
    }

    .loading-container {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 3rem;
      color: #64748b;
    }

    .error-card {
      :host ::ng-deep .p-card {
        border-left: 4px solid #ef4444;
      }
    }

    .error-content {
      display: flex;
      align-items: flex-start;
      gap: 1rem;
      color: #ef4444;

      i {
        font-size: 1.5rem;
      }

      h4 {
        margin: 0 0 0.5rem 0;
      }

      p {
        margin: 0;
        color: #64748b;
      }
    }

    .no-data {
      display: flex;
      flex-direction: column;
      align-items: center;
      justify-content: center;
      padding: 3rem;
      color: #64748b;

      i {
        font-size: 3rem;
        margin-bottom: 1rem;
        opacity: 0.5;
      }

      p {
        margin: 0;
      }
    }

    .metric-labels {
      display: flex;
      flex-wrap: wrap;
      gap: 0.25rem;
    }

    .target-labels {
      display: flex;
      flex-wrap: wrap;
      gap: 0.25rem;
      max-width: 300px;
    }

    .target-url {
      color: #3b82f6;
      text-decoration: none;

      &:hover {
        text-decoration: underline;
      }
    }

    .error-cell {
      color: #ef4444;
      font-size: 0.875rem;
      max-width: 200px;
      overflow: hidden;
      text-overflow: ellipsis;
      white-space: nowrap;
    }
  `]
})
export class MetricsExplorerComponent implements OnInit, OnDestroy {
  private destroy$ = new Subject<void>();

  // Query state
  selectedMetric = '';
  selectedAggregation = 'rate';
  selectedTimeRange = '1h';
  promqlQuery = '';

  // Loading states
  loading = false;
  loadingLabels = false;
  loadingTargets = false;

  // Data
  metricNames: string[] = [];
  queryResponse: MetricsQueryResponse | null = null;
  targets: ActiveTarget[] = [];
  error: string | null = null;

  // Options
  aggregations = [
    { label: 'Rate', value: 'rate' },
    { label: 'Sum', value: 'sum' },
    { label: 'Avg', value: 'avg' },
    { label: 'Max', value: 'max' },
    { label: 'Min', value: 'min' },
    { label: 'Count', value: 'count' },
    { label: 'None', value: 'none' }
  ];

  timeRanges = [
    { label: 'Last 15 minutes', value: '15m' },
    { label: 'Last 1 hour', value: '1h' },
    { label: 'Last 6 hours', value: '6h' },
    { label: 'Last 24 hours', value: '24h' },
    { label: 'Last 7 days', value: '7d' }
  ];

  // Chart configuration
  chartData: any = { labels: [], datasets: [] };
  chartOptions = {
    responsive: true,
    maintainAspectRatio: false,
    plugins: {
      legend: { position: 'top' as const }
    },
    scales: {
      x: {
        display: true,
        title: { display: true, text: 'Time' }
      },
      y: {
        display: true,
        beginAtZero: true,
        title: { display: true, text: 'Value' }
      }
    }
  };

  private chartColors = [
    '#3b82f6', '#10b981', '#f59e0b', '#ef4444', '#8b5cf6',
    '#ec4899', '#06b6d4', '#84cc16', '#f97316', '#6366f1'
  ];

  constructor(
    private metricsService: MetricsService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadMetricNames();
    this.loadTargets();
  }

  ngOnDestroy(): void {
    this.destroy$.next();
    this.destroy$.complete();
  }

  loadMetricNames(): void {
    this.loadingLabels = true;
    this.metricsService.getLabelValues('__name__')
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response) => {
          this.loadingLabels = false;
          if (response.status === 'success' && response.data) {
            this.metricNames = response.data.sort();
          } else if (response.error) {
            this.messageService.add({
              severity: 'warn',
              summary: 'Warning',
              detail: 'Could not load metric names: ' + response.error
            });
            // Provide some default metrics for demo
            this.metricNames = [
              'up',
              'process_cpu_seconds_total',
              'process_resident_memory_bytes',
              'http_requests_total',
              'http_request_duration_seconds'
            ];
          }
        },
        error: (err) => {
          this.loadingLabels = false;
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to load metric names'
          });
        }
      });
  }

  loadTargets(): void {
    this.loadingTargets = true;
    this.metricsService.getTargets()
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response) => {
          this.loadingTargets = false;
          if (response.status === 'success' && response.data) {
            this.targets = response.data.activeTargets || [];
          }
        },
        error: (err) => {
          this.loadingTargets = false;
        }
      });
  }

  buildQuery(): void {
    if (!this.selectedMetric) {
      this.promqlQuery = '';
      return;
    }

    if (this.selectedAggregation === 'none') {
      this.promqlQuery = this.selectedMetric;
    } else if (this.selectedAggregation === 'rate') {
      this.promqlQuery = `rate(${this.selectedMetric}[5m])`;
    } else {
      this.promqlQuery = `${this.selectedAggregation}(${this.selectedMetric})`;
    }
  }

  runQuery(): void {
    if (!this.promqlQuery) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'Please enter a PromQL query'
      });
      return;
    }

    this.loading = true;
    this.error = null;
    this.queryResponse = null;

    const { start, end, step } = this.metricsService.getTimeRange(this.selectedTimeRange);

    this.metricsService.rangeQuery(this.promqlQuery, start, end, step)
      .pipe(takeUntil(this.destroy$))
      .subscribe({
        next: (response) => {
          this.loading = false;
          this.queryResponse = response;

          if (response.status === 'error') {
            this.error = response.error || 'Query failed';
          } else {
            this.updateChart(response);
          }
        },
        error: (err) => {
          this.loading = false;
          this.error = err.message || 'Query failed';
        }
      });
  }

  updateChart(response: MetricsQueryResponse): void {
    if (!response.result || response.result.length === 0) {
      this.chartData = { labels: [], datasets: [] };
      return;
    }

    // Get all timestamps from the first result
    const timestamps = response.result[0].values?.map(v => {
      const date = new Date(v[0] * 1000);
      return date.toLocaleTimeString();
    }) || [];

    const datasets = response.result.map((result, index) => {
      const labelParts = Object.entries(result.metric || {})
        .filter(([key]) => key !== '__name__')
        .map(([key, value]) => `${key}="${value}"`)
        .join(', ');

      const label = result.metric?.['__name__']
        ? `${result.metric['__name__']}{${labelParts}}`
        : labelParts || `Series ${index + 1}`;

      return {
        label: label.length > 50 ? label.substring(0, 47) + '...' : label,
        data: result.values?.map(v => parseFloat(v[1])) || [],
        borderColor: this.chartColors[index % this.chartColors.length],
        backgroundColor: this.chartColors[index % this.chartColors.length] + '20',
        fill: false,
        tension: 0.4
      };
    });

    this.chartData = { labels: timestamps, datasets };
  }

  getMetricLabels(result: MetricResult): { key: string; value: string }[] {
    return Object.entries(result.metric || {}).map(([key, value]) => ({ key, value }));
  }

  getTargetLabels(target: ActiveTarget): { key: string; value: string }[] {
    return Object.entries(target.labels || {}).map(([key, value]) => ({ key, value }));
  }

  getLatestValue(result: MetricResult): string {
    if (result.value) {
      return parseFloat(result.value[1]).toFixed(4);
    }
    if (result.values && result.values.length > 0) {
      const lastValue = result.values[result.values.length - 1];
      return parseFloat(lastValue[1]).toFixed(4);
    }
    return 'N/A';
  }

  formatLastScrape(lastScrape: string): string {
    if (!lastScrape) return '-';
    const date = new Date(lastScrape);
    return date.toLocaleString();
  }
}
