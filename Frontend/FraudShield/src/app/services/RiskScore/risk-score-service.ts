import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { RiskScore } from '../../models/RiskScore';

@Injectable({
  providedIn: 'root'
})
export class RiskScoreService {
  private apiUrl = 'http://localhost:8080/risk-score';

  constructor(private http: HttpClient) {}

  getRiskScores(): Observable<RiskScore[]> {
    return this.http.get<RiskScore[]>(this.apiUrl);
  }

  generateRiskScores(): Observable<string> {
    return this.http.post<string>(`${this.apiUrl}/generate`, null,{ 
      responseType: 'text' as 'json'
    });
  }
}
