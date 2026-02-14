import { Component, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { Router } from '@angular/router';
import { firstValueFrom } from 'rxjs';
import { ClaimsService } from '../../services/Claims/claims-service';
import { FraudRuleService } from '../../services/FraudRule/fraud-rule-service';
import { RiskScoreService } from '../../services/RiskScore/risk-score-service';
import { CasesService } from '../../services/Cases/cases-services';

import { Status, StatusType, UploadResponse } from '../../models/upload-claims';

@Component({
  selector: 'app-upload-claims',
  standalone: true,
  imports: [CommonModule],
  templateUrl: './upload-claims.html',
  styleUrls: ['./upload-claims.css'],
})
export class UploadClaims {
  selectedFile: File | null = null;
  selectedFileName = '';
  loading = false;
  uploadFinished = false;   // ✅ new flag
  status: Status = { message: '', type: 'info' };
  parsedErrors: string[] = [];

  constructor(
    private claimsService: ClaimsService,
    private fraudRuleService: FraudRuleService,
    private riskScoreService: RiskScoreService,
    private caseService: CasesService,
    private router: Router,
    private cdr: ChangeDetectorRef
  ) {}

  onFileSelected(event: Event) {
    const input = event.target as HTMLInputElement;
    const file = input.files?.[0];

    if (file) {
      this.selectedFile = file;
      this.selectedFileName = file.name;
      this.setStatus(`File selected: ${file.name}`, 'info');
    } else {
      this.resetFile();
      this.setStatus('Please select a file.', 'info');
    }
  }

  async uploadClaims() {
    if (!this.selectedFile) {
      this.setStatus('No file selected.', 'error');
      return;
    }

    this.loading = true;
    this.setStatus('Uploading file to server...', 'info');

    try {
      const uploadResponse = await this.claimsService.uploadClaimsFile(this.selectedFile) as UploadResponse;

      this.parsedErrors = this.parseErrors(uploadResponse.message);

      if (uploadResponse.successCount === 0) {
        this.setStatus(uploadResponse.message, 'error');
        return;
      }

      const stepMessages: string[] = [`Upload: ${uploadResponse.message}`];

      const fraudRuleResponse = await firstValueFrom(this.fraudRuleService.applyRules());
      console.log(fraudRuleResponse);
      stepMessages.push(fraudRuleResponse as string);

      const riskScoreResponse = await firstValueFrom(this.riskScoreService.generateRiskScores());
      stepMessages.push(riskScoreResponse as string);

      const caseResponse = await firstValueFrom(this.caseService.createCase());
      stepMessages.push(caseResponse as string);

      this.setStatus(stepMessages.join('\n'), 'success');
      this.parsedErrors = [];
      this.uploadFinished = true;   

      this.claimsService.loadClaims();

    } catch (error: any) {
      const errMsg = error?.error?.message || error?.message || 'Process failed.';
      this.setStatus(errMsg, 'error');
    } finally {
      this.loading = false;
      this.uploadFinished = true;  
      this.cdr.detectChanges();
    }
  }

  close() {
    this.router.navigate(['/']); 
  }

  private resetFile() {
    this.selectedFile = null;
    this.selectedFileName = '';
  }

  private setStatus(message: string, type: StatusType = 'info') {
    this.status = { message, type };
    this.cdr.detectChanges();
  }

  private parseErrors(message: string): string[] {
    if (!message.includes('Errors:')) return [];
    const errorPart = message.split('Errors:')[1];
    return errorPart.split('|').map(err => err.trim()).filter(Boolean);
  }
}
