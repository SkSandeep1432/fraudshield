import { Component, ChangeDetectionStrategy } from '@angular/core';
import { RiskScoreService } from '../../services/RiskScore/risk-score-service';
import { RiskScore } from '../../models/RiskScore';
import { CommonModule } from '@angular/common'; 
import { FormsModule } from '@angular/forms'; 
import { Observable } from 'rxjs';
import { map } from 'rxjs/operators';

@Component({
  selector: 'app-risk-score-list',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './risk-score.html',
  styleUrls: ['./risk-score.css'],
  changeDetection: ChangeDetectionStrategy.OnPush   
})
export class RiskScoreComponent {
  riskScores$!: Observable<RiskScore[]>;   
  selectedRisk: string = '';

  constructor(private riskScoreService: RiskScoreService) {}

  ngOnInit(): void {
    this.riskScores$ = this.riskScoreService.getRiskScores().pipe(
      map(scores => 
        scores.sort((a, b) => new Date(b.analysisDate).getTime() - new Date(a.analysisDate).getTime())
      )
    );

    this.riskScores$.subscribe({
      next: (data) => console.debug('Risk scores (sorted by latest date):', data),
      error: (err) => console.error('Error fetching risk scores:', err)
    });
  }


  // TrackBy prevents re-rendering unchanged rows
  trackByClaimId(index: number, item: RiskScore): string {
    return item.claimId;
  }

  // Client-side filter logic
  filterScores(scores: RiskScore[]): RiskScore[] {
    if (!this.selectedRisk) {
      return scores;
    }
    return scores.filter(rs => rs.riskLevel === this.selectedRisk);
  }
}
