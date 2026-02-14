import { Injectable, inject } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, shareReplay } from 'rxjs';
import { FraudMetric } from '../../models/FraudMetrics';

@Injectable({
  providedIn: 'root'
})
export class FraudReportService {
  private http = inject(HttpClient);
  private readonly apiUrl = 'http://localhost:8080/fraud-report';

  // Fetch fraud metrics with caching
  getFraudMetrics(): Observable<FraudMetric> {
    return this.http.get<FraudMetric>(this.apiUrl).pipe(
      shareReplay(1)
    );
  }
}