import { ChangeDetectionStrategy, Component, computed, effect, inject } from '@angular/core';
import { CommonModule } from '@angular/common';
import { toSignal } from '@angular/core/rxjs-interop'; 
import { FraudReportService } from '../../services/FraudReport/fraud-report-service';
import { FraudMetric } from '../../models/FraudMetrics';

@Component({
  selector: 'app-fraud-report',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './report.html',
  styleUrls: ['./report.css'],
  changeDetection: ChangeDetectionStrategy.OnPush
})
export class FraudReport {
  private fraudReportService = inject(FraudReportService);

  metrics = toSignal(this.fraudReportService.getFraudMetrics(), {
      initialValue: {
        detectionAccuracy: '0%', 
        fraudRate: '0%',          
        totalClaims: 0,           
        totalFraudCases: 0,      
        monthlyTrend: {}         
      } as FraudMetric
    });

  monthlyData = computed(() => {
    const trend = this.metrics().monthlyTrend || {};
    return Object.entries(trend).map(([monthName, count]) => ({
      name: monthName,
      cases: count as number
    }));
  });

  maxCases = computed(() => {
    const arr = this.monthlyData().map(x => x.cases);
    return Math.max(...arr, 1);
  });

  refreshData() {
    window.location.reload();
  }

  trackByMonthName(index: number, month: any): string {
    return month.name;
  }
}