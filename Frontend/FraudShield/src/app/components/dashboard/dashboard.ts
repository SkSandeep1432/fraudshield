import { Component, OnInit, ChangeDetectorRef } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { Observable } from 'rxjs';
import { ClaimsService } from '../../services/Claims/claims-service';
import { FraudRuleService } from '../../services/FraudRule/fraud-rule-service';
import { Claim } from '../../models/Claim';
import { RuleViolation } from '../../models/RuleViolation';

@Component({
  selector: 'app-dashboard',
  standalone: true,
  imports: [CommonModule, FormsModule],
  templateUrl: './dashboard.html',
  styleUrls: ['./dashboard.css']
})
export class Dashboard implements OnInit {
  // Data Arrays
  allClaims: Claim[] = [];
  filteredClaims: Claim[] = [];
  violations: RuleViolation[] = [];

  // Filter States
  searchQuery: string = '';
  selectedStatus: string = '';

  // Loading States
  isLoading: boolean = true;

  // Counters (Observables)
  totalClaims$!: Observable<number>;
  totalPendingClaims$!: Observable<number>;
  totalApprovedClaims$!: Observable<number>;
  totalRejectedClaims$!: Observable<number>;

  constructor(
    private claimsService: ClaimsService,
    private fraudRuleService: FraudRuleService,
    private cdr: ChangeDetectorRef,
  ) {}

  ngOnInit() {
    this.loadInitialData();
  }

  loadInitialData() {
    this.isLoading = true;

    // 1. Initialize Stat Observables
    this.totalClaims$ = this.claimsService.totalClaims$;
    this.totalPendingClaims$ = this.claimsService.totalPendingClaims$;
    this.totalApprovedClaims$ = this.claimsService.totalApprovedClaims$;
    this.totalRejectedClaims$ = this.claimsService.totalRejectedClaims$;

    // 2. Subscribe to Claims Stream
    this.claimsService.claims$.subscribe({
      next: (claims) => {
        // Sort by Date descending
        this.allClaims = [...claims].sort((a, b) => 
          new Date(b.claimDate).getTime() - new Date(a.claimDate).getTime()
        );
        this.applyFilters();
        this.isLoading = false;
      },
      error: () => this.isLoading = false
    });

    // 3. Load Violations
    this.fraudRuleService.refreshViolations();

    // Subscribe to violations and ensure the view updates immediately.
    this.fraudRuleService.violations$.subscribe({
      next: (data) => {
        this.violations = [...data].sort((a, b) => 
          new Date(b.violationDate).getTime() - new Date(a.violationDate).getTime()
        );
        // Force change detection in case the emission occurred outside Angular zone
        this.cdr.detectChanges();
      }
    });
    
  }
  

  // MAIN FILTER FUNCTION 
  applyFilters() {
    const query = this.searchQuery.toLowerCase().trim();

    this.filteredClaims = this.allClaims.filter(claim => {
      // Ensure we compare strings and handle nulls
      const claimId = (claim.claimId || '').toString().toLowerCase();
      const holderId = (claim.policyHolderId || '').toString().toLowerCase();
      const hospital = (claim.hospitalName || '').toLowerCase();

      const matchesSearch = 
        claimId.includes(query) || 
        holderId.includes(query) || 
        hospital.includes(query);

      // Status in data is usually uppercase (e.g., 'APPROVED'), 
      // so we ensure the dropdown values match that exactly.
      const matchesStatus = !this.selectedStatus || claim.status === this.selectedStatus;

      return matchesSearch && matchesStatus;
    });
  }

  resetFilters() {
    this.searchQuery = '';
    this.selectedStatus = '';
    this.filteredClaims = [...this.allClaims];
  }
}