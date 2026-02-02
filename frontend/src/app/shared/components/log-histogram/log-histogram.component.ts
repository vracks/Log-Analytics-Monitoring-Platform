import { Component, Input, OnChanges, SimpleChanges } from '@angular/core';
import { CommonModule } from '@angular/common';
import { NgxEchartsModule, NGX_ECHARTS_CONFIG } from 'ngx-echarts';
import { EChartsOption } from 'echarts';

export interface HistogramBucket {
  timestamp: number;
  count: number;
}

@Component({
  selector: 'app-log-histogram',
  standalone: true,
  imports: [CommonModule, NgxEchartsModule],
  providers: [
    {
      provide: NGX_ECHARTS_CONFIG,
      useFactory: () => ({ echarts: () => import('echarts') })
    }
  ],
  template: `
    <div class="histogram-container">
      <div echarts [options]="chartOptions" [merge]="chartOptions" class="histogram-chart"></div>
    </div>
  `,
  styles: [`
    .histogram-container {
      background: var(--surface-card);
      border-radius: 8px;
      padding: 1rem;
      margin-bottom: 1rem;
      box-shadow: 0 1px 3px rgba(0, 0, 0, 0.1);
    }

    .histogram-chart {
      width: 100%;
      height: 150px;
    }
  `]
})
export class LogHistogramComponent implements OnChanges {
  @Input() data: HistogramBucket[] = [];
  @Input() title = 'Log Distribution';

  chartOptions: EChartsOption = {};

  ngOnChanges(changes: SimpleChanges): void {
    if (changes['data']) {
      this.updateChart();
    }
  }

  private updateChart(): void {
    if (!this.data || this.data.length === 0) {
      this.chartOptions = this.getEmptyChart();
      return;
    }

    const timestamps = this.data.map(b => new Date(b.timestamp));
    const counts = this.data.map(b => b.count);

    this.chartOptions = {
      tooltip: {
        trigger: 'axis',
        axisPointer: {
          type: 'shadow'
        },
        formatter: (params: any) => {
          const data = params[0];
          const date = new Date(data.axisValue);
          return `${date.toLocaleString()}<br/>Count: <strong>${data.value}</strong>`;
        }
      },
      grid: {
        left: '3%',
        right: '4%',
        bottom: '3%',
        top: '10%',
        containLabel: true
      },
      xAxis: {
        type: 'category',
        data: timestamps.map(t => t.toISOString()),
        axisLabel: {
          formatter: (value: string) => {
            const date = new Date(value);
            return date.toLocaleTimeString('en-US', {
              hour: '2-digit',
              minute: '2-digit',
              hour12: false
            });
          },
          color: '#94a3b8',
          fontSize: 10
        },
        axisLine: {
          lineStyle: {
            color: '#334155'
          }
        },
        axisTick: {
          show: false
        }
      },
      yAxis: {
        type: 'value',
        axisLabel: {
          color: '#94a3b8',
          fontSize: 10
        },
        axisLine: {
          show: false
        },
        splitLine: {
          lineStyle: {
            color: '#1e293b'
          }
        }
      },
      series: [
        {
          name: 'Log Count',
          type: 'bar',
          data: counts,
          barMaxWidth: 30,
          itemStyle: {
            color: {
              type: 'linear',
              x: 0,
              y: 0,
              x2: 0,
              y2: 1,
              colorStops: [
                { offset: 0, color: '#3b82f6' },
                { offset: 1, color: '#1d4ed8' }
              ]
            },
            borderRadius: [2, 2, 0, 0]
          },
          emphasis: {
            itemStyle: {
              color: {
                type: 'linear',
                x: 0,
                y: 0,
                x2: 0,
                y2: 1,
                colorStops: [
                  { offset: 0, color: '#60a5fa' },
                  { offset: 1, color: '#3b82f6' }
                ]
              }
            }
          }
        }
      ]
    };
  }

  private getEmptyChart(): EChartsOption {
    return {
      title: {
        text: 'No data available',
        left: 'center',
        top: 'center',
        textStyle: {
          color: '#64748b',
          fontSize: 14,
          fontWeight: 'normal'
        }
      },
      xAxis: { show: false },
      yAxis: { show: false },
      series: []
    };
  }
}
