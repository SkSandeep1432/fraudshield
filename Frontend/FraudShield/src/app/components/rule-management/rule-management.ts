import { CommonModule } from '@angular/common';
import { Component, inject } from '@angular/core';
import { FormsModule } from '@angular/forms';
import { FraudRuleService } from '../../services/FraudRule/fraud-rule-service';

@Component({
  selector: 'app-rule-management',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './rule-management.html',
  styleUrl: './rule-management.css',
})
export class RuleManagement {

  private fraudRuleService = inject(FraudRuleService);

  rules$ = this.fraudRuleService.rules$;

  selectedRule: any = null;

  openEditModal(rule: any) {
    // deep copy to avoid live mutation
    this.selectedRule = JSON.parse(JSON.stringify(rule));

    // ensure array exists
    if (this.selectedRule.ruleID === 2 &&
        !this.selectedRule.blockedHospitals) {
      this.selectedRule.blockedHospitals = [];
    }
  }

  closeModal() {
    this.selectedRule = null;
  }

  addHospital() {
    this.selectedRule.blockedHospitals.push('');
  }

  removeHospital(index: number) {
    this.selectedRule.blockedHospitals.splice(index, 1);
  }

  /** 🔑 Fixes one-letter input bug */
  trackByIndex(index: number): number {
    return index;
  }

  saveChanges() {
    this.fraudRuleService.editRule(this.selectedRule).subscribe({
      next: () => {
        alert('Rule updated successfully!');
        this.closeModal();
        this.fraudRuleService.refreshRules();
      },
      error: (err) => console.error('Save failed:', err),
    });
  }
}
